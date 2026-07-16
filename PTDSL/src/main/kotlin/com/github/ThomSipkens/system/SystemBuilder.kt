package com.github.ThomSipkens.system

import com.github.ThomSipkens.properties.SystemVariable
import java.lang.Exception

sealed interface System {
    fun cooldown(cooldown : Long)
    fun subsystem(name : String, init : Subsystem.() -> Unit)
    fun sharedVar(name : String, value : Any)
    fun sharedByteVar(name : String, value : Byte)
    fun sharedShortVar(name : String, value : Short)
    fun sharedIntVar(name : String, value : Int)
    fun sharedLongVar(name : String, value : Long)
    fun sharedFloatVar(name : String, value : Float)
    fun sharedDoubleVar(name : String, value : Double)
    fun sharedUByteVar(name : String, value : UByte)
    fun sharedUShortVar(name : String, value : UShort)
    fun sharedUIntVar(name : String, value : UInt)
    fun sharedULongVar(name : String, value : ULong)
    fun sharedStringVar(name : String, value : String)
    fun sharedCharVar(name : String, value : Char)
    fun sharedBoolVar(name : String, value : Boolean)
}

internal class SystemBuilder : System {
    private val subsystemBuilders = mutableListOf<SubsystemBuilder>()
    private val internalSharedVars = mutableListOf<SystemVariable>()
    private var cooldown : Long = 5000L

    private fun isDefined(varName : String) : Boolean {
        for (property in internalSharedVars) {
            if (property.name == varName) {
                return true
            }
        }
        return false
    }

    override fun cooldown(cooldown: Long) {
        this.cooldown = cooldown
    }

    override fun subsystem(name: String, init: Subsystem.() -> Unit) {
        val subSystemBuilder = SubsystemBuilder(name)
        subSystemBuilder.init()
        subsystemBuilders.add(subSystemBuilder)
    }

    override fun sharedVar(name: String, value: Any) {
        if (isDefined(name)) {
            throw Exception("[System] - Error - Could not register internal shared variable $name. This variable has a duplicate definition within its scope.")
        }
        internalSharedVars.add(SystemVariable(name, value))
    }

    override fun sharedByteVar(name: String, value: Byte) {
        sharedVar(name, value)
    }

    override fun sharedShortVar(name: String, value: Short) {
        sharedVar(name, value)
    }

    override fun sharedIntVar(name: String, value: Int) {
        sharedVar(name, value)
    }

    override fun sharedLongVar(name: String, value: Long) {
        sharedVar(name, value)
    }

    override fun sharedFloatVar(name: String, value: Float) {
        sharedVar(name, value)
    }

    override fun sharedDoubleVar(name: String, value: Double) {
        sharedVar(name, value)
    }

    override fun sharedUByteVar(name: String, value: UByte) {
        sharedVar(name, value)
    }

    override fun sharedUShortVar(name: String, value: UShort) {
        sharedVar(name, value)
    }

    override fun sharedUIntVar(name: String, value: UInt) {
        sharedVar(name, value)
    }

    override fun sharedULongVar(name: String, value: ULong) {
        sharedVar(name, value)
    }

    override fun sharedStringVar(name: String, value: String) {
        sharedVar(name, value)
    }

    override fun sharedCharVar(name: String, value: Char) {
        sharedVar(name, value)
    }

    override fun sharedBoolVar(name: String, value: Boolean) {
        sharedVar(name, value)
    }

    fun build() : SystemComponent {
        val foundNames = mutableListOf<String>()
        for (subsys in subsystemBuilders) {
            if (foundNames.contains(subsys.subSystemName)) {
                throw Exception("[system] - Error - Could not register Subsystem ${subsys.subSystemName}. A duplicate subsystem name was detected.")
            }
            foundNames.add(subsys.subSystemName)
        }

        val subSystems : List<SubsystemComponent> = subsystemBuilders.map { it.build() }
        return SystemComponent(internalSharedVars, subSystems, cooldown)
    }
}