package com.github.ThomSipkens.engine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import com.github.ThomSipkens.simulator.SimulatorComponent
import com.github.ThomSipkens.simulator.usecase.UseCaseComponent
import com.github.ThomSipkens.engine.Update.StashedUpdate
import com.github.ThomSipkens.engine.Update.compute
import com.github.ThomSipkens.engine.Update.select
import com.github.ThomSipkens.engine.log.Log
import com.github.ThomSipkens.engine.log.LogType
import com.github.ThomSipkens.engine.protocols.startMQTTClient
import com.github.ThomSipkens.engine.protocols.startOPCUAClient
import com.github.ThomSipkens.engine.protocols.startSocketIOClient
import com.github.ThomSipkens.engine.protocols.startWebsocket
import com.github.ThomSipkens.engine.session.Session
import com.github.ThomSipkens.engine.state.State
import com.github.ThomSipkens.engine.util.PTException
import com.github.ThomSipkens.engine.util.stringToAcceptableType
import com.github.ThomSipkens.system.variables.Variable
import com.github.ThomSipkens.system.variables.SubsystemVariable
import com.github.ThomSipkens.protocols.MQTTComponent
import com.github.ThomSipkens.protocols.OPCUAComponent
import com.github.ThomSipkens.protocols.ProtocolComponent
import com.github.ThomSipkens.protocols.SocketIOComponent
import com.github.ThomSipkens.protocols.WebSocketComponent
import com.github.ThomSipkens.system.rules.actions.ConditionAction
import com.github.ThomSipkens.system.rules.actions.ExpressionAction
import kotlinx.coroutines.CancellationException

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.collections.forEach
import kotlin.time.Duration.Companion.milliseconds

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

// Functions create local variables for session so that jobs can finish if the main job is cancelled.

class Engine() {

    // Variables that can be shared with the controller
    private var currentSession by mutableStateOf<Session?>(null)
    val read get() = currentSession != null
    val currentUsecase get() = currentSession?.usecase?.name
    val useCases get() = currentSession?.simulator?.useCases
    val currentState get() = currentSession?.currentState
    val currentFileName get() = currentSession?.fileName
    val currentSimulator get() = currentSession?.simulator

    // Mutex to share the environment
    val mutex = Mutex()

    // Read a simulator file
    fun readSimulator(filePath : String) {
        val session = currentSession

        // Stop a current session
        if (session != null) {
            stopSimulator()
        }

        val customJson = Json {
            classDiscriminator = "JsonDiscriminatorType"
            ignoreUnknownKeys = true
        }

        val file : File = File(filePath)

        if (file.exists() && file.canRead()) {
            var readEmulator : SimulatorComponent? = null
            try {
                readEmulator = customJson.decodeFromString<SimulatorComponent>(file.readText())
            } catch (e : Exception) {
                Log.addToLog("[Loading] - Could not load emulator file at $filePath. The structure could not be read correctly. Verify that it is an emulator file and that the syntax is correct. You can utilize the DSL to verify this. Error: ${e.message}", LogType.ERROR)
                return
            }

            clearCurrentLoad()

            // We were able to read it, we initialise a session
            initialiseSimulator(file.nameWithoutExtension, readEmulator)
            return
        }

        Log.addToLog("[Loading] - Could not load emulator file at $filePath. Check if the file exists and that there is permission to access it.",
            LogType.ERROR)
    }

    fun stopSimulator() {
        pauseSimulator(stopping = true)
        clearCurrentLoad()
    }

    // Pausing cancels the main job
    fun pauseSimulator(stopping : Boolean = false) {
        val session = currentSession

        // If it is null, you don't have to stop anything
        if (session != null) {
            val job = session.job
            if (job.isActive) {
                job.cancel()
            } else {
                if (!stopping) {
                    Log.addToLog("[Play] - Could not pause the emulator. Emulator is not running.", LogType.WARNING)
                }
            }
        } else {
            if (stopping) {
                Log.addToLog("[Play] - Could not stop the emulator. No emulator has been loaded.", LogType.WARNING)
            } else {
                Log.addToLog("[Play] - Could not pause the emulator. No emulator has been loaded.", LogType.WARNING)
            }
        }
    }

