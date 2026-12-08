package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.Student
import com.example.data.model.StudentGender
import com.google.firebase.Firebase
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

class StudentRepository(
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

  fun observeStudents(userId: String): Flow<List<Student>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch" }
    val path = "users/$uid/students"
    emitAll(
      db.collection("users")
        .document(uid)
        .collection("students")
        .snapshots(MetadataChanges.INCLUDE)
        .map { snapshot ->
          pendingSyncTracker?.setSourcePending("students", snapshot.metadata.hasPendingWrites())
          snapshot
            .toObjects(Student::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedWith(
              compareBy<Student>(
                { it.className.lowercase() },
                { it.roll.toIntOrNull() ?: Int.MAX_VALUE },
                { it.roll.lowercase() },
                { it.name.lowercase() },
              )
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

  suspend fun addStudent(
    userId: String,
    roll: String,
    classId: String,
    className: String,
    name: String,
    gender: StudentGender,
    subject: String,
    fatherName: String,
    motherName: String,
    phone: String,
    monthlyFee: Long,
    startDate: String,
    notes: String,
    photoBase64: String = "",
  ): Result<WriteOutcome> {
    var docPath = "users/$userId/students"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch" }

      val cleanRoll = roll.trim().take(20)
      val cleanClassId = classId.trim().take(128)
      val cleanClassName = className.trim().take(50)
      val cleanName = name.trim().take(80)
      val cleanGender = gender.name
      val cleanSubject = subject.trim().take(100)
      val cleanFather = fatherName.trim().take(80)
      val cleanMother = motherName.trim().take(80)
      val cleanParent = cleanFather.ifBlank { cleanMother }
      val cleanPhone = phone.trim().take(25)
      val cleanStartDate = startDate.trim().take(30)
      val cleanNotes = notes.trim().take(300)
      val cleanPhotoBase64 = photoBase64.trim()

      require(cleanClassName.isNotEmpty()) { "Class name must not be empty" }
      require(cleanName.isNotEmpty()) { "Student name must not be empty" }
      require(cleanStartDate.isNotEmpty()) { "Start date must not be empty" }
      require(monthlyFee in 0L..1_000_000L) { "Monthly fee out of bounds" }
      require(cleanPhotoBase64.length <= 40_000) { "Student photo exceeds size limit" }

      val docRef = db.collection("users").document(uid).collection("students").document()
      docPath = docRef.path

      val payload =
        mapOf(
          "userId" to uid,
          "roll" to cleanRoll,
          "classId" to cleanClassId,
          "className" to cleanClassName,
          "name" to cleanName,
          "gender" to cleanGender,
          "subject" to cleanSubject,
          "parentName" to cleanParent,
          "fatherName" to cleanFather,
          "motherName" to cleanMother,
          "phone" to cleanPhone,
          "monthlyFee" to monthlyFee,
          "startDate" to cleanStartDate,
          "notes" to cleanNotes,
          "photoBase64" to cleanPhotoBase64,
          "active" to true,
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

  suspend fun updateStudent(
    userId: String,
    studentId: String,
    roll: String,
    classId: String,
    className: String,
    name: String,
    gender: StudentGender,
    subject: String,
    fatherName: String,
    motherName: String,
    phone: String,
    monthlyFee: Long,
    startDate: String,
    notes: String,
    photoBase64: String = "",
    active: Boolean,
  ): Result<WriteOutcome> {
    var docPath = "users/$userId/students/$studentId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch" }
      require(studentId.isNotBlank()) { "Student ID must not be blank" }

      val cleanRoll = roll.trim().take(20)
      val cleanClassId = classId.trim().take(128)
      val cleanClassName = className.trim().take(50)
      val cleanName = name.trim().take(80)
      val cleanGender = gender.name
      val cleanSubject = subject.trim().take(100)
      val cleanFather = fatherName.trim().take(80)
      val cleanMother = motherName.trim().take(80)
      val cleanParent = cleanFather.ifBlank { cleanMother }
      val cleanPhone = phone.trim().take(25)
      val cleanStartDate = startDate.trim().take(30)
      val cleanNotes = notes.trim().take(300)
      val cleanPhotoBase64 = photoBase64.trim()

      require(cleanClassName.isNotEmpty()) { "Class name must not be empty" }
      require(cleanName.isNotEmpty()) { "Student name must not be empty" }
      require(cleanStartDate.isNotEmpty()) { "Start date must not be empty" }
      require(monthlyFee in 0L..1_000_000L) { "Monthly fee out of bounds" }
      require(cleanPhotoBase64.length <= 40_000) { "Student photo exceeds size limit" }

      val docRef = db.collection("users").document(uid).collection("students").document(studentId)
      docPath = docRef.path
      val updateTask =
        docRef.update(
          mapOf(
            "roll" to cleanRoll,
            "classId" to cleanClassId,
            "className" to cleanClassName,
            "name" to cleanName,
            "gender" to cleanGender,
            "subject" to cleanSubject,
            "parentName" to cleanParent,
            "fatherName" to cleanFather,
            "motherName" to cleanMother,
            "phone" to cleanPhone,
            "monthlyFee" to monthlyFee,
            "startDate" to cleanStartDate,
            "notes" to cleanNotes,
            "photoBase64" to cleanPhotoBase64,
            "active" to active,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
      val outcome =
        awaitOptimisticWrite(
          task = updateTask,
          isOnline = isOnlineProvider(),
          docPath = docPath,
          operationType = OperationType.UPDATE,
          pendingSyncTracker = pendingSyncTracker,
        )
      Result.success(outcome)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteStudent(userId: String, studentId: String): Result<WriteOutcome> {
    var docPath = "users/$userId/students/$studentId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch" }
      require(studentId.isNotBlank()) { "Student ID must not be blank" }
      val docRef = db.collection("users").document(uid).collection("students").document(studentId)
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
