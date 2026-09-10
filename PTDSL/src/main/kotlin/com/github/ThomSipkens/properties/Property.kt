package com.github.ThomSipkens.properties

import com.github.ThomSipkens.util.serializer.AnySupportedTypeSerializer
import kotlinx.serialization.Serializable

@Serializable
sealed interface Property {
    val name : String
    var value : Any
}
@Serializable
data class ObserveProperty(override val name : String, @Serializable(AnySupportedTypeSerializer::class) override var value : Any) : Property

@Serializable
data class ActuateProperty(override val name: String, @Serializable(AnySupportedTypeSerializer::class) override var value : Any) : Property

@Serializable
data class SystemVariable(override val name : String, @Serializable(AnySupportedTypeSerializer::class) override var value : Any) : Property

@Serializable
data class SubsystemVariable(override val name : String, @Serializable(AnySupportedTypeSerializer::class) override var value : Any, val subsystemName : String) : Property