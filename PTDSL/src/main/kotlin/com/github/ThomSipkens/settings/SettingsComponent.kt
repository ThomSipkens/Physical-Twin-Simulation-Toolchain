package com.github.ThomSipkens.settings

import kotlinx.serialization.Serializable

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

@Serializable
data class SettingsComponent(val overflowSettings : Feedback)