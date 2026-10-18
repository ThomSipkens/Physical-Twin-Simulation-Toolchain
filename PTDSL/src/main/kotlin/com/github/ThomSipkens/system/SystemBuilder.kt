package com.github.ThomSipkens.system

import com.github.ThomSipkens.system.variables.DetailedSystemVariable
import com.github.ThomSipkens.system.variables.SimplifiedSystemVariable
import com.github.ThomSipkens.system.variables.SystemVariable
import com.github.ThomSipkens.util.MIN_COOLDOWN
import java.lang.Exception

sealed interface System {
    fun cooldown(cooldown : Long)
    fun subsystem(name : String, init : Subsystem.() -> Unit)
    fun systemVar(name : String, value : Any, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L)
    fun systemVar(name : String, value : Any, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L)
    fun systemByteVar(name : String, value : Byte, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L)
    fun systemByteVar(name : String, value : Byte, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L)
    fun systemShortVar(name : String, value : Short, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L)
    fun systemShortVar(name : String, value : Short, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L)
    fun systemIntVar(name : String, value : Int, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L)
    fun systemIntVar(name : String, value : Int, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L)
    fun systemLongVar(name : String, value : Long, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L)
    fun systemLongVar(name : String, value : Long, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L)
    fun systemFloatVar(name : String, value : Float, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L)
    fun systemFloatVar(name : String, value : Float, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L)
    fun systemDoubleVar(name : String, value : Double, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L)
    fun systemDoubleVar(name : String, value : Double, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L)
    fun systemUByteVar(name : String, value : UByte, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L)
    fun systemUByteVar(name : String, value : UByte, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L)
    fun systemUShortVar(name : String, value : UShort, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L)
    fun systemUShortVar(name : String, value : UShort, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L)
    fun systemUIntVar(name : String, value : UInt, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L)
    fun systemUIntVar(name : String, value : UInt, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L)
    fun systemULongVar(name : String, value : ULong, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L)
    fun systemULongVar(name : String, value : ULong, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L)
    fun systemStringVar(name : String, value : String, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L)
    fun systemStringVar(name : String, value : String, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L)
    fun systemCharVar(name : String, value : Char, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L)
    fun systemCharVar(name : String, value : Char, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L)
    fun systemBoolVar(name : String, value : Boolean, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L)
    fun systemBoolVar(name : String, value : Boolean, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L)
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

    override fun systemVar(name: String, value: Any, visible: Boolean, mutable: Boolean, cooldown : Long) {
        if (isDefined(name)) {
            throw Exception("[System] - Error - Could not register system variable $name. This variable has a duplicate definition within its scope.")
        }
        if (cooldown < MIN_COOLDOWN) {
            throw Exception("[System] - Error - Could not register system variable $name. The cooldown ($cooldown) is smaller than the minimum cooldown ($MIN_COOLDOWN).")
        }
        systemVariables.add(SimplifiedSystemVariable(name, value, visible, mutable, cooldown = cooldown))
    }

    override fun systemVar(name: String, value: Any, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long) {
        if (isDefined(name)) {
            throw Exception("[System] - Error - Could not register system variable $name. This variable has a duplicate definition within its scope.")
        }
        if (cooldown < MIN_COOLDOWN) {
            throw Exception("[System] - Error - Could not register system variable $name. The cooldown ($cooldown) is smaller than the minimum cooldown ($MIN_COOLDOWN).")
        }
        systemVariables.add(DetailedSystemVariable(name, value, visibility, mutability, cooldown = cooldown))
    }

    override fun systemByteVar(name: String, value: Byte, visible: Boolean, mutable: Boolean, cooldown : Long) {
        systemVar(name, value, visible, mutable, cooldown)
    }

    override fun systemByteVar(name: String, value: Byte, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long) {
        systemVar(name, value, visibility, mutability, cooldown)
    }

    override fun systemShortVar(name: String, value: Short, visible: Boolean, mutable: Boolean, cooldown : Long) {
        systemVar(name, value, visible, mutable, cooldown)
    }

    override fun systemShortVar(name: String, value: Short, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long) {
        systemVar(name, value, visibility, mutability, cooldown)
    }

    override fun systemIntVar(name: String, value: Int, visible: Boolean, mutable: Boolean, cooldown : Long) {
        systemVar(name, value, visible, mutable, cooldown)
    }

    override fun systemIntVar(name: String, value: Int, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long) {
        systemVar(name, value, visibility, mutability, cooldown)
    }

    override fun systemLongVar(name: String, value: Long, visible: Boolean, mutable: Boolean, cooldown : Long) {
        systemVar(name, value, visible, mutable, cooldown)
    }

    override fun systemLongVar(name: String, value: Long, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long) {
        systemVar(name, value, visibility, mutability, cooldown)
    }

    override fun systemFloatVar(name: String, value: Float, visible: Boolean, mutable: Boolean, cooldown : Long) {
        systemVar(name, value, visible, mutable, cooldown)
    }

    override fun systemFloatVar(name: String, value: Float, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long) {
        systemVar(name, value, visibility, mutability, cooldown)
    }

    override fun systemDoubleVar(name: String, value: Double, visible: Boolean, mutable: Boolean, cooldown : Long) {
        systemVar(name, value, visible, mutable, cooldown)
    }

    override fun systemDoubleVar(name: String, value: Double, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long) {
        systemVar(name, value, visibility, mutability, cooldown)
    }

    override fun systemUByteVar(name: String, value: UByte, visible: Boolean, mutable: Boolean, cooldown : Long) {
        systemVar(name, value, visible, mutable, cooldown)
    }

    override fun systemUByteVar(name: String, value: UByte, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long) {
        systemVar(name, value, visibility, mutability, cooldown)
    }

    override fun systemUShortVar(name: String, value: UShort, visible: Boolean, mutable: Boolean, cooldown : Long) {
        systemVar(name, value, visible, mutable, cooldown)
    }

    override fun systemUShortVar(name: String, value: UShort, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long) {
        systemVar(name, value, visibility, mutability, cooldown)
    }

    override fun systemUIntVar(name: String, value: UInt, visible: Boolean, mutable: Boolean, cooldown : Long) {
        systemVar(name, value, visible, mutable, cooldown)
    }

    override fun systemUIntVar(name: String, value: UInt, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long) {
        systemVar(name, value, visibility, mutability, cooldown)
    }

    override fun systemULongVar(name: String, value: ULong, visible: Boolean, mutable: Boolean, cooldown : Long) {
        systemVar(name, value, visible, mutable, cooldown)
    }

    override fun systemULongVar(name: String, value: ULong, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long) {
        systemVar(name, value, visibility, mutability, cooldown)
    }

    override fun systemStringVar(name: String, value: String, visible: Boolean, mutable: Boolean, cooldown : Long) {
        systemVar(name, value, visible, mutable, cooldown)
    }

    override fun systemStringVar(name: String, value: String, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long) {
        systemVar(name, value, visibility, mutability, cooldown)
    }

    override fun systemCharVar(name: String, value: Char, visible: Boolean, mutable: Boolean, cooldown : Long) {
        systemVar(name, value, visible, mutable, cooldown)
    }

    override fun systemCharVar(name: String, value: Char, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long) {
        systemVar(name, value, visibility, mutability, cooldown)
    }

    override fun systemBoolVar(name: String, value: Boolean, visible: Boolean, mutable: Boolean, cooldown : Long) {
        systemVar(name, value, visible, mutable, cooldown)
    }

    override fun systemBoolVar(name: String, value: Boolean, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long) {
        systemVar(name, value, visibility, mutability, cooldown)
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