package com.github.ThomSipkens.system

import com.github.ThomSipkens.system.variables.SubsystemVariable
import com.github.ThomSipkens.system.rules.Rules
import com.github.ThomSipkens.system.rules.RulesBuilder
import com.github.ThomSipkens.system.variables.DetailedSubsystemVariable
import com.github.ThomSipkens.system.variables.SimplifiedSubsystemVariable
import java.lang.Exception

sealed interface Subsystem {
    fun rules(init : Rules.() -> Unit)
    fun subsystemVar(name : String, value : Any, visible : Boolean = false, mutable : Boolean = false)
    fun subsystemVar(name : String, value : Any, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun subsystemByteVar(name : String, value : Byte, visible : Boolean = false, mutable : Boolean = false)
    fun subsystemByteVar(name : String, value : Byte, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun subsystemShortVar(name : String, value : Short, visible : Boolean = false, mutable : Boolean = false)
    fun subsystemShortVar(name : String, value : Short, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun subsystemIntVar(name : String, value : Int, visible : Boolean = false, mutable : Boolean = false)
    fun subsystemIntVar(name : String, value : Int, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun subsystemLongVar(name : String, value : Long, visible : Boolean = false, mutable : Boolean = false)
    fun subsystemLongVar(name : String, value : Long, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun subsystemFloatVar(name : String, value : Float, visible : Boolean = false, mutable : Boolean = false)
    fun subsystemFloatVar(name : String, value : Float, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun subsystemDoubleVar(name : String, value : Double, visible : Boolean = false, mutable : Boolean = false)
    fun subsystemDoubleVar(name : String, value : Double, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun subsystemUByteVar(name : String, value : UByte, visible : Boolean = false, mutable : Boolean = false)
    fun subsystemUByteVar(name : String, value : UByte, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun subsystemUShortVar(name : String, value : UShort, visible : Boolean = false, mutable : Boolean = false)
    fun subsystemUShortVar(name : String, value : UShort, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun subsystemUIntVar(name : String, value : UInt, visible : Boolean = false, mutable : Boolean = false)
    fun subsystemUIntVar(name : String, value : UInt, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun subsystemULongVar(name : String, value : ULong, visible : Boolean = false, mutable : Boolean = false)
    fun subsystemULongVar(name : String, value : ULong, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun subsystemStringVar(name : String, value : String, visible : Boolean = false, mutable : Boolean = false)
    fun subsystemStringVar(name : String, value : String, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun subsystemCharVar(name : String, value : Char, visible : Boolean = false, mutable : Boolean = false)
    fun subsystemCharVar(name : String, value : Char, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun subsystemBoolVar(name : String, value : Boolean, visible : Boolean = false, mutable : Boolean = false)
    fun subsystemBoolVar(name : String, value : Boolean, visibility : MutableSet<String>, mutability : MutableSet<String>)
}

internal class SubsystemBuilder(val subSystemName : String) : Subsystem {
    private val rulesBuilder = RulesBuilder(subSystemName)
    private val subsystemVariables = mutableListOf<SubsystemVariable>()

    private fun isDefined(varName : String) : Boolean {
        for (variable in subsystemVariables) {
            if (variable.name == varName) {
                return true
            }
        }
        return false
    }

    override fun rules(init: Rules.() -> Unit) {
        rulesBuilder.init()
    }

    override fun subsystemVar(name: String, value: Any, visible : Boolean, mutable : Boolean) {
        if (isDefined(name)) {
            throw Exception("[System] - Error - Could not register subsystem variable $name. This variable has a duplicate definition within its scope.")
        }
        subsystemVariables.add(SimplifiedSubsystemVariable(name, value, subSystemName, visible, mutable))
    }

    override fun subsystemVar(name: String, value: Any, visibility: MutableSet<String>, mutability: MutableSet<String>) {
        if (isDefined(name)) {
            throw Exception("[System] - Error - Could not register subsystem variable $name. This variable has a duplicate definition within its scope.")
        }
        subsystemVariables.add(DetailedSubsystemVariable(name, value, subSystemName, visibility, mutability))
    }

    override fun subsystemByteVar(name: String, value: Byte, visible : Boolean, mutable : Boolean) {
        subsystemVar(name, value, visible, mutable)
    }

    override fun subsystemByteVar(name: String, value: Byte, visibility: MutableSet<String>, mutability: MutableSet<String>) {
        subsystemVar(name, value, visibility, mutability)
    }

    override fun subsystemShortVar(name: String, value: Short, visible : Boolean, mutable : Boolean) {
        subsystemVar(name, value, visible, mutable)
    }

    override fun subsystemShortVar(name: String, value: Short, visibility: MutableSet<String>, mutability: MutableSet<String>) {
        subsystemVar(name, value, visibility, mutability)
    }

    override fun subsystemIntVar(name: String, value: Int, visible : Boolean, mutable : Boolean) {
        subsystemVar(name, value, visible, mutable)
    }

    override fun subsystemIntVar(name: String, value: Int, visibility: MutableSet<String>, mutability: MutableSet<String>) {
        subsystemVar(name, value, visibility, mutability)
    }

    override fun subsystemLongVar(name: String, value: Long, visible : Boolean, mutable : Boolean) {
        subsystemVar(name, value, visible, mutable)
    }

    override fun subsystemLongVar(name: String, value: Long, visibility: MutableSet<String>, mutability: MutableSet<String>) {
        subsystemVar(name, value, visibility, mutability)
    }

    override fun subsystemFloatVar(name: String, value: Float, visible : Boolean, mutable : Boolean) {
        subsystemVar(name, value, visible, mutable)
    }

    override fun subsystemFloatVar(name: String, value: Float, visibility: MutableSet<String>, mutability: MutableSet<String>) {
        subsystemVar(name, value, visibility, mutability)
    }

    override fun subsystemDoubleVar(name: String, value: Double, visible : Boolean, mutable : Boolean) {
        subsystemVar(name, value, visible, mutable)
    }

    override fun subsystemDoubleVar(name: String, value: Double, visibility: MutableSet<String>, mutability: MutableSet<String>) {
        subsystemVar(name, value, visibility, mutability)
    }

    override fun subsystemUByteVar(name: String, value: UByte, visible : Boolean, mutable : Boolean) {
        subsystemVar(name, value, visible, mutable)
    }

    override fun subsystemUByteVar(name: String, value: UByte, visibility: MutableSet<String>, mutability: MutableSet<String>) {
        subsystemVar(name, value, visibility, mutability)
    }

    override fun subsystemUShortVar(name: String, value: UShort, visible : Boolean, mutable : Boolean) {
        subsystemVar(name, value, visible, mutable)
    }

    override fun subsystemUShortVar(name: String, value: UShort, visibility: MutableSet<String>, mutability: MutableSet<String>) {
        subsystemVar(name, value, visibility, mutability)
    }

    override fun subsystemUIntVar(name: String, value: UInt, visible : Boolean, mutable : Boolean) {
        subsystemVar(name, value, visible, mutable)
    }

    override fun subsystemUIntVar(name: String, value: UInt, visibility: MutableSet<String>, mutability: MutableSet<String>) {
        subsystemVar(name, value, visibility, mutability)
    }

    override fun subsystemULongVar(name: String, value: ULong, visible : Boolean, mutable : Boolean) {
        subsystemVar(name, value, visible, mutable)
    }

    override fun subsystemULongVar(name: String, value: ULong, visibility: MutableSet<String>, mutability: MutableSet<String>) {
        subsystemVar(name, value, visibility, mutability)
    }

    override fun subsystemStringVar(name: String, value: String, visible : Boolean, mutable : Boolean) {
        subsystemVar(name, value, visible, mutable)
    }

    override fun subsystemStringVar(name: String, value: String, visibility: MutableSet<String>, mutability: MutableSet<String>) {
        subsystemVar(name, value, visibility, mutability)
    }

    override fun subsystemCharVar(name: String, value: Char, visible : Boolean, mutable : Boolean) {
        subsystemVar(name, value, visible, mutable)
    }

    override fun subsystemCharVar(name: String, value: Char, visibility: MutableSet<String>, mutability: MutableSet<String>) {
        subsystemVar(name, value, visibility, mutability)
    }

    override fun subsystemBoolVar(name: String, value: Boolean, visible : Boolean, mutable : Boolean) {
        subsystemVar(name, value, visible, mutable)
    }

    override fun subsystemBoolVar(name: String, value: Boolean, visibility: MutableSet<String>, mutability: MutableSet<String>) {
        subsystemVar(name, value, visibility, mutability)
    }

    fun build() : SubsystemComponent = SubsystemComponent(subSystemName, subsystemVariables, rulesBuilder.build())
}