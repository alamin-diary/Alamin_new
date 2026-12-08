package com.example.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

enum class WriteOutcome {
  SYNCED,
  QUEUED_OFFLINE,
}

class PendingSyncTracker {
  private val lock = Any()
  private val pendingBySource = mutableMapOf<String, Boolean>()
  private var pendingTaskCount = 0

  private val _hasPendingWrites = MutableStateFlow(false)
  val hasPendingWrites: StateFlow<Boolean> = _hasPendingWrites.asStateFlow()

  fun setSourcePending(sourceKey: String, hasPending: Boolean) {
    val next =
      synchronized(lock) {
        if (hasPending) {
          pendingBySource[sourceKey] = true
        } else {
          pendingBySource.remove(sourceKey)
        }
        pendingTaskCount > 0 || pendingBySource.values.any { it }
      }
    _hasPendingWrites.value = next
  }

  fun trackPendingTask(task: Task<*>) {
    if (task.isComplete) return
    val afterStart =
      synchronized(lock) {
        pendingTaskCount += 1
        true
      }
    _hasPendingWrites.value = afterStart
    task.addOnCompleteListener {
      val afterFinish =
        synchronized(lock) {
          pendingTaskCount = (pendingTaskCount - 1).coerceAtLeast(0)
          pendingTaskCount > 0 || pendingBySource.values.any { it }
        }
      _hasPendingWrites.value = afterFinish
    }
  }

  fun clearAll() {
    synchronized(lock) {
      pendingBySource.clear()
      pendingTaskCount = 0
    }
    _hasPendingWrites.value = false
  }
}

object NetworkConnectivityMonitor {
  fun isOnline(context: Context): Boolean {
    return runCatching {
      val cm =
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE)
          as? ConnectivityManager ?: return@runCatching true
      val network = cm.activeNetwork ?: return@runCatching false
      val capabilities = cm.getNetworkCapabilities(network) ?: return@runCatching false
      capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }.getOrDefault(true)
  }

  fun observeIsOnline(context: Context): Flow<Boolean> =
    callbackFlow {
      val appContext = context.applicationContext
      val cm =
        runCatching {
          appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        }.getOrNull()

      if (cm == null) {
        trySend(true)
        awaitClose {}
        return@callbackFlow
      }

      trySend(isOnline(appContext))

      val callback =
        object : ConnectivityManager.NetworkCallback() {
          override fun onAvailable(network: Network) {
            trySend(isOnline(appContext))
          }

          override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities,
          ) {
            val online =
              networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            trySend(online)
          }

          override fun onLost(network: Network) {
            trySend(isOnline(appContext))
          }

          override fun onUnavailable() {
            trySend(false)
          }
        }

      val registered =
        runCatching {
          cm.registerDefaultNetworkCallback(callback)
          true
        }.getOrDefault(false)

      awaitClose {
        if (registered) {
          runCatching { cm.unregisterNetworkCallback(callback) }
        }
      }
    }.distinctUntilChanged()
}

private const val ONLINE_ACK_TIMEOUT_MS = 1800L
private const val OFFLINE_LOCAL_CHECK_MS = 120L

suspend fun awaitOptimisticWrite(
  task: Task<Void>,
  isOnline: Boolean,
  docPath: String,
  operationType: OperationType,
  pendingSyncTracker: PendingSyncTracker? = null,
): WriteOutcome {
  task.addOnFailureListener { error ->
    handleFirestoreError(error, operationType, docPath)
  }
  val timeoutMs = if (isOnline) ONLINE_ACK_TIMEOUT_MS else OFFLINE_LOCAL_CHECK_MS
  var acked = false
  withTimeoutOrNull(timeoutMs) {
    task.await()
    acked = true
  }
  return if (acked) {
    WriteOutcome.SYNCED
  } else {
    pendingSyncTracker?.trackPendingTask(task)
    WriteOutcome.QUEUED_OFFLINE
  }
}
