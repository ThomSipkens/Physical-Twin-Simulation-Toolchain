package com.github.ThomSipkens.system

import com.github.ThomSipkens.properties.SubsystemVariable
import com.github.ThomSipkens.system.rules.RulesComponent

data class SubsystemComponent(val name : String, val internalVars : MutableList<SubsystemVariable>, val rules : RulesComponent)