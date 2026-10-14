package com.github.ThomSipkens.system

import com.github.ThomSipkens.system.variables.DetailedSystemVariable
import com.github.ThomSipkens.system.variables.SimplifiedSystemVariable
import com.github.ThomSipkens.system.variables.SystemVariable
import java.lang.Exception

sealed interface System {
    fun cooldown(cooldown : Long)
    fun subsystem(name : String, init : Subsystem.() -> Unit)
    fun systemVar(name : String, value : Any, visible : Boolean = true, mutable : Boolean = false)
    fun systemVar(name : String, value : Any, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun systemByteVar(name : String, value : Byte, visible : Boolean = true, mutable : Boolean = false)
    fun systemByteVar(name : String, value : Byte, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun systemShortVar(name : String, value : Short, visible : Boolean = true, mutable : Boolean = false)
    fun systemShortVar(name : String, value : Short, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun systemIntVar(name : String, value : Int, visible : Boolean = true, mutable : Boolean = false)
    fun systemIntVar(name : String, value : Int, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun systemLongVar(name : String, value : Long, visible : Boolean = true, mutable : Boolean = false)
    fun systemLongVar(name : String, value : Long, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun systemFloatVar(name : String, value : Float, visible : Boolean = true, mutable : Boolean = false)
    fun systemFloatVar(name : String, value : Float, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun systemDoubleVar(name : String, value : Double, visible : Boolean = true, mutable : Boolean = false)
    fun systemDoubleVar(name : String, value : Double, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun systemUByteVar(name : String, value : UByte, visible : Boolean = true, mutable : Boolean = false)
    fun systemUByteVar(name : String, value : UByte, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun systemUShortVar(name : String, value : UShort, visible : Boolean = true, mutable : Boolean = false)
    fun systemUShortVar(name : String, value : UShort, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun systemUIntVar(name : String, value : UInt, visible : Boolean = true, mutable : Boolean = false)
    fun systemUIntVar(name : String, value : UInt, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun systemULongVar(name : String, value : ULong, visible : Boolean = true, mutable : Boolean = false)
    fun systemULongVar(name : String, value : ULong, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun systemStringVar(name : String, value : String, visible : Boolean = true, mutable : Boolean = false)
    fun systemStringVar(name : String, value : String, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun systemCharVar(name : String, value : Char, visible : Boolean = true, mutable : Boolean = false)
    fun systemCharVar(name : String, value : Char, visibility : MutableSet<String>, mutability : MutableSet<String>)
    fun systemBoolVar(name : String, value : Boolean, visible : Boolean = true, mutable : Boolean = false)
    fun systemBoolVar(name : String, value : Boolean, visibility : MutableSet<String>, mutability : MutableSet<String>)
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

    override fun systemVar(name: String, value: Any, visibility: MutableSet<String>, mutability : MutableSet<String>) {
        if (isDefined(name)) {
            throw Exception("[System] - Error - Could not register system variable $name. This variable has a duplicate definition within its scope.")
        }
        systemVariables.add(DetailedSystemVariable(name, value, visibility, mutability))
    }

    override fun systemByteVar(name: String, value: Byte, visible: Boolean, mutable: Boolean) {
        systemVar(name, value, visible, mutable)
    }

    override fun systemByteVar(name: String, value: Byte, visibility: MutableSet<String>, mutability : MutableSet<String>) {
        systemVar(name, value, visibility, mutability)
    }

    override fun systemShortVar(name: String, value: Short, visible: Boolean, mutable: Boolean) {
        systemVar(name, value, visible, mutable)
    }

    override fun systemShortVar(name: String, value: Short, visibility: MutableSet<String>, mutability : MutableSet<String>) {
        systemVar(name, value, visibility, mutability)
    }

    override fun systemIntVar(name: String, value: Int, visible: Boolean, mutable: Boolean) {
        systemVar(name, value, visible, mutable)
    }

    override fun systemIntVar(name: String, value: Int, visibility: MutableSet<String>, mutability : MutableSet<String>) {
        systemVar(name, value, visibility, mutability)
    }

    override fun systemLongVar(name: String, value: Long, visible: Boolean, mutable: Boolean) {
        systemVar(name, value, visible, mutable)
    }

    override fun systemLongVar(name: String, value: Long, visibility: MutableSet<String>, mutability : MutableSet<String>) {
        systemVar(name, value, visibility, mutability)
    }

    override fun systemFloatVar(name: String, value: Float, visible: Boolean, mutable: Boolean) {
        systemVar(name, value, visible, mutable)
    }

    override fun systemFloatVar(name: String, value: Float, visibility: MutableSet<String>, mutability : MutableSet<String>) {
        systemVar(name, value, visibility, mutability)
    }

    override fun systemDoubleVar(name: String, value: Double, visible: Boolean, mutable: Boolean) {
        systemVar(name, value, visible, mutable)
    }

    override fun systemDoubleVar(name: String, value: Double, visibility: MutableSet<String>, mutability : MutableSet<String>) {
        systemVar(name, value, visibility, mutability)
    }

    override fun systemUByteVar(name: String, value: UByte, visible: Boolean, mutable: Boolean) {
        systemVar(name, value, visible, mutable)
    }

    override fun systemUByteVar(name: String, value: UByte, visibility: MutableSet<String>, mutability : MutableSet<String>) {
        systemVar(name, value, visibility, mutability)
    }

    override fun systemUShortVar(name: String, value: UShort, visible: Boolean, mutable: Boolean) {
        systemVar(name, value, visible, mutable)
    }

    override fun systemUShortVar(name: String, value: UShort, visibility: MutableSet<String>, mutability : MutableSet<String>) {
        systemVar(name, value, visibility, mutability)
    }

    override fun systemUIntVar(name: String, value: UInt, visible: Boolean, mutable: Boolean) {
        systemVar(name, value, visible, mutable)
    }

    override fun systemUIntVar(name: String, value: UInt, visibility: MutableSet<String>, mutability : MutableSet<String>) {
        systemVar(name, value, visibility, mutability)
    }

    override fun systemULongVar(name: String, value: ULong, visible: Boolean, mutable: Boolean) {
        systemVar(name, value, visible, mutable)
    }

    override fun systemULongVar(name: String, value: ULong, visibility: MutableSet<String>, mutability : MutableSet<String>) {
        systemVar(name, value, visibility, mutability)
    }

    override fun systemStringVar(name: String, value: String, visible: Boolean, mutable: Boolean) {
        systemVar(name, value, visible, mutable)
    }

    override fun systemStringVar(name: String, value: String, visibility: MutableSet<String>, mutability : MutableSet<String>) {
        systemVar(name, value, visibility, mutability)
    }

    override fun systemCharVar(name: String, value: Char, visible: Boolean, mutable: Boolean) {
        systemVar(name, value, visible, mutable)
    }

    override fun systemCharVar(name: String, value: Char, visibility: MutableSet<String>, mutability : MutableSet<String>) {
        systemVar(name, value, visibility, mutability)
    }

    override fun systemBoolVar(name: String, value: Boolean, visible: Boolean, mutable: Boolean) {
        systemVar(name, value, visible, mutable)
    }

    override fun systemBoolVar(name: String, value: Boolean, visibility: MutableSet<String>, mutability : MutableSet<String>) {
        systemVar(name, value, visibility, mutability)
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