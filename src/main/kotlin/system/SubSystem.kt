package com.github.thomSipkens.system

import com.github.thomSipkens.SubsystemProperty

data class SubSystem(val name : String, val internalVars : MutableList<SubsystemProperty>, val rules : List<SystemRule>)