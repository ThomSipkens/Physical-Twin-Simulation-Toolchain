package com.github.ThomSipkens.system

import com.github.ThomSipkens.system.variables.SubsystemVariable
import com.github.ThomSipkens.system.rules.RulesComponent
import kotlinx.serialization.Serializable

@Serializable
data class SubsystemComponent(val name : String, val subsystemVariables : MutableList<SubsystemVariable>, val rules : RulesComponent)