    // The only place that makes currentSession null
    private fun clearCurrentLoad() {
        currentSession = null
    }

    // req: readEmulator != Null
    private fun initialiseSimulator(fileName : String, readEmulator: SimulatorComponent) {

        with(readEmulator) {
            // No use-cases
            if (useCases.isEmpty()) {
                Log.addToLog("[Initialize] - Could not initialize emulator. There are no use-cases defined. Define at least one.",
                    LogType.ERROR)
                return
            }

            // Duplicate use-case names
            val names = mutableSetOf<String>()
            useCases.forEach { names.add(it.name)}
            if (names.size != useCases.size) {
                Log.addToLog("[Initialize] - Could not initialize emulator. There are use-cases with duplicate names. Change them to be unique and non-empty.",
                    LogType.ERROR)
                return
            }
            // Empty use-case name
            (names.forEach { if (it.isEmpty()) {
                Log.addToLog("[Initialize] - Could not initialize emulator. There is a use-case with an empty name. Ensure every use-case is non-empty.",
                    LogType.ERROR)
                return
            } })

            // Figure out all information of the Emulator
            val readUsecase = useCases.first()
            try {
                val readState = State(readUsecase.protocols, readUsecase.system, readUsecase.settings)
                val readCurrentState = mutableStateMapOf<String, Variable>()
                CoroutineScope(Dispatchers.Default).launch {
                    mutex.withLock {
                        updateCurrentState(readState, readCurrentState)
                    }
                }
                val readJob = generateJob(readUsecase, readState, readCurrentState)

                // Storing the information of the Emulator
                currentSession = Session(fileName, readEmulator, readUsecase, readState, readJob, readCurrentState)
            } catch (e : PTException) {
                clearCurrentLoad()
                Log.addToLog("[Initialize] - Could not initialize emulator.", LogType.WARNING)
                return
            }

        }
    }

    // Swap to a new use case
    fun swapUsecase(name : String) {

        val session = currentSession

        if (session == null) {
            Log.addToLog("[Use-case] - Could not swap use-case. No emulator has been loaded.", LogType.ERROR)
            return
        }

        // The simulator is stopped
        stopSimulator()

        val readUsecase = getUsecase(name, session)

        if (readUsecase == null) {
            Log.addToLog("[Use-case] - Could not swap use-case. Could not obtain the use-case.", LogType.ERROR)
            return
        }

        try {
            // Generate a new session with a new use case
            val readState = State(readUsecase.protocols, readUsecase.system, readUsecase.settings)
            val readCurrentState = mutableStateMapOf<String, Variable>()
            CoroutineScope(Dispatchers.Default).launch {
                mutex.withLock {
                    updateCurrentState(readState, readCurrentState)
                }
            }
            val readJob = generateJob(readUsecase, readState, readCurrentState)

            currentSession = Session(session.fileName, session.simulator, readUsecase, readState, readJob, readCurrentState)
        } catch (e : PTException) {
            clearCurrentLoad()
            Log.addToLog("[Use-Case] - Could not swap use-case. Closed the current emulator.", LogType.WARNING)
        }


        Log.addToLog("[Use-case] - Swapped to use-case to $name.", LogType.INFO)
    }

    // Obtain the current use case
    fun getUsecase(name : String, runningSession : Session? = currentSession) : UseCaseComponent? {
        val session = runningSession
        if (session == null) {
            Log.addToLog("[Use-case] - Could not obtain the use-case. No emulator has been loaded.", LogType.ERROR)
            return null
        }

        for (case in session.simulator.useCases) {
            if (case.name == name) {
                return case
            }
        }
        Log.addToLog("[Use-case] - Could not obtain the use-case. A request was made for a use-case that does not exist.", LogType.ERROR)
        return null
    }

    // Update the state for the view
    fun updateCurrentState(state : State, currentState: SnapshotStateMap<String, Variable>) {
        val snapshot : Map<String, Variable> = state.getEnvironment()

        snapshot.forEach { (key, value) ->
            if (value is SubsystemVariable) {
                currentState[key] = value
            } else {
                currentState[key] = value
            }
        }
    }

