package com.github.thomSipkens.system

import com.github.thomSipkens.SubSystem
import com.github.thomSipkens.SystemProperty

data class EmulatorSystem(val sharedInternalVars : MutableList<SystemProperty>, val subSystems : List<SubSystem>, val cooldown : Long)