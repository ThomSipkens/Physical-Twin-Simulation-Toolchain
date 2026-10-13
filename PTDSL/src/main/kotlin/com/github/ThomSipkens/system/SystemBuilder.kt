package com.github.ThomSipkens.system

import com.github.ThomSipkens.system.variables.DetailedSystemVariable
import com.github.ThomSipkens.system.variables.SimplifiedSystemVariable
import com.github.ThomSipkens.system.variables.SystemVariable
import java.lang.Exception

sealed interface System {
    fun cooldown(cooldown : Long)
    fun subsystem(name : String, init : Subsystem.() -> Unit)
    fun systemVar(name : String, value : Any, visible : Boolean = true, mutable : Boolean = false)
    fun systemVar(name : String, value : Any, visibility : MutableList<String>, mutability : MutableList<String>)
    fun systemByteVar(name : String, value : Byte)
    fun systemShortVar(name : String, value : Short)
    fun systemIntVar(name : String, value : Int)
    fun systemLongVar(name : String, value : Long)
    fun systemFloatVar(name : String, value : Float)
    fun systemDoubleVar(name : String, value : Double)
    fun systemUByteVar(name : String, value : UByte)
    fun systemUShortVar(name : String, value : UShort)
    fun systemUIntVar(name : String, value : UInt)
    fun systemULongVar(name : String, value : ULong)
    fun systemStringVar(name : String, value : String)
    fun systemCharVar(name : String, value : Char)
    fun systemBoolVar(name : String, value : Boolean)
}

internal class SystemBuilder : System {
    private val subsystemBuilders = mutableListOf<SubsystemBuilder>()
    private val systemVariables = mutableListOf<SystemVariable>()
    private var cooldown : Long = 5000L

    private fun isDefined(varName : String) : Boolean {
        for (variable in systemVariables) {
            if (variable.name == varName) {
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

    override fun systemVar(name: String, value: Any, visible: Boolean, mutable: Boolean) {
        if (isDefined(name)) {
            throw Exception("[System] - Error - Could not register system variable $name. This variable has a duplicate definition within its scope.")
        }
        systemVariables.add(SimplifiedSystemVariable(name, value, visible, mutable))
    }

    override fun systemVar(name: String, value: Any, visibility: MutableList<String>, mutability : MutableList<String>) {
        if (isDefined(name)) {
            throw Exception("[System] - Error - Could not register system variable $name. This variable has a duplicate definition within its scope.")
        }
        systemVariables.add(DetailedSystemVariable(name, value, visibility, mutability))
    }

    override fun systemByteVar(name: String, value: Byte) {
        systemVar(name, value)
    }

    override fun systemShortVar(name: String, value: Short) {
        systemVar(name, value)
    }

    override fun systemIntVar(name: String, value: Int) {
        systemVar(name, value)
    }

    override fun systemLongVar(name: String, value: Long) {
        systemVar(name, value)
    }

    override fun systemFloatVar(name: String, value: Float) {
        systemVar(name, value)
    }

    override fun systemDoubleVar(name: String, value: Double) {
        systemVar(name, value)
    }

    override fun systemUByteVar(name: String, value: UByte) {
        systemVar(name, value)
    }

    override fun systemUShortVar(name: String, value: UShort) {
        systemVar(name, value)
    }

    override fun systemUIntVar(name: String, value: UInt) {
        systemVar(name, value)
    }

    override fun systemULongVar(name: String, value: ULong) {
        systemVar(name, value)
    }

    override fun systemStringVar(name: String, value: String) {
        systemVar(name, value)
    }

    override fun systemCharVar(name: String, value: Char) {
        systemVar(name, value)
    }

    override fun systemBoolVar(name: String, value: Boolean) {
        systemVar(name, value)
    }

    fun build() : SystemComponent {
        val foundNames = mutableListOf<String>()
        for (subsystem in subsystemBuilders) {
            if (foundNames.contains(subsystem.subSystemName)) {
                throw Exception("[system] - Error - Could not register Subsystem ${subsystem.subSystemName}. A duplicate subsystem name was detected.")
            }
            foundNames.add(subsystem.subSystemName)
        }

        val subSystems : List<SubsystemComponent> = subsystemBuilders.map { it.build() }
        return SystemComponent(systemVariables, subSystems, cooldown)
    }
}