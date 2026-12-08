package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.FeePayment
import com.example.data.model.PaymentMethod
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class FeeRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
  private val pendingSyncTracker: PendingSyncTracker? = null,
  private val isOnlineProvider: () -> Boolean = { true },
) {
  constructor(
    context: Context,
    pendingSyncTracker: PendingSyncTracker? = null,
  ) : this(
    db =
      FirebaseFirestore.getInstance(
        context.applicationContext.getString(R.string.firestore_database_id)
      ),
    pendingSyncTracker = pendingSyncTracker,
    isOnlineProvider = { NetworkConnectivityMonitor.isOnline(context.applicationContext) },
  )

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
  }

  fun observePaymentsForMonth(userId: String, monthKey: String): Flow<List<FeePayment>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch" }
    val path = "users/$uid/feePayments"
    emitAll(
      db.collection("users")
        .document(uid)
        .collection("feePayments")
        .whereEqualTo("monthKey", monthKey)
        .snapshots(MetadataChanges.INCLUDE)
        .map { snapshot ->
          pendingSyncTracker?.setSourcePending("fees_month", snapshot.metadata.hasPendingWrites())
          snapshot
            .toObjects(FeePayment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }
        .distinctUntilChanged()
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  fun observePaymentsForStudent(userId: String, studentId: String): Flow<List<FeePayment>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch" }
    val path = "users/$uid/feePayments"
    emitAll(
      db.collection("users")
        .document(uid)
        .collection("feePayments")
        .whereEqualTo("studentId", studentId)
        .snapshots(MetadataChanges.INCLUDE)
        .map { snapshot ->
          pendingSyncTracker?.setSourcePending("fees_student", snapshot.metadata.hasPendingWrites())
          snapshot
            .toObjects(FeePayment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedWith(
              compareByDescending<FeePayment> { it.monthKey }
                .thenByDescending { it.paymentDate }
                .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
            )
        }
        .distinctUntilChanged()
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun recordPayment(
    userId: String,
    studentId: String,
    studentName: String,
    className: String,
    monthKey: String,
    amountPaid: Long,
    paymentDate: String,
    paymentMethod: PaymentMethod,
    notes: String,
  ): Result<WriteOutcome> {
    var docPath = "users/$userId/feePayments"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch" }
      require(studentId.isNotBlank()) { "Student ID must not be blank" }
      val cleanStudentName = studentName.trim().take(80)
      val cleanClassName = className.trim().take(50)
      val cleanMonthKey = monthKey.trim()
      val cleanPaymentDate = paymentDate.trim().take(30)
      val cleanNotes = notes.trim().take(200)

      require(cleanStudentName.isNotEmpty()) { "Student name required" }
      require(cleanClassName.isNotEmpty()) { "Class name required" }
      require(cleanMonthKey.matches(Regex("^\\d{4}-\\d{2}$"))) { "Invalid monthKey format" }
      require(amountPaid in 1L..1_000_000L) { "Amount out of bounds" }
      require(cleanPaymentDate.isNotEmpty()) { "Payment date required" }

      val docRef = db.collection("users").document(uid).collection("feePayments").document()
      docPath = docRef.path

      val payload =
        mapOf(
          "userId" to uid,
          "studentId" to studentId,
          "studentName" to cleanStudentName,
          "className" to cleanClassName,
          "monthKey" to cleanMonthKey,
          "amountPaid" to amountPaid,
          "paymentDate" to cleanPaymentDate,
          "paymentMethod" to paymentMethod.name,
          "notes" to cleanNotes,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      val outcome =
        awaitOptimisticWrite(
          task = docRef.set(payload),
          isOnline = isOnlineProvider(),
          docPath = docPath,
          operationType = OperationType.CREATE,
          pendingSyncTracker = pendingSyncTracker,
        )
      Result.success(outcome)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deletePayment(userId: String, paymentId: String): Result<WriteOutcome> {
    var docPath = "users/$userId/feePayments/$paymentId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch" }
      require(paymentId.isNotBlank()) { "Payment ID required" }
      val docRef =
        db.collection("users").document(uid).collection("feePayments").document(paymentId)
      docPath = docRef.path
      val outcome =
        awaitOptimisticWrite(
          task = docRef.delete(),
          isOnline = isOnlineProvider(),
          docPath = docPath,
          operationType = OperationType.DELETE,
          pendingSyncTracker = pendingSyncTracker,
        )
      Result.success(outcome)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }
}
