package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.TeacherProfile
import com.example.data.model.TutorClass
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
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

class TutorSettingsRepository(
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

  fun observeTeacherProfile(userId: String): Flow<TeacherProfile?> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch" }
    val docRef = db.collection("users").document(userId)
    emitAll(
      docRef
        .snapshots(MetadataChanges.INCLUDE)
        .map { snapshot ->
          pendingSyncTracker?.setSourcePending("profile", snapshot.metadata.hasPendingWrites())
          if (snapshot.exists()) {
            snapshot.toObject(
              TeacherProfile::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
          } else {
            null
          }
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
            handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
          }
          throw error
        }
    )
  }

  suspend fun saveTeacherProfile(
    userId: String,
    teacherName: String,
    qualification: String = "",
    instituteName: String,
    phone: String,
    subjectSpecialty: String,
    knownExists: Boolean? = null,
  ): Result<WriteOutcome> {
    var docPath = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch" }
      val cleanName = teacherName.trim()
      require(cleanName.length in 1..80) { "Teacher name must be 1..80 characters" }
      val cleanQualification = qualification.trim().take(100)
      val cleanInstitute = instituteName.trim().take(100)
      val cleanPhone = phone.trim().take(25)
      val cleanSubjects = subjectSpecialty.trim().take(100)

      val docRef = db.collection("users").document(uid)
      docPath = docRef.path
      val isOnline = isOnlineProvider()

      val cachedExists = runCatching { docRef.get(Source.CACHE).await().exists() }.getOrNull()
      val docExists =
        cachedExists
          ?: knownExists
          ?: if (isOnline) {
            withTimeoutOrNull(1200L) {
              runCatching { docRef.get(Source.SERVER).await().exists() }.getOrNull()
            } ?: false
          } else {
            false
          }

      val createPayload =
        mapOf(
          "userId" to uid,
          "teacherName" to cleanName,
          "qualification" to cleanQualification,
          "instituteName" to cleanInstitute,
          "phone" to cleanPhone,
          "subjectSpecialty" to cleanSubjects,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      val updatePayload =
        mapOf(
          "teacherName" to cleanName,
          "qualification" to cleanQualification,
          "instituteName" to cleanInstitute,
          "phone" to cleanPhone,
          "subjectSpecialty" to cleanSubjects,
          "updatedAt" to FieldValue.serverTimestamp(),
        )

      val outcome =
        if (!docExists) {
          try {
            awaitOptimisticWrite(
              task = docRef.set(createPayload),
              isOnline = isOnline,
              docPath = docPath,
              operationType = OperationType.CREATE,
              pendingSyncTracker = pendingSyncTracker,
            )
          } catch (e: FirebaseFirestoreException) {
            val shouldFallbackToUpdate =
              e.code == FirebaseFirestoreException.Code.ALREADY_EXISTS ||
                (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED &&
                  isOnline &&
                  runCatching { docRef.get(Source.SERVER).await().exists() }.getOrDefault(false))
            if (shouldFallbackToUpdate) {
              awaitOptimisticWrite(
                task = docRef.update(updatePayload),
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
              task = docRef.update(updatePayload),
              isOnline = isOnline,
              docPath = docPath,
              operationType = OperationType.UPDATE,
              pendingSyncTracker = pendingSyncTracker,
            )
          } catch (e: FirebaseFirestoreException) {
            if (e.code == FirebaseFirestoreException.Code.NOT_FOUND) {
              awaitOptimisticWrite(
                task = docRef.set(createPayload),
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
      val op = OperationType.WRITE
      handleFirestoreError(e, op, docPath)
      Result.failure(e)
    }
  }

  fun observeClasses(userId: String): Flow<List<TutorClass>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch" }
    val path = "users/$uid/classes"
    emitAll(
      db.collection("users")
        .document(uid)
        .collection("classes")
        .orderBy("sortOrder", Query.Direction.ASCENDING)
        .snapshots(MetadataChanges.INCLUDE)
        .map { snapshot ->
          pendingSyncTracker?.setSourcePending("classes", snapshot.metadata.hasPendingWrites())
          snapshot.toObjects(
            TutorClass::class.java,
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

  suspend fun addClass(
    userId: String,
    name: String,
    defaultMonthlyFee: Long,
    sortOrder: Int,
  ): Result<WriteOutcome> {
    var docPath = "users/$userId/classes"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch" }
      val cleanName = name.trim()
      require(cleanName.length in 1..50) { "Class name must be 1..50 characters" }
      require(defaultMonthlyFee in 0L..1_000_000L) { "Fee out of bounds" }
      require(sortOrder in 0..10_000) { "Sort order out of bounds" }

      val docRef = db.collection("users").document(uid).collection("classes").document()
      docPath = docRef.path
      val payload =
        mapOf(
          "userId" to uid,
          "name" to cleanName,
          "defaultMonthlyFee" to defaultMonthlyFee,
          "sortOrder" to sortOrder,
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

  suspend fun updateClass(
    userId: String,
    classId: String,
    name: String,
    defaultMonthlyFee: Long,
    sortOrder: Int,
  ): Result<WriteOutcome> {
    var docPath = "users/$userId/classes/$classId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch" }
      require(classId.isNotBlank()) { "Class ID must not be blank" }
      val cleanName = name.trim()
      require(cleanName.length in 1..50) { "Class name must be 1..50 characters" }
      require(defaultMonthlyFee in 0L..1_000_000L) { "Fee out of bounds" }
      require(sortOrder in 0..10_000) { "Sort order out of bounds" }

      val docRef = db.collection("users").document(uid).collection("classes").document(classId)
      docPath = docRef.path
      val updateTask =
        docRef.update(
          mapOf(
            "name" to cleanName,
            "defaultMonthlyFee" to defaultMonthlyFee,
            "sortOrder" to sortOrder,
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

  suspend fun deleteClass(userId: String, classId: String): Result<WriteOutcome> {
    var docPath = "users/$userId/classes/$classId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch" }
      require(classId.isNotBlank()) { "Class ID must not be blank" }
      val docRef = db.collection("users").document(uid).collection("classes").document(classId)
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

  suspend fun addPresetClasses(userId: String, existingCount: Int): Result<WriteOutcome> {
    val presets =
      listOf(
        "৬ষ্ঠ শ্রেণি" to 1000L,
        "৭ম শ্রেণি" to 1200L,
        "৮ম শ্রেণি" to 1500L,
        "৯ম শ্রেণি" to 1800L,
        "১০ম শ্রেণি" to 2000L,
      )
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch" }
      val batch = db.batch()
      presets.forEachIndexed { index, (name, fee) ->
        val docRef = db.collection("users").document(uid).collection("classes").document()
        batch.set(
          docRef,
          mapOf(
            "userId" to uid,
            "name" to name,
            "defaultMonthlyFee" to fee,
            "sortOrder" to (existingCount + index).coerceAtMost(10_000),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
      }
      val outcome =
        awaitOptimisticWrite(
          task = batch.commit(),
          isOnline = isOnlineProvider(),
          docPath = "users/$userId/classes",
          operationType = OperationType.WRITE,
          pendingSyncTracker = pendingSyncTracker,
        )
      Result.success(outcome)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, "users/$userId/classes")
      Result.failure(e)
    }
  }
}
