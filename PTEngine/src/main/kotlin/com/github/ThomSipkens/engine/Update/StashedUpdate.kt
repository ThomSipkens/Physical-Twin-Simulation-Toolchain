package com.github.ThomSipkens.engine.Update

data class StashedUpdate(val varname : String, val computation : Any, val scope : String, val preserveType: Boolean)