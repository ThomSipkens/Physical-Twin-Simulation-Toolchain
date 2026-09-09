package com.github.ThomSipkens.system

import com.github.ThomSipkens.properties.SystemVariable
import kotlinx.serialization.Serializable

@Serializable
data class SystemComponent(val sharedInternalVars : MutableList<SystemVariable>, val subSystems : List<SubsystemComponent>, val cooldown : Long)