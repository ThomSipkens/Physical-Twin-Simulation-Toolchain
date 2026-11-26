package com.github.ThomSipkens.system

import com.github.ThomSipkens.system.variables.SystemVariable
import kotlinx.serialization.Serializable

@Serializable
data class SystemComponent(val systemVariables : List<SystemVariable>, val subSystems : List<SubsystemComponent>)