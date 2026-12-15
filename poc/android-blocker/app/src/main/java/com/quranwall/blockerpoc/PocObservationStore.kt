package com.quranwall.blockerpoc

import android.content.Context
import android.os.SystemClock

/**
 * Stores only a local counter and monotonic timestamp for the one test package.
 * No event text, screen hierarchy, audio, or network sync is used.
 */
internal object PocObservationStore {
    private const val PREFS_NAME = "gate0_observation_state"
    private const val KEY_MATCH_COUNT = "match_count"
    private const val KEY_LAST_MATCH_ELAPSED = "last_match_elapsed"

    private val lock = Any()

    fun recordTargetMatch(context: Context) {
        synchronized(lock) {
            val prefs = context.applicationContext.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
            )
            val nextCount = prefs.getInt(KEY_MATCH_COUNT, 0) + 1
            prefs.edit()
                .putInt(KEY_MATCH_COUNT, nextCount)
                .putLong(KEY_LAST_MATCH_ELAPSED, SystemClock.elapsedRealtime())
                .apply()
        }
    }

    fun matchCount(context: Context): Int {
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_MATCH_COUNT, 0)
    }

    fun lastMatchElapsed(context: Context): Long {
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getLong(KEY_LAST_MATCH_ELAPSED, 0L)
    }

    fun reset(context: Context) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }
}
