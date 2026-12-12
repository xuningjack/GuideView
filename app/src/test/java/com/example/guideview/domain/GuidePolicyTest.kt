package com.example.guideview.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GuidePolicyTest {
    @Test
    fun firstLaunchShowsGuide() {
        assertTrue(GuidePolicy.shouldShowGuide(completedVersion = null, currentVersion = "2.0"))
    }

    @Test
    fun sameVersionSkipsGuide() {
        assertFalse(GuidePolicy.shouldShowGuide(completedVersion = "2.0", currentVersion = "2.0"))
    }

    @Test
    fun versionChangeShowsGuideAgain() {
        assertTrue(GuidePolicy.shouldShowGuide(completedVersion = "1.0", currentVersion = "2.0"))
    }
}
