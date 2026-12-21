package com.cubyy.timer.scramble

import android.content.Context
import java.util.concurrent.Executors
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Keep one unused scramble per event. TNoodle's 3x3 searcher is thread-local,
 * so a single worker also avoids repeatedly initializing it on different threads.
 */
class ScrambleQueue(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences("scramble_queue", Context.MODE_PRIVATE)

    companion object {
        private val lock = Any()
        private val inFlight = mutableMapOf<String, Deferred<String>>()
        private val worker = Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "Cubyy-scrambles").apply { priority = Thread.NORM_PRIORITY - 1 }
        }.asCoroutineDispatcher()
        private val scope = CoroutineScope(SupervisorJob() + worker)
    }

    private fun generate(eventId: String): Deferred<String> =
        scope.async { ScrambleGenerator.generate(eventId) }

    suspend fun take(eventId: String): String {
        val pending = withContext(Dispatchers.IO) {
            synchronized(lock) {
                val cached = preferences.getString(eventId, null)
                if (cached != null) {
                    // Remove durably before handing it out, including across process restarts.
                    preferences.edit().remove(eventId).commit()
                    return@withContext CompletableDeferred(cached)
                }
                inFlight.remove(eventId) ?: generate(eventId)
            }
        }
        return pending.await()
    }

    fun prefetch(eventId: String) {
        scope.launch(Dispatchers.IO) {
            val pending = synchronized(lock) {
                if (preferences.contains(eventId) || inFlight.containsKey(eventId)) return@launch
                generate(eventId).also { inFlight[eventId] = it }
            }
            try {
                val scramble = pending.await()
                synchronized(lock) {
                    if (inFlight[eventId] === pending) {
                        preferences.edit().putString(eventId, scramble).commit()
                        inFlight.remove(eventId)
                    }
                }
            } catch (_: Exception) {
                synchronized(lock) {
                    if (inFlight[eventId] === pending) inFlight.remove(eventId)
                }
            }
        }
    }
}