    // Make a variable visible to a protocol
    fun makeVisible(varName : String, protocolName : String) {
        val session = currentSession

        if (session == null) {
            Log.addToLog("[State-Edit] - Could not update visibility. No emulator has been loaded.", LogType.ERROR)
            return
        }

        if (session.job.isActive) {
            Log.addToLog("[State-Edit] - Could not update visibility. The emulator cannot be running during visibility updates.", LogType.WARNING)
            return
        }

        CoroutineScope(Dispatchers.Default).launch {
            mutex.withLock {
                val result = session.state.makeVisible(varName, protocolName)

                if (result == null) {
                    Log.addToLog("[State-Edit] - Could not update visibility.", LogType.WARNING)
                    return@launch
                }

                if (result) {
                    Log.addToLog("[State-Edit] - Variable $varName was made visible to Protocol $protocolName.", LogType.INFO)
                    updateCurrentState(session.state, session.currentState)
                } else {
                    Log.addToLog("[State-Edit] - Variable $varName was already visible to Protocol $protocolName", LogType.WARNING)
                }
            }
        }

    }

    // Make a variable invisible to a protocol
    fun makeInvisible(varName : String, protocolName : String) {
        val session = currentSession

        if (session == null) {
            Log.addToLog("[State-Edit] - Could not update visibility. No emulator has been loaded.", LogType.ERROR)
            return
        }

        if (session.job.isActive) {
            Log.addToLog("[State-Edit] - Could not update visibility. The emulator cannot be running during visibility updates.", LogType.WARNING)
            return
        }

        CoroutineScope(Dispatchers.Default).launch {
            mutex.withLock {
                val result = session.state.makeInvisible(varName, protocolName)

                if (result == null) {
                    Log.addToLog("[State-Edit] - Could not update visibility.", LogType.WARNING)
                    return@launch
                }

                if (result) {
                    Log.addToLog("[State-Edit] - Variable $varName was made invisible to Protocol $protocolName.", LogType.INFO)
                    updateCurrentState(session.state, session.currentState)

                } else {
                    Log.addToLog("[State-Edit] - Variable $varName was already invisible to Protocol $protocolName", LogType.WARNING)
                }
            }
        }

    }

    // Make a variable mutable to a protocol
    fun makeMutable(varName : String, protocolName : String) {
        val session = currentSession

        if (session == null) {
            Log.addToLog("[State-Edit] - Could not update mutability. No emulator has been loaded.", LogType.ERROR)
            return
        }

        if (session.job.isActive) {
            Log.addToLog("[State-Edit] - Could not update mutability. The emulator cannot be running during mutability updates.", LogType.WARNING)
            return
        }

        CoroutineScope(Dispatchers.Default).launch {
            mutex.withLock {
                val result = session.state.makeMutable(varName, protocolName)

                if (result == null) {
                    Log.addToLog("[State-Edit] - Could not update mutability.", LogType.WARNING)
                    return@launch
                }

                if (result) {
                    Log.addToLog("[State-Edit] - Variable $varName was made mutable to Protocol $protocolName.", LogType.INFO)
                    updateCurrentState(session.state, session.currentState)
                } else {
                    Log.addToLog("[State-Edit] - Variable $varName was already mutable to Protocol $protocolName", LogType.WARNING)
                }
            }
        }



    }

    // Make a variable immutable to a protocol
    fun makeImmutable(varName : String, protocolName : String) {
        val session = currentSession

        if (session == null) {
            Log.addToLog("[State-Edit] - Could not update mutability. No emulator has been loaded.", LogType.ERROR)
            return
        }

        if (session.job.isActive) {
            Log.addToLog("[State-Edit] - Could not update mutability. The emulator cannot be running during mutability updates.", LogType.WARNING)
            return
        }

        CoroutineScope(Dispatchers.Default).launch {
            mutex.withLock {
                val result = session.state.makeImmutable(varName, protocolName)

                if (result == null) {
                    Log.addToLog("[State-Edit] - Could not update mutability.", LogType.WARNING)
                    return@launch
                }

                if (result) {
                    Log.addToLog("[State-Edit] - Variable $varName was made immutable to Protocol $protocolName.", LogType.INFO)
                    updateCurrentState(session.state, session.currentState)
                } else {
                    Log.addToLog("[State-Edit] - Variable $varName was already immutable to Protocol $protocolName", LogType.WARNING)
                }
            }
        }
    }

