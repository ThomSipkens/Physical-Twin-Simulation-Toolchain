package com.github.thomSipkens.system

import com.github.thomSipkens.properties.SystemProperty

data class EmulatorSystem(val sharedInternalVars : MutableList<SystemProperty>, val subSystems : List<SubSystem>, val cooldown : Long)