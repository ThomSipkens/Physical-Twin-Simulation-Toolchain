package com.github.ThomSipkens.system

import com.github.ThomSipkens.system.variables.DetailedSystemVariable
import com.github.ThomSipkens.system.variables.SimplifiedSystemVariable
import com.github.ThomSipkens.system.variables.SystemVariable
import com.github.ThomSipkens.util.DSLTag
import com.github.ThomSipkens.util.MIN_COOLDOWN
import java.lang.Exception

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

@DSLTag
sealed interface System {
    fun subsystem(name : String, init : Subsystem.() -> Unit)
    fun s(vararg elements: String): MutableSet<String>
    fun systemVar(name : String, value : Any, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemVar(name : String, value : Any, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemByteVar(name : String, value : Byte, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemByteVar(name : String, value : Byte, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemShortVar(name : String, value : Short, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemShortVar(name : String, value : Short, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemIntVar(name : String, value : Int, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemIntVar(name : String, value : Int, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemLongVar(name : String, value : Long, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemLongVar(name : String, value : Long, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemFloatVar(name : String, value : Float, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemFloatVar(name : String, value : Float, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemDoubleVar(name : String, value : Double, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemDoubleVar(name : String, value : Double, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemUByteVar(name : String, value : UByte, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemUByteVar(name : String, value : UByte, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemUShortVar(name : String, value : UShort, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemUShortVar(name : String, value : UShort, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemUIntVar(name : String, value : UInt, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemUIntVar(name : String, value : UInt, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemULongVar(name : String, value : ULong, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemULongVar(name : String, value : ULong, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemStringVar(name : String, value : String, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemStringVar(name : String, value : String, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemCharVar(name : String, value : Char, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemCharVar(name : String, value : Char, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemBoolVar(name : String, value : Boolean, visible : Boolean = true, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun systemBoolVar(name : String, value : Boolean, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
}

// Build a System component
internal class SystemBuilder : System {
    private val subsystemBuilders = mutableListOf<SubsystemBuilder>()
    private val systemVariables = mutableListOf<SystemVariable>()

    private fun isDefined(varName : String) : Boolean {
        for (variable in systemVariables) {
            if (variable.name == varName) {
                return true
            }
        }
        return false
    }

    // Create a Subsystem component
    override fun subsystem(name: String, init: Subsystem.() -> Unit) {
        val subSystemBuilder = SubsystemBuilder(name)
        subSystemBuilder.init()
        subsystemBuilders.add(subSystemBuilder)
    }

    // Function to create a mutable set to user-friendly definitions of visibility and mutability sets
    override fun s(vararg elements: String): MutableSet<String> = mutableSetOf(*elements)

    // Create systemvariables, simplified or detailed. You can use type names in the functions for clarity.

    override fun systemVar(name: String, value: Any, visible: Boolean, mutable: Boolean, cooldown : Long, preserveType: Boolean) {
        if (isDefined(name)) {
            throw Exception("[System] - Error - Could not register system variable $name. This variable has a duplicate definition within its scope.")
        }
        if (cooldown < MIN_COOLDOWN) {
            throw Exception("[System] - Error - Could not register system variable $name. The cooldown ($cooldown) is smaller than the minimum cooldown ($MIN_COOLDOWN).")
        }
        systemVariables.add(SimplifiedSystemVariable(name, value, visible, mutable, cooldown = cooldown, preserveType = preserveType))
    }

    override fun systemVar(name: String, value: Any, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        if (isDefined(name)) {
            throw Exception("[System] - Error - Could not register system variable $name. This variable has a duplicate definition within its scope.")
        }
        if (cooldown < MIN_COOLDOWN) {
            throw Exception("[System] - Error - Could not register system variable $name. The cooldown ($cooldown) is smaller than the minimum cooldown ($MIN_COOLDOWN).")
        }
        systemVariables.add(DetailedSystemVariable(name, value, visibility, mutability, cooldown = cooldown, preserveType = preserveType))
    }

    override fun systemByteVar(name: String, value: Byte, visible: Boolean, mutable: Boolean, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun systemByteVar(name: String, value: Byte, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    override fun systemShortVar(name: String, value: Short, visible: Boolean, mutable: Boolean, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun systemShortVar(name: String, value: Short, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    override fun systemIntVar(name: String, value: Int, visible: Boolean, mutable: Boolean, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun systemIntVar(name: String, value: Int, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    override fun systemLongVar(name: String, value: Long, visible: Boolean, mutable: Boolean, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun systemLongVar(name: String, value: Long, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    override fun systemFloatVar(name: String, value: Float, visible: Boolean, mutable: Boolean, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun systemFloatVar(name: String, value: Float, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    override fun systemDoubleVar(name: String, value: Double, visible: Boolean, mutable: Boolean, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun systemDoubleVar(name: String, value: Double, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    override fun systemUByteVar(name: String, value: UByte, visible: Boolean, mutable: Boolean, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun systemUByteVar(name: String, value: UByte, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    override fun systemUShortVar(name: String, value: UShort, visible: Boolean, mutable: Boolean, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun systemUShortVar(name: String, value: UShort, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    override fun systemUIntVar(name: String, value: UInt, visible: Boolean, mutable: Boolean, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun systemUIntVar(name: String, value: UInt, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    override fun systemULongVar(name: String, value: ULong, visible: Boolean, mutable: Boolean, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun systemULongVar(name: String, value: ULong, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    override fun systemStringVar(name: String, value: String, visible: Boolean, mutable: Boolean, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun systemStringVar(name: String, value: String, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    override fun systemCharVar(name: String, value: Char, visible: Boolean, mutable: Boolean, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun systemCharVar(name: String, value: Char, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    override fun systemBoolVar(name: String, value: Boolean, visible: Boolean, mutable: Boolean, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun systemBoolVar(name: String, value: Boolean, visibility: MutableSet<String>, mutability : MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        systemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    // Build and check for duplicate subsystem names
    fun build() : SystemComponent {
        val foundNames = mutableListOf<String>()
        for (subsystem in subsystemBuilders) {
            if (foundNames.contains(subsystem.subSystemName)) {
                throw Exception("[system] - Error - Could not register Subsystem ${subsystem.subSystemName}. A duplicate subsystem name was detected.")
            }
            foundNames.add(subsystem.subSystemName)
        }

        val subSystems : List<SubsystemComponent> = subsystemBuilders.map { it.build() }
        return SystemComponent(systemVariables.toList(), subSystems)
    }
}