    // get all protocols in the simulator. Does not mean they are active.
    fun getProtocolNames() : Set<String> {
        val session = currentSession

        if (session == null) {
            Log.addToLog("[State-Edit] - Could not get protocol names. No emulator has been loaded.", LogType.ERROR)
            return setOf()
        }

        return session.state.getProtocolNames()
    }

    // Generate a job for the main execution cycle.
    // All rules execute every own cooldown.
    // If a condition is true, all actions and selections are executed.
    private fun generateJob(readUseCase : UseCaseComponent, readState : State, readCurrentState: SnapshotStateMap<String, Variable>) : Job {
        with(readUseCase) {
            val scope = CoroutineScope(Dispatchers.Default)
            return scope.launch(start = CoroutineStart.LAZY) {

                // We give its own reference so that when we update the global state, this job can still finish
                val localState = readState
                val localCurrentState = readCurrentState

                for (syst in system.subSystems) {
                    for (rule in syst.rules.rules) {
                        launch {
                            while (isActive) {
                                mutex.withLock {
                                    try {
                                        updateCurrentState(localState, localCurrentState)
                                        val updateStash = mutableListOf<StashedUpdate>()
                                        // Compute condition
                                        val ruleCond = compute(rule.condition.condition, localState, rule.condition.typeSensitive)

                                        if (ruleCond == null) {
                                            Log.addToLog("[Update Rule] - Skipped a Rule because of an error.", LogType.WARNING)
                                            return@withLock
                                        }

                                        // Compute actions if the condition is true. Stash them in a list.
                                        if (ruleCond) {
                                            // Compute actions
                                            for (action in rule.action.actions) {
                                                when (action) {
                                                    is ExpressionAction -> {
                                                        val computation = compute(action.update, localState)
                                                        if (computation != null) {
                                                            updateStash.add(StashedUpdate(action.varName, computation, syst.name))
                                                        } else {
                                                            Log.addToLog("[Update Action] - Skipped an Action because of an error.", LogType.WARNING)
                                                        }
                                                    }
                                                    is ConditionAction -> {
                                                        val computation = compute(action.update, localState, action.update.typeSensitive)
                                                        if (computation != null) {
                                                            updateStash.add(StashedUpdate(action.varName, computation, syst.name))
                                                        } else {
                                                            Log.addToLog("[Update Action] - Skipped an Action because of an error.", LogType.WARNING)
                                                        }
                                                    }
                                                }
                                            }

                                            // Compute selections
                                            for (selection in rule.action.selections) {
                                                val updates = select(selection)

                                                for (action in updates) {
                                                    when (action) {
                                                        is ExpressionAction -> {
                                                            val computation = compute(action.update, localState)

                                                            if (computation != null) {
                                                                updateStash.add(StashedUpdate(action.varName, computation, syst.name))
                                                            } else {
                                                                Log.addToLog("[Update Action] - Skipped an Action because of an error.", LogType.WARNING)
                                                            }
                                                        }
                                                        is ConditionAction -> {
                                                            val computation = compute(action.update, localState, action.update.typeSensitive)
                                                            if (computation != null) {
                                                                updateStash.add(StashedUpdate(action.varName, computation, syst.name))
                                                            } else {
                                                                Log.addToLog("[Update Action] - Skipped an Action because of an error.", LogType.WARNING)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        val updatedVariables = mutableListOf<String>()

                                        // Update the entire stash. Warn if a variable is udpated twice in one rule.
                                        for (update in updateStash) {
                                            val result = localState.setValue(update.varname, update.computation, update.scope)

                                            if (updatedVariables.contains(update.varname) && result == 0) {
                                                Log.addToLog("[State] - Variable ${update.varname} was updated more than once in one rule.", LogType.WARNING)
                                            } else if (result == 0) {
                                                updatedVariables.add(update.varname)
                                            }
                                        }
                                        updateCurrentState(localState, localCurrentState)
                                    } catch (e : Exception) {
                                        Log.addToLog("[Scheduler] - An error occurred while performing a rule update of the variables.", LogType.ERROR)
                                        Log.addToLog("$[Scheduler] - ${e.printStackTrace()}", LogType.ERROR)
                                    }
                                }
                                delay(rule.cooldown.milliseconds)
                            }
                        }
                    }
                }
                kotlinx.coroutines.awaitCancellation()
            }
        }

    }

    // Change the cooldown of a variable.
    // This can only happen when paused because the coroutines cannot be running for rules.
    fun updateCooldown(varname: String, cooldown: String) {
        val session = currentSession

        if (session == null) {
            Log.addToLog("[State-Edit] - Could not update cooldown of $varname. No emulator has been loaded.", LogType.ERROR)
            return
        }

        val longCooldown = cooldown.toLongOrNull() ?: run {
            Log.addToLog("[State-Edit] - Could not update cooldown of $varname. The inserted cooldown (${cooldown}) could not be transformed into a Long.", LogType.ERROR)
            return
        }

        if (session.job.isActive) {
            Log.addToLog("[State-Edit] - Could not update cooldown of $varname. The emulator cannot be running during cooldown updates.", LogType.WARNING)
            return
        }

        CoroutineScope(Dispatchers.Default).launch {
            mutex.withLock {
                session.state.setCooldown(varname, longCooldown)
                updateCurrentState(session.state, session.currentState)
            }
        }
    }

    // Manual update of a variable value
    fun updateVariable(varName : String, value : String) {
        val session = currentSession

        if (session == null) {
            Log.addToLog("[State-Edit] - Could not update state. No emulator has been loaded.", LogType.ERROR)
            return
        }

        if (value.isEmpty()) {
            Log.addToLog("[State-Edit] - Could not update state. The inserted value is empty.", LogType.ERROR)
            return
        }

        CoroutineScope(Dispatchers.Default).launch {
            try {
                mutex.withLock {
                    val currentValue = session.state.getValue(varName, "", true)
                    if (currentValue == null) {
                        Log.addToLog("[State-Edit] - Could not update state.", LogType.WARNING)
                        return@withLock
                    }

                    // Guess what the user was trying to type and create a value
                    val newValue = stringToAcceptableType(value, currentValue::class)


                    if (currentValue == newValue) {
                        Log.addToLog(
                            "[State-Edit] - Could not update $varName. The inserted value ($value) is equal or will evaluate to an equal value.",
                            LogType.WARNING
                        )
                        return@withLock
                    }

                    session.state.setValue(varName, newValue, " ", ignoreScope = true)
                    updateCurrentState(session.state, session.currentState)
                }



            } catch (e: Exception) {
                if (e is CancellationException) {
                    ensureActive()
                }
                Log.addToLog(e.printStackTrace().toString(), LogType.ERROR)
            }

        }

    }

    // Start the simulator
    fun startSimulator() {
        val session = currentSession

        if (session == null) {
            Log.addToLog("[Play] - Could not start emulator. No emulator has been loaded.", LogType.WARNING)
            return
        }

        if (session.job.isActive) {
            Log.addToLog("[Play] - Could not start emulator. Emulator is already running.", LogType.WARNING)
            return
        }

        // We paused and now we want to continue
        if (session.job.isCancelled) {
            Log.addToLog("[Play] - Continuing session...", LogType.INFO)
            val job = generateJob(session.usecase, session.state, session.currentState)
            val readSession = Session(session.fileName, session.simulator, session.usecase, session.state, job, session.currentState)
            val protocols = readSession.usecase.protocols
            currentSession = readSession
            job.start()

            startProtocols(protocols, readSession)
        }
        // We want to start fresh
        else {
            val protocols = session.usecase.protocols
            session.job.start()
            startProtocols(protocols, session)

        }
    }

    // Start all protocol clients and servers. No reference is kept, but they cancel when the main job cancels
    private fun startProtocols(protocols : List<ProtocolComponent>, session : Session) {
        protocols.forEach {
            when (it) {
                is MQTTComponent -> {
                    startMQTTClient(it, session, this)
                }
                is WebSocketComponent -> {
                    startWebsocket(it, session, this)
                }
                is SocketIOComponent -> {
                    startSocketIOClient(it, session, this)
                }
                is OPCUAComponent ->
                    startOPCUAClient(it, session, this)
            }
        }
    }
}