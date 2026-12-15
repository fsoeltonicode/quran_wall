package com.quranwall.blockerpoc

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

/**
 * Detection-only service for Gate 0.
 *
 * Intentionally reads only eventType and packageName. Do not add calls to
 * event.text, event.source, rootInActiveWindow, windows, gestures, or screenshots.
 */
class TargetForegroundAccessibilityService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        val isWindowStateChanged =
            event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
        val packageName = event.packageName?.toString()

        if (!TargetPackagePolicy.shouldRecordWindowStateChange(
                isWindowStateChanged = isWindowStateChanged,
                packageName = packageName
            )
        ) {
            return
        }

        PocObservationStore.recordTargetMatch(applicationContext)
    }

    override fun onInterrupt() {
        // No blocking state exists in this PoC. Interruption has no enforcement effect.
    }
}
