package com.github.thomSipkens.settings

import com.github.thomSipkens.Feedback
import com.github.thomSipkens.Settings

class SettingsBuilder() {
    var overflowsettings : Feedback = Feedback.WARNINGS

    fun overflowFeedback(feedback : Feedback) {
        this.overflowsettings = feedback
    }

    fun build() : EmulatorSettings {
        return EmulatorSettings(Settings(overflowsettings))
    }
}