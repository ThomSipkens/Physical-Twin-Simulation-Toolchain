package com.github.ThomSipkens.settings

import kotlinx.serialization.Serializable

@Serializable
data class SettingsComponent(val overflowSettings : Feedback)