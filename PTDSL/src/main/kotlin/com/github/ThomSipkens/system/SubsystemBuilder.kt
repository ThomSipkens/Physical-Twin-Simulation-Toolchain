package com.github.ThomSipkens.system

import com.github.ThomSipkens.properties.SubsystemVariable
import com.github.ThomSipkens.system.rules.Rules
import com.github.ThomSipkens.system.rules.RulesBuilder
import java.lang.Exception

sealed interface Subsystem {
    fun rules(init : Rules.() -> Unit)
    fun internalVar(name : String, value : Any)
    fun internalByteVar(name : String, value : Byte)
    fun internalShortVar(name : String, value : Short)
    fun internalIntVar(name : String, value : Int)
    fun internalLongVar(name : String, value : Long)
    fun internalFloatVar(name : String, value : Float)
    fun internalDoubleVar(name : String, value : Double)
    fun internalUByteVar(name : String, value : UByte)
    fun internalUShortVar(name : String, value : UShort)
    fun internalUIntVar(name : String, value : UInt)
    fun internalULongVar(name : String, value : ULong)
    fun internalStringVar(name : String, value : String)
    fun internalCharVar(name : String, value : Char)
    fun internalBoolVar(name : String, value : Boolean)
}

internal class SubsystemBuilder(val subSystemName : String) : Subsystem {
    private val rulesBuilder = RulesBuilder(subSystemName)
    private val internalVars = mutableListOf<SubsystemVariable>()

    private fun isDefined(varName : String) : Boolean {
        for (property in internalVars) {
            if (property.name == varName) {
                return true
            }
        }
        return false
    }

    override fun rules(init: Rules.() -> Unit) {
        rulesBuilder.init()
    }

    override fun internalVar(name: String, value: Any) {
        if (isDefined(name)) {
            throw Exception("[System] - Error - Could not register internal subsystem variable $name. This variable has a duplicate definition within its scope.")
        }
        internalVars.add(SubsystemVariable(name, value, subSystemName))
    }

    override fun internalByteVar(name: String, value: Byte) {
        internalVar(name, value)
    }

    override fun internalShortVar(name: String, value: Short) {
        internalVar(name, value)
    }

    override fun internalIntVar(name: String, value: Int) {
        internalVar(name, value)
    }

    override fun internalLongVar(name: String, value: Long) {
        internalVar(name, value)
    }

    override fun internalFloatVar(name: String, value: Float) {
        internalVar(name, value)
    }

    override fun internalDoubleVar(name: String, value: Double) {
        internalVar(name, value)
    }

    override fun internalUByteVar(name: String, value: UByte) {
        internalVar(name, value)
    }

    override fun internalUShortVar(name: String, value: UShort) {
        internalVar(name, value)
    }

    override fun internalUIntVar(name: String, value: UInt) {
        internalVar(name, value)
    }

    override fun internalULongVar(name: String, value: ULong) {
        internalVar(name, value)
    }

    override fun internalStringVar(name: String, value: String) {
        internalVar(name, value)
    }

    override fun internalCharVar(name: String, value: Char) {
        internalVar(name, value)
    }

    override fun internalBoolVar(name: String, value: Boolean) {
        internalVar(name, value)
    }

    fun build() : SubsystemComponent = SubsystemComponent(subSystemName, internalVars, rulesBuilder.build())
}