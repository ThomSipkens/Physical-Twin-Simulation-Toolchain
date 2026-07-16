package com.github.ThomSipkens.system

import com.github.ThomSipkens.properties.SubsystemVariable

data class SubsystemComponent(val name : String, val internalVars : MutableList<SubsystemVariable>, val rules : List<SystemRule>)