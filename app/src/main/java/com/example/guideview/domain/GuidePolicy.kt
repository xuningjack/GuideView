package com.example.guideview.domain

/**
 * Shows the guide on first launch and again whenever [currentVersion] changes.
 * Completion is stored only after the user taps the enter button.
 */
object GuidePolicy {
    fun shouldShowGuide(completedVersion: String?, currentVersion: String): Boolean {
        return completedVersion != currentVersion
    }
}
