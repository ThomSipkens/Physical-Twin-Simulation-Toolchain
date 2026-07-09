package com.github.thomSipkens.system

import com.github.thomSipkens.RulesBuilder
import com.github.thomSipkens.SubSystem
import com.github.thomSipkens.SubsystemProperty

class SubSystemBuilder(val subSystemName : String) {
    private val rulesBuilder = RulesBuilder(subSystemName)
    private val internalVars = mutableListOf<SubsystemProperty>()

    fun isDefined(varName : String) : Boolean {
        for (property in internalVars) {
            if (property.getName() == varName) return true
        }
        return false
    }

    fun internalVar(name : String, value : Any) {
        if (isDefined(name)) {
            throw Exception("[System] - Error - Could not register internal subsystem variable $name. This variable has a duplicate definition within its scope.")
        }
        internalVars.add(SubsystemProperty(name, value, subSystemName))
    }

    fun internalByteVar(name : String, value : Byte) {
        internalVar(name, value)
    }

    fun internalShortVar(name : String, value : Short) {
        internalVar(name, value)
    }

    fun internalIntVar(name : String, value : Int) {
        internalVar(name, value)
    }

    fun internalLongVar(name : String, value : Long) {
        internalVar(name, value)
    }

    fun internalFloatVar(name : String, value : Float) {
        internalVar(name, value)
    }

    fun internalDoubleVar(name : String, value : Double) {
        internalVar(name, value)
    }

    fun internalUByteVar(name : String, value : UByte) {
        internalVar(name, value)
    }

    fun internalUShortVar(name : String, value : UShort) {
        internalVar(name, value)
    }

    fun internalUIntVar(name : String, value : UInt) {
        internalVar(name, value)
    }

    fun internalULongVar(name : String, value : ULong) {
        internalVar(name, value)
    }

    fun internalBoolVar(name : String, value : Boolean) {
        internalVar(name, value)
    }

    fun internalCharVar(name : String, value : Char) {
        internalVar(name, value)
    }

    fun internalStringVar(name : String, value : String) {
        internalVar(name, value)
    }

    fun rules(init : RulesBuilder.() -> Unit) {
        rulesBuilder.init()
    }

    fun build() : SubSystem {
        return SubSystem(subSystemName,internalVars, rulesBuilder.build())
    }
}