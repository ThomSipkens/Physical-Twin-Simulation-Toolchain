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
import com.github.ThomSipkens.engine.util.isAcceptableType
import com.github.ThomSipkens.protocols.MQTTComponent
import com.github.ThomSipkens.protocols.OPCUAComponent
import com.github.ThomSipkens.protocols.ProtocolComponent
import com.github.ThomSipkens.protocols.ProtocolType
import com.github.ThomSipkens.protocols.SocketIOComponent
import com.github.ThomSipkens.protocols.WebSocketComponent
import com.github.ThomSipkens.system.variables.DetailedSubsystemVariable
import com.github.ThomSipkens.system.variables.DetailedSystemVariable
import com.github.ThomSipkens.system.variables.SimplifiedSubsystemVariable
import com.github.ThomSipkens.system.variables.SimplifiedSystemVariable
import com.github.ThomSipkens.util.MIN_COOLDOWN
import kotlin.reflect.KClass

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

class State(val protocols : List<ProtocolComponent>, val system : SystemComponent, val settings : SettingsComponent) {
    private val environment = mutableMapOf<String, Variable>()
    private val subsystemNames = mutableListOf<String>()
    private val protocolNames = mutableMapOf<String, ProtocolType>()

    // We first check protocols and variables.
    // Protocol and variable names have to be unique.
    // Variables types must be supported
    // Mutability and visibility maps should contain valid protocols
    // Simplified variables are turned into detailed ones, so that visibility and mutability can be changed later.
    init {
        for (protocol in protocols) {
            if (protocolNames.containsKey(protocol.name)) {
                Log.addToLog("[System] Could not create environment. A duplicate protocol name was detected (${protocol.name}). There are no duplicate names allowed.", LogType.ERROR)
                throw PTException()
            }
            when (protocol) {
                is MQTTComponent -> protocolNames[protocol.name] = ProtocolType.MQTT
                is WebSocketComponent -> protocolNames[protocol.name] = ProtocolType.WEBSOCKET
                is SocketIOComponent -> protocolNames[protocol.name] = ProtocolType.SOCKETIO
                is OPCUAComponent -> protocolNames[protocol.name] = ProtocolType.OPCUA
            }
        }

        for (systemVariable in system.systemVariables) {
            if (!isInEnvironment(systemVariable.name)) {
                if (isAcceptableType(systemVariable.value)) {
                    when (systemVariable) {
                        is SimplifiedSystemVariable -> {
                            environment[systemVariable.name] = DetailedSystemVariable(systemVariable.name, systemVariable.value, if (systemVariable.visible) protocolNames.keys.toMutableSet() else mutableSetOf(), if (systemVariable.mutable) protocolNames.keys.toMutableSet() else mutableSetOf(), systemVariable.cooldown, systemVariable.preserveType)
                        }
                        is DetailedSystemVariable -> {
                            for (name in systemVariable.visibility + systemVariable.mutability) {
                                if (name !in protocolNames.keys) {
                                    Log.addToLog("[System] - Could not add System Variable (${systemVariable.name}) into environment. At least one protocolname listed in the visibility and mutability lists is not known as a protocol ($name). Check if all names were entered correctly.", LogType.ERROR)
                                    throw PTException()
                                }
                            }
                            // We override the Sets to avoid an unwanted reference.
                            environment[systemVariable.name] = systemVariable.copy(visibility = systemVariable.visibility.toMutableSet(), mutability = systemVariable.mutability.toMutableSet())
                        }
                    }
                } else {
                    Log.addToLog("[System] - Could not add System Variable (${systemVariable.name}) into environment. The type is not supported (${systemVariable.value::class.simpleName}).", LogType.ERROR)
                    throw PTException()
                }
            } else {
                Log.addToLog("[System] - Could not add System Variable (${systemVariable.name}) into environment. A duplicate variable name was detected (${systemVariable.name}). There are no duplicate names allowed across any scope.", LogType.ERROR)
                throw PTException()
            }
        }

        for (subsystem in system.subSystems) {
            for (subsystemVariable in subsystem.subsystemVariables) {
                if (!isInEnvironment(subsystemVariable.name)) {
                    if (isAcceptableType(subsystemVariable.value)) {
                        when (subsystemVariable) {
                            is SimplifiedSubsystemVariable -> {
                                environment[subsystemVariable.name] = DetailedSubsystemVariable(subsystemVariable.name, subsystemVariable.value, subsystemVariable.subsystemName, if (subsystemVariable.visible) protocolNames.keys.toMutableSet() else mutableSetOf(), if (subsystemVariable.mutable) protocolNames.keys.toMutableSet() else mutableSetOf(), subsystemVariable.cooldown, subsystemVariable.preserveType)
                            }
                            is DetailedSubsystemVariable -> {
                                for (name in subsystemVariable.visibility + subsystemVariable.mutability) {
                                    if (name !in protocolNames.keys) {
                                        Log.addToLog("[System] - Could not add Subsystem Variable into environment. At least one protocolname listed in the visibility and mutability lists is not known as a protocol ($name). Check if all names were entered correctly.", LogType.ERROR)
                                        throw PTException()
                                    }
                                }
                                // We override the Sets to avoid an unwanted reference.
                                environment[subsystemVariable.name] = subsystemVariable.copy(visibility = subsystemVariable.visibility.toMutableSet(), mutability = subsystemVariable.mutability.toMutableSet())
                            }
                        }
                    } else {
                        Log.addToLog("[System] - Could not add Subsystem Variable (${subsystemVariable.name}) into environment. The type is not supported (${subsystemVariable.value::class.simpleName}).", LogType.ERROR)
                        throw PTException()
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

    // Return a copy of the environment. We make sure that multi-level structures and not returned as a reference.
    // We assume the value types are supported because of encapsulation.
    fun getEnvironment() : Map<String, Variable> {
        val snapshot : MutableMap<String, Variable> = mutableMapOf()

        for (variable in environment) {
            with (variable) {
                when (value) {
                    is DetailedSystemVariable -> snapshot[key] = (value as DetailedSystemVariable).copy(visibility = value.visibility.toMutableSet(), mutability = value.mutability.toMutableSet())
                    is DetailedSubsystemVariable -> snapshot[key] = (value as DetailedSubsystemVariable).copy(visibility = value.visibility.toMutableSet(), mutability = value.mutability.toMutableSet())
                    is SimplifiedSystemVariable -> {
                        snapshot[key] = DetailedSystemVariable(value.name, value.value, if ((value as SimplifiedSystemVariable).visible) protocolNames.keys.toMutableSet() else mutableSetOf(), if ((value as SimplifiedSystemVariable).mutable) protocolNames.keys.toMutableSet() else mutableSetOf(), value.cooldown, value.preserveType)
                    }
                    is SimplifiedSubsystemVariable -> {
                        snapshot[key] = DetailedSubsystemVariable(value.name, value.value, (value as SimplifiedSubsystemVariable).subsystemName, if ((value as SimplifiedSubsystemVariable).visible) protocolNames.keys.toMutableSet() else mutableSetOf(), if ((value as SimplifiedSubsystemVariable).mutable) protocolNames.keys.toMutableSet() else mutableSetOf(), value.cooldown, value.preserveType)
                    }
                }
            }
        }

        return snapshot
    }

    // Get all protocol names
    fun getProtocolNames() : Set<String> {
        return protocolNames.keys.toSet()
    }

    // Check if a variable is in the environment
    fun isInEnvironment(name : String) : Boolean {
        return environment.containsKey(name)
    }

    // Check if a variable is known in the environment in a scope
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

    // Check if a name is a valid protocol
    fun isAProtocol(name : String) : Boolean {
        return protocolNames.containsKey(name)
    }

    // Make a variable visible to a protocol
    fun makeVisible(varName : String, protocolName : String) : Boolean? {
        if (isInEnvironment(varName) && isAProtocol(protocolName)) {
            return environment.getValue(varName).visibility.add(protocolName)
        } else {
            Log.addToLog("[State-Edit] - Could not make variable $varName visible to protocol $protocolName. Either the variablename or protocolname is unknown.", LogType.ERROR)
            return null
        }
    }

    // Make a variable invisible to a protocol
    fun makeInvisible(varName : String, protocolName : String) : Boolean? {
        if (isInEnvironment(varName) && isAProtocol(protocolName)) {
            return environment.getValue(varName).visibility.remove(protocolName)
        } else {
            Log.addToLog("[State-Edit] - Could not make variable $varName invisible to protocol $protocolName. Either the variablename or protocolname is unknown.", LogType.ERROR)
            return null
        }
    }

    // Make a variable mutable to a protocol
    fun makeMutable(varName : String, protocolName : String) : Boolean?{
        if (isInEnvironment(varName) && isAProtocol(protocolName)) {
            return environment.getValue(varName).mutability.add(protocolName)
        } else {
            Log.addToLog("[State-Edit] - Could not make variable $varName mutable to protocol $protocolName. Either the variablename or protocolname is unknown.", LogType.ERROR)
            return null
        }
    }

    // Make a variable immutable to a protocol
    fun makeImmutable(varName : String, protocolName : String) : Boolean? {
        if (isInEnvironment(varName) && isAProtocol(protocolName)) {
            return environment.getValue(varName).mutability.remove(protocolName)
        } else {
            Log.addToLog("[State-Edit] - Could not make variable $varName immutable to protocol $protocolName. Either the variablename or protocolname is unknown.", LogType.ERROR)
            return null
        }
    }

    // Check visibility of a variable to a protocol
    fun isVisible(varName : String, protocolName : String) : Boolean? {
        if (isInEnvironment(varName) && isAProtocol(protocolName)) {
            return environment.getValue(varName).visibility.contains(protocolName)
        } else {
            Log.addToLog("[State-visibility] - Could not check visibility of $varName to protocol $protocolName. Either the variablename or protocolname is unknown.", LogType.ERROR)
            return null
        }
    }

    // Check mutability of a variable to a protocol
    fun isMutable(varName : String, protocolName : String) : Boolean? {
        if (isInEnvironment(varName) && isAProtocol(protocolName)) {
            return environment.getValue(varName).mutability.contains(protocolName)
        } else {
            Log.addToLog("[State-mutability] - Could not check mutability of $varName to protocol $protocolName. Either the variablename or protocolname is unknown.", LogType.ERROR)
            return null
        }
    }

    // Set cooldown of a variable
    fun setCooldown(varName : String, cooldown : Long) : Int {
        if (isInEnvironment(varName) && cooldown >= MIN_COOLDOWN) {
            environment.getValue(varName).cooldown = cooldown
            Log.addToLog("[State-cooldown] - Cooldown of $varName was set to $cooldown.", LogType.INFO)
            return 0
        } else {
            Log.addToLog("[State-cooldown] - Could not change cooldown of $varName to $cooldown. Either the variable does not exist or the cooldown is less than the minimum cooldown of $MIN_COOLDOWN.", LogType.ERROR)
            return -1
        }
    }

    // Get type of a variable
    fun getType(varName : String) : KClass<*>? {
        if (isInEnvironment(varName)) {
            return environment[varName]!!.value::class
        } else {
            Log.addToLog("[State-Type] - Could not check type of variable $varName. The variable name is unknown.", LogType.ERROR)
            return null
        }
    }

    // Get the overflow settings
    fun getOverflowSetting() : Feedback {
        return settings.overflowSettings
    }

    // Obtain a variables value from a scope. The scope can be ignored.
    // This function also checks if there should be access to the property, if not, it returns null.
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

    // Set a variable value from a scope. The scope can be ignored.
    // This function also checks if the types match and should be maintained.
    fun setValue(varName : String, value : Any, scope : String, ignoreScope : Boolean = false) : Int {
        // This will take care of checking if we can access it in our scope. You cannot access internal variables from
        // other subsystems.
        val currentValue = getValue(varName, scope, ignoreScope)

        if (currentValue == null) {
            Log.addToLog("[State] - Could not set the value.", LogType.WARNING)
            return -1
        }

        // The value exists in the environment. It is checked while getting the currentValue.
        val preserveType = environment[varName]!!.preserveType

        if (!isAcceptableType(value)) {
            Log.addToLog("[State] - Could not set the value of $varName. The value was an unsupported type (${value::class.simpleName}).", LogType.ERROR)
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