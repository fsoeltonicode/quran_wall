package com.quranwall.blockerpoc

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TargetPackagePolicyTest {

    @Test
    fun recordsOnlyTheExplicitTestPackageOnWindowStateChange() {
        assertTrue(
            TargetPackagePolicy.shouldRecordWindowStateChange(
                isWindowStateChanged = true,
                packageName = TargetPackagePolicy.TEST_PACKAGE
            )
        )
    }

    @Test
    fun ignoresOtherPackages() {
        assertFalse(
            TargetPackagePolicy.shouldRecordWindowStateChange(
                isWindowStateChanged = true,
                packageName = "com.android.settings"
            )
        )
    }

    @Test
    fun ignoresMissingPackageName() {
        assertFalse(
            TargetPackagePolicy.shouldRecordWindowStateChange(
                isWindowStateChanged = true,
                packageName = null
            )
        )
    }

    @Test
    fun ignoresUnrelatedEventTypes() {
        assertFalse(
            TargetPackagePolicy.shouldRecordWindowStateChange(
                isWindowStateChanged = false,
                packageName = TargetPackagePolicy.TEST_PACKAGE
            )
        )
    }
}
