package com.github.ThomSipkens.settings

import com.github.ThomSipkens.util.DSLTag

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

@DSLTag
sealed interface Settings {
    fun overflowFeedback(feedback : Feedback)
}

// Build a Settings component
internal class SettingsBuilder : Settings {
    private var overflowSettings : Feedback = Feedback.WARNINGS

    // Set the overflow settings
    override fun overflowFeedback(feedback : Feedback) {
        this.overflowSettings = feedback
    }

    fun build() : SettingsComponent = SettingsComponent(overflowSettings)
}