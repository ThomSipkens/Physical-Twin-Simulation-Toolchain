package com.github.ThomSipkens

import com.github.ThomSipkens.Update.StashedUpdate
import com.github.ThomSipkens.Update.compute
import com.github.ThomSipkens.Update.select
import com.github.ThomSipkens.util.ENDCOLOR
import com.github.ThomSipkens.util.RED
import com.github.ThomSipkens.emulator.EmulatorComponent
import com.github.ThomSipkens.state.State
import com.github.ThomSipkens.system.rules.actions.ConditionAction
import com.github.ThomSipkens.system.rules.actions.ExpressionAction
import com.github.ThomSipkens.util.ORANGE
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.system.exitProcess
import kotlin.time.Duration.Companion.milliseconds

fun main(args: Array<String>) {
    require(args.isNotEmpty()) {
        throw Exception("$RED[Engine] - Error - Could not start the engine. A file path is required as an argument.")
    }
    val filePath : String = args[0]
    println("Starting to read Emulator file")
    val emulator : EmulatorComponent = readEmulator(args[0])
    println("Finished reading Emulator file")

    println("Starting Emulator")
    startEmulator(emulator)
}

private fun readEmulator(filePath : String) : EmulatorComponent {
    val customJson = Json {
        classDiscriminator = "JsonDiscriminatorType"
        ignoreUnknownKeys = true
    }

    val file : File = File(filePath)

    if (file.exists() && file.canRead()) {
        return customJson.decodeFromString<EmulatorComponent>(file.readText())
    }

    throw Exception("$RED[Deserialization] - Error - Could not load emulator file $filePath. Check if the file exists and that there is permission to access it.$ENDCOLOR")
}

private fun startEmulator(emulator : EmulatorComponent) {
    with(emulator) {
        require(useCases.isNotEmpty()) {
            throw Exception("[Engine] - Error - Could not start the emulator. There is no use-cases defined.")
        }
        with(useCases.first()) {
            // Topic for MQTT (Temporary)
            val TOPIC = "sipkens/dsl/test"
            // List of ObserveProperty
            val observables = properties.observables
            // List of ActuateProperty
            val actuators = properties.actuators
            val state = State(properties, system, settings)
            val mutex = Mutex()

            //TODO: What happens if an update is inbound or outbound. This can destroy the functionality of the system,
            // while at the same time, response time can be vital in DT, so you don't always want to wait for updates.
            // This is fixed with Mutex. Writing tasks share a "key" that they need to update. If the other has it, it has to wait.

            //TODO: What if outbound updates happen at the same time as scheduled updates? They might be sent mid-update.
            // We use the snapshot pattern.
            // Atomic Swap / Immutable State patterns?
            val scheduler = CoroutineScope(Dispatchers.Default).launch {
                // Don't start right away
                delay(system.cooldown.milliseconds)

                while(isActive) {
                    mutex.withLock {
                        try {
                            val updateStash = mutableListOf<StashedUpdate>()
                            for (syst in system.subSystems) {
                                for (rule in syst.rules.rules) {
                                    if (compute(rule.condition.condition, state)) {
                                        for (action in rule.action.actions) {
                                            when (action) {
                                                is ExpressionAction -> {
                                                    val computation = compute(action.update, state)
                                                    updateStash.add(StashedUpdate(action.varName, computation, syst.name, action.preserveType))
                                                }
                                                is ConditionAction -> {
                                                    val computation = compute(action.update, state)
                                                    updateStash.add(StashedUpdate(action.varName, computation, syst.name, action.preserveType))
                                                }
                                            }
                                        }

                                        for (selection in rule.action.selections) {
                                            val updates = select(selection)
                                            for (action in updates) {
                                                when (action) {
                                                    is ExpressionAction -> {
                                                        val computation = compute(action.update, state)
                                                        updateStash.add(StashedUpdate(action.varName, computation, syst.name, action.preserveType))
                                                    }
                                                    is ConditionAction -> {
                                                        val computation = compute(action.update, state)
                                                        updateStash.add(StashedUpdate(action.varName, computation, syst.name, action.preserveType))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Updates are purely based on the previous state. If two actions both update the same value, they will NOT
                            // depend on each other. They may overwrite each other. The last action will then determine the value.
                            // It is up to the user to take this into account, but a warning can be given. Sometimes, such changes are
                            // actually preferred in a if-else setup.
                            // "We do this first as a backup and if this other thing can also be done, we do that after because its preferred."

                            val updatedVariables = mutableListOf<String>()

                            for (update in updateStash) {
                                state.setValue(update.varname, update.computation, update.scope, update.preserveType)

                                if (updatedVariables.contains(update.varname)) {
                                    println("$ORANGE[State] - Warning - Variable ${update.varname} was updated more than once in one step.$ENDCOLOR")
                                } else {
                                    updatedVariables.add(update.varname)
                                }
                            }
                        } catch (e: Exception) {
                            println("$RED[Scheduler] - Error - An error occurred while performing a step update of the variables.")
                            e.printStackTrace()
                            exitProcess(1)
                        }
                    }
                    delay(system.cooldown.milliseconds)
                }
            }
            runBlocking {
                joinAll(scheduler)
            }
        }
    }
}