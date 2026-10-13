package com.github.ThomSipkens.system.variables

import com.github.ThomSipkens.util.serializer.AnySupportedTypeSerializer
import kotlinx.serialization.Serializable

@Serializable
sealed interface Variable {
    val name : String
    var value : Any
    var visible : Boolean
    var mutable : Boolean
}

@Serializable
data class SystemVariable(override val name : String, @Serializable(AnySupportedTypeSerializer::class) override var value : Any, override var visible: Boolean, override var mutable: Boolean
) : Variable

@Serializable
data class SubsystemVariable(override val name : String, @Serializable(AnySupportedTypeSerializer::class) override var value : Any, val subsystemName : String, override var visible: Boolean, override var mutable: Boolean
) : Variable