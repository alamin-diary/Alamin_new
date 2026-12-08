package com.example

import com.example.data.repository.OperationType
import com.example.data.repository.PendingSyncTracker
import com.example.data.repository.WriteOutcome
import com.example.data.repository.awaitOptimisticWrite
import com.google.android.gms.tasks.TaskCompletionSource
import com.google.firebase.FirebaseNetworkException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OfflineWriteSupportTest {

  @Test
  fun awaitOptimisticWrite_offlinePendingTask_queuesImmediatelyAndClearsOnSync() = runTest {
    val tracker = PendingSyncTracker()
    val tcs = TaskCompletionSource<Void>()

    val outcome =
      awaitOptimisticWrite(
        task = tcs.task,
        isOnline = false,
        docPath = "users/u1/students/s1",
        operationType = OperationType.CREATE,
        pendingSyncTracker = tracker,
      )

    assertEquals(WriteOutcome.QUEUED_OFFLINE, outcome)
    assertTrue(tracker.hasPendingWrites.value)

    // Simulate network returning and Firestore finishing background upload
    tcs.setResult(null)
    org.robolectric.shadows.ShadowLooper.idleMainLooper()
    assertFalse(tracker.hasPendingWrites.value)
  }

  @Test
  fun awaitOptimisticWrite_completedTask_returnsSyncedWithoutPendingFlag() = runTest {
    val tracker = PendingSyncTracker()
    val tcs = TaskCompletionSource<Void>()
    tcs.setResult(null)

    val outcome =
      awaitOptimisticWrite(
        task = tcs.task,
        isOnline = true,
        docPath = "users/u1/students/s1",
        operationType = OperationType.UPDATE,
        pendingSyncTracker = tracker,
      )

    assertEquals(WriteOutcome.SYNCED, outcome)
    assertFalse(tracker.hasPendingWrites.value)
  }

  @Test
  fun awaitOptimisticWrite_immediateFailure_propagatesException() = runTest {
    val tracker = PendingSyncTracker()
    val tcs = TaskCompletionSource<Void>()
    tcs.setException(FirebaseNetworkException("Permission or validation failure"))

    var caught = false
    try {
      awaitOptimisticWrite(
        task = tcs.task,
        isOnline = true,
        docPath = "users/u1",
        operationType = OperationType.WRITE,
        pendingSyncTracker = tracker,
      )
    } catch (_: Exception) {
      caught = true
    }

    assertTrue(caught)
    assertFalse(tracker.hasPendingWrites.value)
  }
}
