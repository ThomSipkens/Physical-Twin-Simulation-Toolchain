package com.github.ThomSipkens.system

import com.github.ThomSipkens.system.variables.SubsystemVariable
import com.github.ThomSipkens.system.rules.Rules
import com.github.ThomSipkens.system.rules.RulesBuilder
import com.github.ThomSipkens.system.variables.DetailedSubsystemVariable
import com.github.ThomSipkens.system.variables.SimplifiedSubsystemVariable
import com.github.ThomSipkens.util.MIN_COOLDOWN
import java.lang.Exception

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

sealed interface Subsystem {
    fun rules(init : Rules.() -> Unit)
    fun s(vararg elements: String): MutableSet<String>
    fun subsystemVar(name : String, value : Any, visible : Boolean = false, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemVar(name : String, value : Any, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemByteVar(name : String, value : Byte, visible : Boolean = false, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemByteVar(name : String, value : Byte, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemShortVar(name : String, value : Short, visible : Boolean = false, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemShortVar(name : String, value : Short, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemIntVar(name : String, value : Int, visible : Boolean = false, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemIntVar(name : String, value : Int, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemLongVar(name : String, value : Long, visible : Boolean = false, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemLongVar(name : String, value : Long, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemFloatVar(name : String, value : Float, visible : Boolean = false, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemFloatVar(name : String, value : Float, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemDoubleVar(name : String, value : Double, visible : Boolean = false, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemDoubleVar(name : String, value : Double, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemUByteVar(name : String, value : UByte, visible : Boolean = false, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemUByteVar(name : String, value : UByte, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemUShortVar(name : String, value : UShort, visible : Boolean = false, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemUShortVar(name : String, value : UShort, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemUIntVar(name : String, value : UInt, visible : Boolean = false, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemUIntVar(name : String, value : UInt, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemULongVar(name : String, value : ULong, visible : Boolean = false, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemULongVar(name : String, value : ULong, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemStringVar(name : String, value : String, visible : Boolean = false, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemStringVar(name : String, value : String, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemCharVar(name : String, value : Char, visible : Boolean = false, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemCharVar(name : String, value : Char, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemBoolVar(name : String, value : Boolean, visible : Boolean = false, mutable : Boolean = false, cooldown : Long = 5000L, preserveType: Boolean = true)
    fun subsystemBoolVar(name : String, value : Boolean, visibility : MutableSet<String>, mutability : MutableSet<String>, cooldown : Long = 5000L, preserveType: Boolean = true)
}

// Build a Subsystem component
internal class SubsystemBuilder(val subSystemName : String) : Subsystem {
    private val rulesBuilder = RulesBuilder(subSystemName)
    private val subsystemVariables = mutableListOf<SubsystemVariable>()

    // Check if a subsystem name already exists
    private fun isDefined(varName : String) : Boolean {
        for (variable in subsystemVariables) {
            if (variable.name == varName) {
                return true
            }
        }
        return false
    }

    // Create a Rules component
    override fun rules(init: Rules.() -> Unit) {
        rulesBuilder.init()
    }

    // Function to create a mutable set to user-friendly definitions of visibility and mutability sets
    override fun s(vararg elements: String): MutableSet<String> = mutableSetOf(*elements)

    // Create subsystem variables, simplified or detailed. You can use type names in the functions for clarity.

    override fun subsystemVar(name: String, value: Any, visible : Boolean, mutable : Boolean, cooldown : Long, preserveType: Boolean) {
        if (isDefined(name)) {
            throw Exception("[System] - Error - Could not register subsystem variable $name. This variable has a duplicate definition within its scope.")
        }
        if (cooldown < MIN_COOLDOWN) {
            throw Exception("[System] - Error - Could not register subsystem variable $name. The cooldown ($cooldown) is smaller than the minimum cooldown ($MIN_COOLDOWN).")
        }
        subsystemVariables.add(SimplifiedSubsystemVariable(name, value, subSystemName, visible, mutable, cooldown = cooldown, preserveType = preserveType))
    }

    override fun subsystemVar(name: String, value: Any, visibility: MutableSet<String>, mutability: MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        if (isDefined(name)) {
            throw Exception("[System] - Error - Could not register subsystem variable $name. This variable has a duplicate definition within its scope.")
        }
        if (cooldown < MIN_COOLDOWN) {
            throw Exception("[System] - Error - Could not register subsystem variable $name. The cooldown ($cooldown) is smaller than the minimum cooldown ($MIN_COOLDOWN).")
        }
        subsystemVariables.add(DetailedSubsystemVariable(name, value, subSystemName, visibility, mutability, cooldown = cooldown, preserveType = preserveType))
    }

    override fun subsystemByteVar(name: String, value: Byte, visible : Boolean, mutable : Boolean, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun subsystemByteVar(name: String, value: Byte, visibility: MutableSet<String>, mutability: MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    override fun subsystemShortVar(name: String, value: Short, visible : Boolean, mutable : Boolean, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun subsystemShortVar(name: String, value: Short, visibility: MutableSet<String>, mutability: MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    override fun subsystemIntVar(name: String, value: Int, visible : Boolean, mutable : Boolean, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun subsystemIntVar(name: String, value: Int, visibility: MutableSet<String>, mutability: MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    override fun subsystemLongVar(name: String, value: Long, visible : Boolean, mutable : Boolean, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun subsystemLongVar(name: String, value: Long, visibility: MutableSet<String>, mutability: MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    override fun subsystemFloatVar(name: String, value: Float, visible : Boolean, mutable : Boolean, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun subsystemFloatVar(name: String, value: Float, visibility: MutableSet<String>, mutability: MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    override fun subsystemDoubleVar(name: String, value: Double, visible : Boolean, mutable : Boolean, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun subsystemDoubleVar(name: String, value: Double, visibility: MutableSet<String>, mutability: MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    override fun subsystemUByteVar(name: String, value: UByte, visible : Boolean, mutable : Boolean, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun subsystemUByteVar(name: String, value: UByte, visibility: MutableSet<String>, mutability: MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    override fun subsystemUShortVar(name: String, value: UShort, visible : Boolean, mutable : Boolean, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun subsystemUShortVar(name: String, value: UShort, visibility: MutableSet<String>, mutability: MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    override fun subsystemUIntVar(name: String, value: UInt, visible : Boolean, mutable : Boolean, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun subsystemUIntVar(name: String, value: UInt, visibility: MutableSet<String>, mutability: MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    override fun subsystemULongVar(name: String, value: ULong, visible : Boolean, mutable : Boolean, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun subsystemULongVar(name: String, value: ULong, visibility: MutableSet<String>, mutability: MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    override fun subsystemStringVar(name: String, value: String, visible : Boolean, mutable : Boolean, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun subsystemStringVar(name: String, value: String, visibility: MutableSet<String>, mutability: MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    override fun subsystemCharVar(name: String, value: Char, visible : Boolean, mutable : Boolean, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun subsystemCharVar(name: String, value: Char, visibility: MutableSet<String>, mutability: MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    override fun subsystemBoolVar(name: String, value: Boolean, visible : Boolean, mutable : Boolean, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visible, mutable, cooldown, preserveType)
    }

    override fun subsystemBoolVar(name: String, value: Boolean, visibility: MutableSet<String>, mutability: MutableSet<String>, cooldown : Long, preserveType: Boolean) {
        subsystemVar(name, value, visibility, mutability, cooldown, preserveType)
    }

    fun build() : SubsystemComponent = SubsystemComponent(subSystemName, subsystemVariables.toList(), rulesBuilder.build())
}