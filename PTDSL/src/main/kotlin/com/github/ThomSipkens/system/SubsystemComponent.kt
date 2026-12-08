package com.github.ThomSipkens.system

import com.github.ThomSipkens.system.variables.SubsystemVariable
import com.github.ThomSipkens.system.rules.RulesComponent
import kotlinx.serialization.Serializable

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

@Serializable
data class SubsystemComponent(val name : String, val subsystemVariables : List<SubsystemVariable>, val rules : RulesComponent)