package com.github.ThomSipkens.engine.state

import com.github.ThomSipkens.engine.log.Log
import com.github.ThomSipkens.engine.log.LogType
import com.github.ThomSipkens.engine.util.ErrorObject
import com.github.ThomSipkens.system.variables.Variable
import com.github.ThomSipkens.system.variables.SubsystemVariable
import com.github.ThomSipkens.system.variables.SystemVariable
import com.github.ThomSipkens.settings.Feedback
import com.github.ThomSipkens.settings.SettingsComponent
import com.github.ThomSipkens.system.SystemComponent
import com.github.ThomSipkens.engine.util.PTException
import com.github.ThomSipkens.system.variables.DetailedSubsystemVariable
import com.github.ThomSipkens.system.variables.DetailedSystemVariable
import com.github.ThomSipkens.system.variables.SimplifiedSubsystemVariable
import com.github.ThomSipkens.system.variables.SimplifiedSystemVariable

class State(val system : SystemComponent, val settings : SettingsComponent) {
    private val environment = mutableMapOf<String, Variable>()
    private val subsystemNames = mutableListOf<String>()

    init {
        for (systemVariable in system.systemVariables) {
            if (!isInEnvironment(systemVariable.name)) {
                when (systemVariable) {
                    is SimplifiedSystemVariable -> {
                        environment[systemVariable.name] = systemVariable.copy()
                    }
                    is DetailedSystemVariable -> {
                        environment[systemVariable.name] = systemVariable.copy()
                    }
                }

            } else {
                Log.addToLog("[System] - Could not add System Variable into environment. A duplicate variable name was detected (${systemVariable.name}). There are no duplicate names allowed across any scope.", LogType.ERROR)
                throw PTException()
            }
        }

        for (subsystem in system.subSystems) {
            for (subsystemVariable in subsystem.subsystemVariables) {
                if (!isInEnvironment(subsystemVariable.name)) {
                    when (subsystemVariable) {
                        is SimplifiedSubsystemVariable -> {
                            environment[subsystemVariable.name] = subsystemVariable.copy()
                        }
                        is DetailedSubsystemVariable -> {
                            environment[subsystemVariable.name] = subsystemVariable.copy()
                        }
                    }

                } else {
                    Log.addToLog("[System] - Could not add Subsystem Variable into environment. A duplicate variable name was detected. There are no duplicate names allowed across any scope.", LogType.ERROR)
                    throw PTException()
                }
            }

            // We may assume there are no duplicate names. A check is performed during the creation of the EmulatorSystem.
            subsystemNames.add(subsystem.name)
        }
    }

    fun getEnvironment() : Map<String, Variable> {
        return environment.toMap()
    }

    fun isInEnvironment(name : String) : Boolean {
        return environment.containsKey(name)
    }

    fun isInScopedEnvironment(name : String, scope : String) : Boolean? {
        if (isInEnvironment(name)) {
            return when (val property = environment[name]!!) {
                is SystemVariable -> true
                is SubsystemVariable -> {
                    scope == property.subsystemName
                }
            }
        } else {
            Log.addToLog("[State] - Could not retrieve value of variable $name. There was no definition for this variable.", LogType.ERROR)
            return null
        }
    }

    fun getOverflowSetting() : Feedback {
        return settings.overflowSettings
    }

    // This function also checks if there should be access to the property, if not, it should return an error.
    fun getValue(varName : String, scope : String, ignoreScope: Boolean = false) : Any? {
        if (ignoreScope) {
            if (isInEnvironment(varName)) {
                return environment.getValue(varName).value
            } else {
                Log.addToLog("[State-Edit] - Could not retrieve value of variable $varName. It is unknown in the environment.", LogType.ERROR)
                return null
            }
        }
        if (scope in subsystemNames) {
            val isReadable = isInScopedEnvironment(varName, scope) ?: return null
            if (isReadable) {
                return environment.getValue(varName).value
            } else {
                Log.addToLog("[State] - Could not retrieve value of variable $varName. This value is unknown in its scope. The referenced variables is likely in another subsystem.", LogType.ERROR)
                return null
            }
        } else {
            Log.addToLog("[State] - Could not retrieve value of variable $varName. An invalid scope was passed on. This is likely a backend issue.", LogType.ERROR)
            return null
        }
    }

    // This function also checks if the types match and should be maintained.
    fun setValue(varName : String, value : Any, scope : String, preserveType: Boolean, ignoreScope : Boolean = false) : Int {
        // This will take care of checking if we can access it in our scope. You cannot access internal variables from
        // other subsystems.
        val currentValue = getValue(varName, scope, ignoreScope)

        if (currentValue == null) {
            Log.addToLog("[State] - Could not set the value.", LogType.WARNING)
            return -1
        }

        // We know this exist due to the request above, so we assume not null.
        val property = environment[varName]!!

        if (currentValue::class == value::class) {
            // This uses a reference and changes the original property.
            property.value = value
            Log.addToLog("[State] - Variable $varName was set to value $value.", LogType.INFO)
        } else {
            // The type of the variable you want to set is different from the type of value you have.
            // We still wish to preserve the type here, so we must adjust it.
            if (preserveType) {
                val adjustedValue = getTypeCompatibleValue(currentValue, value, getOverflowSetting())

                if (adjustedValue is ErrorObject) {
                    return -1
                }
                
                property.value = adjustedValue
                Log.addToLog("[State] - Variable $varName was set to value $adjustedValue.", LogType.INFO)
            } else {
                // We do not mind it if the type gets overwritten
                property.value = value
                Log.addToLog("[State] - Variable $varName was set to value $value.", LogType.INFO)
                Log.addToLog("[State] - The type of variable $varName has changed from '${currentValue::class.simpleName}' to '${value::class.simpleName}'.", LogType.WARNING)
            }
        }
        return 0
    }
}