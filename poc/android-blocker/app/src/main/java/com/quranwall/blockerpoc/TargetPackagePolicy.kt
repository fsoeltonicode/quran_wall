package com.quranwall.blockerpoc

/**
 * Deliberately narrow policy for the Gate 0 detection-only PoC.
 * This is a test target, not the Quran Wall production app catalog.
 */
internal object TargetPackagePolicy {
    const val TEST_PACKAGE: String = "com.android.chrome"

    fun shouldRecordWindowStateChange(
        isWindowStateChanged: Boolean,
        packageName: String?
    ): Boolean {
        return isWindowStateChanged && packageName == TEST_PACKAGE
    }
}
