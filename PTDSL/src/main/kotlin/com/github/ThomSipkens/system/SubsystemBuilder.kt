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
    fun subsystemVar(name : String, value : Any, visibility : MutableList<String>, mutability : MutableList<String>)
    fun subsystemByteVar(name : String, value : Byte)
    fun subsystemShortVar(name : String, value : Short)
    fun subsystemIntVar(name : String, value : Int)
    fun subsystemLongVar(name : String, value : Long)
    fun subsystemFloatVar(name : String, value : Float)
    fun subsystemDoubleVar(name : String, value : Double)
    fun subsystemUByteVar(name : String, value : UByte)
    fun subsystemUShortVar(name : String, value : UShort)
    fun subsystemUIntVar(name : String, value : UInt)
    fun subsystemULongVar(name : String, value : ULong)
    fun subsystemStringVar(name : String, value : String)
    fun subsystemCharVar(name : String, value : Char)
    fun subsystemBoolVar(name : String, value : Boolean)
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

    override fun subsystemVar(name: String, value: Any, visibility: MutableList<String>, mutability: MutableList<String>) {
        if (isDefined(name)) {
            throw Exception("[System] - Error - Could not register subsystem variable $name. This variable has a duplicate definition within its scope.")
        }
        subsystemVariables.add(DetailedSubsystemVariable(name, value, subSystemName, visibility, mutability))
    }

    override fun subsystemByteVar(name: String, value: Byte) {
        subsystemVar(name, value)
    }

    override fun subsystemShortVar(name: String, value: Short) {
        subsystemVar(name, value)
    }

    override fun subsystemIntVar(name: String, value: Int) {
        subsystemVar(name, value)
    }

    override fun subsystemLongVar(name: String, value: Long) {
        subsystemVar(name, value)
    }

    override fun subsystemFloatVar(name: String, value: Float) {
        subsystemVar(name, value)
    }

    override fun subsystemDoubleVar(name: String, value: Double) {
        subsystemVar(name, value)
    }

    override fun subsystemUByteVar(name: String, value: UByte) {
        subsystemVar(name, value)
    }

    override fun subsystemUShortVar(name: String, value: UShort) {
        subsystemVar(name, value)
    }

    override fun subsystemUIntVar(name: String, value: UInt) {
        subsystemVar(name, value)
    }

    override fun subsystemULongVar(name: String, value: ULong) {
        subsystemVar(name, value)
    }

    override fun subsystemStringVar(name: String, value: String) {
        subsystemVar(name, value)
    }

    override fun subsystemCharVar(name: String, value: Char) {
        subsystemVar(name, value)
    }

    override fun subsystemBoolVar(name: String, value: Boolean) {
        subsystemVar(name, value)
    }

    fun build() : SubsystemComponent = SubsystemComponent(subSystemName, subsystemVariables, rulesBuilder.build())
}