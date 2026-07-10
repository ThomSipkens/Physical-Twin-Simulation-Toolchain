package com.github.thomSipkens.system

import com.github.thomSipkens.properties.SubsystemProperty
import com.github.thomSipkens.system.rules.SystemRule

data class SubSystem(val name : String, val internalVars : MutableList<SubsystemProperty>, val rules : List<SystemRule>)