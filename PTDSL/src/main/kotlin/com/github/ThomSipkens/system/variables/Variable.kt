package com.github.ThomSipkens.system.variables

import com.github.ThomSipkens.util.serializer.AnySupportedTypeSerializer
import kotlinx.serialization.Serializable

@Serializable
sealed interface Variable {
    val name : String
    var value : Any
    var visibility : MutableList<String>
    var mutability: MutableList<String>
}

@Serializable
sealed interface SystemVariable : Variable

@Serializable
sealed interface SubsystemVariable : Variable {
    val subsystemName : String
}

@Serializable
data class SimplifiedSystemVariable(override val name : String, @Serializable(AnySupportedTypeSerializer::class) override var value : Any, var visible : Boolean, var mutable : Boolean, override var mutability: MutableList<String> = mutableListOf(), override var visibility: MutableList<String> = mutableListOf()) : SystemVariable

@Serializable
data class DetailedSystemVariable(override val name : String , @Serializable(AnySupportedTypeSerializer::class) override var value : Any, override var visibility : MutableList<String>, override var mutability : MutableList<String>) : SystemVariable

@Serializable
data class DetailedSubsystemVariable(override val name : String, @Serializable(AnySupportedTypeSerializer::class) override var value : Any, override val subsystemName : String, override var visibility: MutableList<String>, override var mutability: MutableList<String>) : SubsystemVariable

@Serializable
data class SimplifiedSubsystemVariable(override val name : String, @Serializable(AnySupportedTypeSerializer::class) override var value : Any, override val subsystemName : String, var visible: Boolean, var mutable: Boolean, override var visibility: MutableList<String> = mutableListOf(), override var mutability: MutableList<String> = mutableListOf()) : SubsystemVariable