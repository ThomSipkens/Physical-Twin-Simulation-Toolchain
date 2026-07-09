package com.github.thomSipkens.emulator.state

import com.github.thomSipkens.properties.DTProperty
import com.github.thomSipkens.properties.EmulatorProperties
import com.github.thomSipkens.properties.GeneralProperty
import com.github.thomSipkens.properties.SubsystemProperty
import com.github.thomSipkens.properties.SystemProperty
import com.github.thomSipkens.settings.Feedback
import com.github.thomSipkens.settings.Settings
import com.github.thomSipkens.system.EmulatorSystem
import com.github.thomSipkens.util.ENDCOLOR
import com.github.thomSipkens.util.ORANGE

class State(val properties : EmulatorProperties, val system : EmulatorSystem, val settings : Settings) {
    private val environment = mutableMapOf<String, DTProperty>()
    private val subsystemNames = mutableListOf<String>()

    init {
        for (property in properties.observables.observablesList) {
            if (!isInEnvironment(property.getName())) {
                environment[property.getName()] = property
            } else {
                throw Exception("[Properties] - Error - Could not add Observable Property into environment. A duplicate property name was detected (${property.getName()}). " +
                        "There are no duplicate names allowed across any scope.")
            }
        }

        for (property in properties.actuators.actuatorList) {
            if (!isInEnvironment(property.getName())) {
                environment[property.getName()] = property
            } else {
                throw Exception("[Properties] - Error - Could not add Actuator Property into environment. A duplicate property name was detected (${property.getName()}). " +
                        "There are no duplicate names allowed across any scope.")
            }
        }

        for (property in system.sharedInternalVars) {
            if (!isInEnvironment(property.getName())) {
                environment[property.getName()] = property
            } else {
                throw Exception("[System] - Error - Could not add Shared System Variable into environment. A duplicate variable name was detected (${property.getName()}). " +
                        "There are no duplicate names allowed across any scope.")
            }
        }

        for (subsystem in system.subSystems) {
            for (property in subsystem.internalVars) {
                if (!isInEnvironment(property.getName())) {
                    environment[property.getName()] = property
                } else {
                    throw Exception("[System] - Error - Could not add Internal Subsystem Variable into environment. A duplicate variable name was detected (${property.getName()}). " +
                            "There are no duplicate names allowed across any scope.")
                }
            }

            // We may assume there are no duplicate names. A check is performed during the creation of the EmulatorSystem.
            subsystemNames.add(subsystem.name)

        }
    }

    fun isInEnvironment(name : String) : Boolean {
        return environment.containsKey(name)
    }

    fun isInScopedEnvironment(name : String, scope : String) : Boolean {
        if (isInEnvironment(name)) {
            return when (val property = environment[name]!!) {
                is GeneralProperty -> true
                is SystemProperty -> true
                is SubsystemProperty -> {
                    scope == property.getSystemName()
                }
                else -> throw Exception("[State] - Error - Could not verify the scope of variable $name. An incorrect PropertyType was stored in the environment. " +
                        "This is a backend issue.")
            }
        } else {
            throw Exception("[State] - Error - Could not retrieve value of variable $name. There was no definition for this variable.")
        }
    }

    fun getOverflowSetting() : Feedback {
        return settings.overflowSettings
    }

    // This function also checks if there should be access to the property, if not, it should return an error.
    fun getValue(varName : String, scope : String) : Any {
        if (scope in subsystemNames) {
            if (isInScopedEnvironment(varName, scope)) {
                return environment.getValue(varName).getValue()
            } else {
                throw Exception("[State] - Error - Could not retrieve value of variable $varName. This value is unknown in its scope. " +
                        "The referenced variables is likely in another subsystem.")
            }
        } else {
            throw Exception("[State] - Error - Could not retrieve value of variable $varName. An invalid scope was passed on. This is likely a backend issue.")
        }
    }

    // This function also checks if the types match and should be maintained.
    fun setValue(varName : String, value : Any, scope : String, preserveType: Boolean) {
        // This will take care of checking if we can access it in our scope. You cannot access internal variables from
        // other subsystems.
        val currentValue = getValue(varName, scope)

        // We know this exist due to the request above, so we assume not null.
        val property = environment[varName]!!

        if (currentValue::class == value::class) {
            // This uses a reference and changes the original property.
            property.setValue(value)
            println("[State] - Info - Variable $varName was set to value $value.")
        } else {
            // The type of the variable you want to set is different from the type of value you have.
            // We still wish to preserve the type here, so we must adjust it.
            if (preserveType) {
                val adjustedValue = getTypeCompatibleValue(currentValue, value, getOverflowSetting())
                property.setValue(adjustedValue)
                println("[State] - Info - Variable $varName was set to value $adjustedValue.")
            } else {
                // We do not mind it if the type gets overwritten
                property.setValue(value)
                println("[State] - Info - Variable $varName was set to value $value.")
                println("$ORANGE[State] - Warning - The type of variable $varName has changed from '${currentValue::class}' to '${value::class}'.$ENDCOLOR")
            }
        }
    }
}

