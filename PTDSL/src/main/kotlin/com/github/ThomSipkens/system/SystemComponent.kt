package com.github.ThomSipkens.system

import com.github.ThomSipkens.properties.SystemVariable

data class SystemComponent(val sharedInternalVars : MutableList<SystemVariable>, val subSystems : List<SubsystemComponent>, val cooldown : Long)