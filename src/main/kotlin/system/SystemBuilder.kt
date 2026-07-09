package com.github.thomSipkens.system

import com.github.thomSipkens.SubSystem
import com.github.thomSipkens.SubSystemBuilder
import com.github.thomSipkens.SystemProperty

class SystemBuilder() {
    private val subSystemBuilders = mutableListOf<SubSystemBuilder>()
    private val internalSharedVars = mutableListOf<SystemProperty>()
    private var cooldown : Long = 5000L

    fun isDefined(varName : String) : Boolean {
        for (property in internalSharedVars) {
            if (property.getName() == varName) return true
        }
        return false
    }

    fun cooldown(cooldown : Long) {
        this.cooldown = cooldown
    }

    fun sharedVar(name : String, value : Any) {
        if (isDefined(name)) {
            throw Exception("[System] - Error - Could not register internal shared variable $name. This variable has a duplicate definition within its scope.")
        }
        internalSharedVars.add(SystemProperty(name, value))
    }

    fun sharedByteVar(name : String, value : Byte) {
        sharedVar(name, value)
    }

    fun sharedShortVar(name : String, value : Short) {
        sharedVar(name, value)
    }

    fun sharedIntVar(name : String, value : Int) {
        sharedVar(name, value)
    }

    fun sharedLongVar(name : String, value : Long) {
        sharedVar(name, value)
    }

    fun sharedFloatVar(name : String, value : Float) {
        sharedVar(name, value)
    }

    fun sharedDoubleVar(name : String, value : Double) {
        sharedVar(name, value)
    }

    fun sharedUByteVar(name : String, value : UByte) {
        sharedVar(name, value)
    }

    fun sharedUShortVar(name : String, value : UShort) {
        sharedVar(name, value)
    }

    fun sharedUIntVar(name : String, value : UInt) {
        sharedVar(name, value)
    }

    fun sharedULongVar(name : String, value : ULong) {
        sharedVar(name, value)
    }

    fun sharedBoolVar(name : String, value : Boolean) {
        sharedVar(name, value)
    }

    fun sharedCharVar(name : String, value : Char) {
        sharedVar(name, value)
    }

    fun sharedStringVar(name : String, value : String) {
        sharedVar(name, value)
    }

    fun subsystem(name : String, init : SubSystemBuilder.() -> Unit) {
        val subSystemBuilder = SubSystemBuilder(name)
        subSystemBuilder.init()
        subSystemBuilders.add(subSystemBuilder)
    }

    fun build() : EmulatorSystem {
        val foundNames = mutableListOf<String>()
        for (subsys in subSystemBuilders) {
            if (foundNames.contains(subsys.subSystemName)) {
                throw Exception("[system] - Error - Could not register Subsystem ${subsys.subSystemName}. A duplicate subsystem name was detected.")
            }
            foundNames.add(subsys.subSystemName)
        }

        val subSystems : List<SubSystem> = subSystemBuilders.map { it.build() }
        return EmulatorSystem(internalSharedVars, subSystems, cooldown)
    }
}