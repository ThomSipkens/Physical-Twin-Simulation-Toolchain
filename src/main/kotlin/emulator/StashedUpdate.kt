package com.github.thomSipkens.emulator

data class StashedUpdate(val varname : String, val computation : Any, val scope : String, val preserveType: Boolean)