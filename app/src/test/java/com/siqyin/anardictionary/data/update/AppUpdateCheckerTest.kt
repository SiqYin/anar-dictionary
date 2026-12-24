package com.siqyin.anardictionary.data.update

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateCheckerTest {

    @Test
    fun semVerComparisonWorks() {
        assertFalse(SemVerComparator.isNewer("1.1.0", "1.1.0"))
        assertTrue(SemVerComparator.isNewer("1.1.1", "1.1.0"))
        assertTrue(SemVerComparator.isNewer("1.2.0", "1.1.0"))
        assertTrue(SemVerComparator.isNewer("2.0.0", "1.1.0"))
        assertFalse(SemVerComparator.isNewer("1.0.0", "1.1.0"))
        assertTrue(SemVerComparator.isNewer("v1.2.0", "1.1.0"))
    }

    @Test
    fun skippedVersionSuppressesOnlyThatVersion() {
        assertFalse(SemVerComparator.shouldPrompt("v1.2.0", "1.1.0", "v1.2.0"))
        assertFalse(SemVerComparator.shouldPrompt("1.2.0", "1.1.0", "v1.2.0"))
        assertTrue(SemVerComparator.shouldPrompt("v1.3.0", "1.1.0", "v1.2.0"))
        assertTrue(SemVerComparator.shouldPrompt("v1.2.0", "1.1.0", ""))
        assertFalse(SemVerComparator.shouldPrompt("v1.1.0", "1.1.0", ""))
    }
}
