package com.github.ThomSipkens.system.variables

import com.github.ThomSipkens.util.isAcceptableType
import com.github.ThomSipkens.util.serializer.AnySupportedTypeSerializer
import kotlinx.serialization.Serializable

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

@Serializable
sealed interface Variable {
    val name : String
    var value : Any
    var visibility : MutableSet<String>
    var mutability: MutableSet<String>
    var cooldown : Long
    var preserveType : Boolean
}

// There are two types of variables. System and subsystem variables. Both can be simplified or detailed.
// Simplified versus detailed is about the description of visibility and mutability.

@Serializable
sealed interface SystemVariable : Variable
@Serializable
sealed interface SubsystemVariable : Variable {
    val subsystemName : String
}

@Serializable
data class SimplifiedSystemVariable(override val name : String, @Serializable(AnySupportedTypeSerializer::class) override var value : Any, var visible : Boolean, var mutable : Boolean, override var mutability: MutableSet<String> = mutableSetOf(), override var visibility: MutableSet<String> = mutableSetOf(), override var cooldown : Long, override var preserveType: Boolean) : SystemVariable

@Serializable
data class DetailedSystemVariable(override val name : String , @Serializable(AnySupportedTypeSerializer::class) override var value : Any, override var visibility : MutableSet<String>, override var mutability : MutableSet<String>, override var cooldown : Long, override var preserveType: Boolean) : SystemVariable

@Serializable
data class DetailedSubsystemVariable(override val name : String, @Serializable(AnySupportedTypeSerializer::class) override var value : Any, override val subsystemName : String, override var visibility: MutableSet<String>, override var mutability: MutableSet<String>, override var cooldown : Long, override var preserveType: Boolean) : SubsystemVariable

@Serializable
data class SimplifiedSubsystemVariable(override val name : String, @Serializable(AnySupportedTypeSerializer::class) override var value : Any, override val subsystemName : String, var visible: Boolean, var mutable: Boolean, override var visibility: MutableSet<String> = mutableSetOf(), override var mutability: MutableSet<String> = mutableSetOf(), override var cooldown : Long, override var preserveType: Boolean) : SubsystemVariable