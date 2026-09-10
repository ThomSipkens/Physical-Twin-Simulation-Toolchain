package com.github.ThomSipkens.settings

import com.github.ThomSipkens.util.DSLTag

@DSLTag
sealed interface Settings {
    fun overflowFeedback(feedback : Feedback)
}

internal class SettingsBuilder : Settings {
    private var overflowSettings : Feedback = Feedback.WARNINGS

    override fun overflowFeedback(feedback : Feedback) {
        this.overflowSettings = feedback
    }

    fun build() : SettingsComponent = SettingsComponent(overflowSettings)
}