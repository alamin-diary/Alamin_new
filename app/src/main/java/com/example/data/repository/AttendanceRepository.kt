package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.AttendanceRecord
import com.example.data.model.AttendanceStatus
import com.example.data.model.Student
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

class AttendanceRepository(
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

  private fun recordDocId(dateKey: String, studentId: String): String {
    val docId = "${dateKey.trim()}_${studentId.trim()}"
    require(docId.length in 1..128 && docId.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) {
      "Invalid attendance record ID"
    }
    return docId
  }

  fun observeAttendanceForDate(userId: String, dateKey: String): Flow<List<AttendanceRecord>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch" }
    val path = "users/$uid/attendance"
    emitAll(
      db.collection("users")
        .document(uid)
        .collection("attendance")
        .whereEqualTo("dateKey", dateKey)
        .snapshots(MetadataChanges.INCLUDE)
        .map { snapshot ->
          pendingSyncTracker?.setSourcePending("attendance_date", snapshot.metadata.hasPendingWrites())
          snapshot.toObjects(
            AttendanceRecord::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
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

  fun observeAttendanceForDateRange(
    userId: String,
    startDateKey: String,
    endDateKey: String,
  ): Flow<List<AttendanceRecord>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch" }
    val path = "users/$uid/attendance"
    emitAll(
      db.collection("users")
        .document(uid)
        .collection("attendance")
        .whereGreaterThanOrEqualTo("dateKey", startDateKey)
        .whereLessThanOrEqualTo("dateKey", endDateKey)
        .snapshots(MetadataChanges.INCLUDE)
        .map { snapshot ->
          pendingSyncTracker?.setSourcePending("attendance_range", snapshot.metadata.hasPendingWrites())
          snapshot.toObjects(
            AttendanceRecord::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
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

  fun observeAttendanceForStudent(userId: String, studentId: String): Flow<List<AttendanceRecord>> =
    flow {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch" }
      val path = "users/$uid/attendance"
      emitAll(
        db.collection("users")
          .document(uid)
          .collection("attendance")
          .whereEqualTo("studentId", studentId)
          .snapshots(MetadataChanges.INCLUDE)
          .map { snapshot ->
            pendingSyncTracker?.setSourcePending(
              "attendance_student",
              snapshot.metadata.hasPendingWrites(),
            )
            snapshot
              .toObjects(
                AttendanceRecord::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
              )
              .sortedByDescending { it.dateKey }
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

  suspend fun setStudentAttendance(
    userId: String,
    studentId: String,
    studentName: String,
    className: String,
    dateKey: String,
    status: AttendanceStatus,
    notes: String = "",
    knownExists: Boolean? = null,
  ): Result<WriteOutcome> {
    var docPath = "users/$userId/attendance"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch" }
      val cleanStudentId = studentId.trim()
      val cleanStudentName = studentName.trim().take(80)
      val cleanClassName = className.trim().take(50)
      val cleanDateKey = dateKey.trim()
      val cleanNotes = notes.trim().take(200)

      require(cleanStudentId.isNotEmpty() && cleanStudentId.length <= 128) { "Student ID required" }
      require(cleanStudentName.isNotEmpty()) { "Student name required" }
      require(cleanClassName.isNotEmpty()) { "Class name required" }
      require(cleanDateKey.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$"))) { "Invalid dateKey format" }

      val docId = recordDocId(cleanDateKey, cleanStudentId)
      val docRef = db.collection("users").document(uid).collection("attendance").document(docId)
      docPath = docRef.path

      val updateFields =
        mapOf(
          "studentName" to cleanStudentName,
          "className" to cleanClassName,
          "status" to status.name,
          "notes" to cleanNotes,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      val createFields =
        mapOf(
          "userId" to uid,
          "studentId" to cleanStudentId,
          "studentName" to cleanStudentName,
          "className" to cleanClassName,
          "dateKey" to cleanDateKey,
          "status" to status.name,
          "notes" to cleanNotes,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )

      val isOnline = isOnlineProvider()
      val outcome =
        if (knownExists == false) {
          try {
            awaitOptimisticWrite(
              task = docRef.set(createFields),
              isOnline = isOnline,
              docPath = docPath,
              operationType = OperationType.CREATE,
              pendingSyncTracker = pendingSyncTracker,
            )
          } catch (e: FirebaseFirestoreException) {
            if (e.code == FirebaseFirestoreException.Code.ALREADY_EXISTS) {
              awaitOptimisticWrite(
                task = docRef.update(updateFields),
                isOnline = isOnline,
                docPath = docPath,
                operationType = OperationType.UPDATE,
                pendingSyncTracker = pendingSyncTracker,
              )
            } else {
              throw e
            }
          }
        } else {
          try {
            awaitOptimisticWrite(
              task = docRef.update(updateFields),
              isOnline = isOnline,
              docPath = docPath,
              operationType = OperationType.UPDATE,
              pendingSyncTracker = pendingSyncTracker,
            )
          } catch (e: FirebaseFirestoreException) {
            if (e.code == FirebaseFirestoreException.Code.NOT_FOUND) {
              awaitOptimisticWrite(
                task = docRef.set(createFields),
                isOnline = isOnline,
                docPath = docPath,
                operationType = OperationType.CREATE,
                pendingSyncTracker = pendingSyncTracker,
              )
            } else {
              throw e
            }
          }
        }

      Result.success(outcome)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun clearStudentAttendance(
    userId: String,
    studentId: String,
    dateKey: String,
  ): Result<WriteOutcome> {
    var docPath = "users/$userId/attendance"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch" }
      val docId = recordDocId(dateKey, studentId)
      val docRef = db.collection("users").document(uid).collection("attendance").document(docId)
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

  suspend fun markBatchAttendance(
    userId: String,
    students: List<Student>,
    dateKey: String,
    status: AttendanceStatus,
    knownRecordedStudentIds: Set<String>? = null,
  ): Result<WriteOutcome> {
    if (students.isEmpty()) return Result.success(WriteOutcome.SYNCED)
    val collectionPath = "users/$userId/attendance"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch" }
      val cleanDateKey = dateKey.trim()
      require(cleanDateKey.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$"))) { "Invalid dateKey format" }

      val isOnline = isOnlineProvider()
      val attendanceCol = db.collection("users").document(uid).collection("attendance")
      val existingIds =
        knownRecordedStudentIds?.map { recordDocId(cleanDateKey, it) }?.toSet()
          ?: runCatching {
            val snap =
              if (isOnline) {
                withTimeoutOrNull(1400L) {
                  attendanceCol.whereEqualTo("dateKey", cleanDateKey).get(Source.DEFAULT).await()
                }
              } else {
                null
              } ?: attendanceCol.whereEqualTo("dateKey", cleanDateKey).get(Source.CACHE).await()
            snap.documents.map { it.id }.toSet()
          }.getOrDefault(emptySet())

      var finalOutcome = WriteOutcome.SYNCED
      students.chunked(450).forEach { chunk ->
        val batch = db.batch()
        chunk.forEach { student ->
          val cleanStudentId = student.id.trim()
          val cleanName = student.name.trim().take(80)
          val cleanClass = student.className.trim().take(50)
          if (cleanStudentId.isNotEmpty() && cleanName.isNotEmpty() && cleanClass.isNotEmpty()) {
            val docId = recordDocId(cleanDateKey, cleanStudentId)
            val docRef = attendanceCol.document(docId)
            if (docId in existingIds) {
              batch.update(
                docRef,
                mapOf(
                  "studentName" to cleanName,
                  "className" to cleanClass,
                  "status" to status.name,
                  "notes" to "",
                  "updatedAt" to FieldValue.serverTimestamp(),
                ),
              )
            } else {
              batch.set(
                docRef,
                mapOf(
                  "userId" to uid,
                  "studentId" to cleanStudentId,
                  "studentName" to cleanName,
                  "className" to cleanClass,
                  "dateKey" to cleanDateKey,
                  "status" to status.name,
                  "notes" to "",
                  "createdAt" to FieldValue.serverTimestamp(),
                  "updatedAt" to FieldValue.serverTimestamp(),
                ),
              )
            }
          }
        }
        val chunkOutcome =
          awaitOptimisticWrite(
            task = batch.commit(),
            isOnline = isOnline,
            docPath = collectionPath,
            operationType = OperationType.WRITE,
            pendingSyncTracker = pendingSyncTracker,
          )
        if (chunkOutcome == WriteOutcome.QUEUED_OFFLINE) {
          finalOutcome = WriteOutcome.QUEUED_OFFLINE
        }
      }

      Result.success(finalOutcome)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, collectionPath)
      Result.failure(e)
    }
  }
}
