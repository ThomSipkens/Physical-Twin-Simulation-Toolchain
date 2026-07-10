package com.github.thomSipkens.settings

class SettingsBuilder() {
    var overflowsettings : Feedback = Feedback.WARNINGS

    fun overflowFeedback(feedback : Feedback) {
        this.overflowsettings = feedback
    }

    fun build() : EmulatorSettings {
        return EmulatorSettings(Settings(overflowsettings))
    }
}