package com.github.ThomSipkens.properties

sealed interface Property {
    val name : String
    var value : Any
}

data class ObserveProperty(override val name : String, override var value : Any) : Property

data class ActuateProperty(override val name: String, override var value : Any) : Property

data class SystemVariable(override val name : String, override var value : Any) : Property

data class SubsystemVariable(override val name : String, override var value : Any, val subsystemName : String) : Property