package com.github.ThomSipkens.engine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import com.github.ThomSipkens.emulator.EmulatorComponent
import com.github.ThomSipkens.emulator.usecase.UseCaseComponent
import com.github.ThomSipkens.engine.Update.StashedUpdate
import com.github.ThomSipkens.engine.Update.compute
import com.github.ThomSipkens.engine.Update.select
import com.github.ThomSipkens.engine.log.Log
import com.github.ThomSipkens.engine.log.LogType
import com.github.ThomSipkens.engine.session.Session
import com.github.ThomSipkens.engine.state.State
import com.github.ThomSipkens.engine.state.convertNumberTypes
import com.github.ThomSipkens.engine.util.ErrorObject
import com.github.ThomSipkens.engine.util.PTException
import com.github.ThomSipkens.engine.util.isAcceptableType
import com.github.ThomSipkens.engine.util.isUnsigned
import com.github.ThomSipkens.engine.util.stringToAcceptableType
import com.github.ThomSipkens.system.variables.Variable
import com.github.ThomSipkens.system.variables.SubsystemVariable
import com.github.ThomSipkens.protocols.MQTTComponent
import com.github.ThomSipkens.protocols.SocketIOComponent
import com.github.ThomSipkens.protocols.WebSocketComponent
import com.github.ThomSipkens.system.rules.actions.ConditionAction
import com.github.ThomSipkens.system.rules.actions.ExpressionAction
import com.hivemq.client.mqtt.mqtt3.Mqtt3Client

import io.socket.client.IO
import io.socket.client.Socket

import io.ktor.server.engine.*
import io.ktor.server.cio.CIO as ServerCIO
import io.ktor.server.routing.*
import io.ktor.server.websocket.webSocket
import io.ktor.server.websocket.WebSockets as ServerWebSockets
import io.ktor.server.application.install
import io.ktor.server.websocket.DefaultWebSocketServerSession

import io.ktor.client.plugins.websocket.WebSockets as ClientWebSockets
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO as ClientCIO
import io.ktor.client.plugins.websocket.webSocket as clientWebSocket

import io.ktor.websocket.Frame
import io.ktor.websocket.readText

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.consumeEach
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import sun.rmi.transport.DGCAckHandler.received
import java.io.File
import java.nio.charset.StandardCharsets
import java.util.concurrent.ConcurrentHashMap
import kotlin.collections.forEach
import kotlin.collections.iterator
import kotlin.system.exitProcess
import kotlin.time.Duration.Companion.milliseconds

import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlin.coroutines.cancellation.CancellationException

class Engine() {

    private var currentSession by mutableStateOf<Session?>(null)
    val read get() = currentSession != null
    val currentUsecase get() = currentSession?.usecase?.name
    val useCases get() = currentSession?.emulator?.useCases
    val currentState get() = currentSession?.currentState
    val currentFileName get() = currentSession?.fileName
    val currentEmulator get() = currentSession?.emulator
    private val mutex = Mutex()


    fun readEmulator(filePath : String) {
        val session = currentSession

        if (session != null) {
            stopEmulator()
        }

        val customJson = Json {
            classDiscriminator = "JsonDiscriminatorType"
            ignoreUnknownKeys = true
        }

        val file : File = File(filePath)

        if (file.exists() && file.canRead()) {
            var readEmulator : EmulatorComponent? = null
            try {
                readEmulator = customJson.decodeFromString<EmulatorComponent>(file.readText())
            } catch (e : Exception) {
                Log.addToLog("[Loading] - Could not load emulator file at $filePath. The structure could not be read correctly. Verify that it is an emulator file and that the syntax is correct. You can utilize the DSL to verify this. Error: ${e.message}", LogType.ERROR)
                return
            }

            clearCurrentLoad()

            initializeEmulator(file.nameWithoutExtension, readEmulator)
            return
        }

        Log.addToLog("[Loading] - Could not load emulator file at $filePath. Check if the file exists and that there is permission to access it.",
            LogType.ERROR)
    }

    // Does not clear the values yet to provide them to the user while stopped.
    fun stopEmulator() {
        pauseEmulator(stopping = true)
        clearCurrentLoad()
    }


    fun pauseEmulator(stopping : Boolean = false) {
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


    // The only place that makes items null
    private fun clearCurrentLoad() {
        currentSession = null
    }

    // req: readEmulator != Null
    private fun initializeEmulator(fileName : String, readEmulator: EmulatorComponent) {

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

    fun swapUsecase(name : String) {

        val session = currentSession

        if (session == null) {
            Log.addToLog("[Use-case] - Could not swap use-case. No emulator has been loaded.", LogType.ERROR)
            return
        }

        stopEmulator()

        val readUsecase = getUsecase(name, session)

        if (readUsecase == null) {
            Log.addToLog("[Use-case] - Could not swap use-case. Could not obtain the use-case.", LogType.ERROR)
            return
        }

        try {
            val readState = State(readUsecase.protocols, readUsecase.system, readUsecase.settings)
            val readCurrentState = mutableStateMapOf<String, Variable>()
            CoroutineScope(Dispatchers.Default).launch {
                mutex.withLock {
                    updateCurrentState(readState, readCurrentState)
                }
            }
            val readJob = generateJob(readUsecase, readState, readCurrentState)

            currentSession = Session(session.fileName, session.emulator, readUsecase, readState, readJob, readCurrentState)
        } catch (e : PTException) {
            clearCurrentLoad()
            Log.addToLog("[Use-Case] - Could not swap use-case. Closed the current emulator.", LogType.WARNING)
        }


        Log.addToLog("[Use-case] - Swapped to use-case to $name.", LogType.INFO)
    }

    fun getUsecase(name : String, runningSession : Session? = currentSession) : UseCaseComponent? {
        val session = runningSession
        if (session == null) {
            Log.addToLog("[Use-case] - Could not obtain the use-case. No emulator has been loaded.", LogType.ERROR)
            return null
        }

        for (case in session.emulator.useCases) {
            if (case.name == name) {
                return case
            }
        }
        Log.addToLog("[Use-case] - Could not obtain the use-case. A request was made for a use-case that does not exist.", LogType.ERROR)
        return null
    }

    // Be sure to clear it when you restart
    private fun updateCurrentState(state : State, currentState: SnapshotStateMap<String, Variable>) {
        val snapshot : Map<String, Variable> = state.getEnvironment()

        snapshot.forEach { (key, value) ->
            if (value is SubsystemVariable) {
                //currentState["(${value.subsystemName}) " + key] = value
                currentState[key] = value
            } else {
                currentState[key] = value
            }
        }
    }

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

    fun getProtocolNames() : Set<String> {
        val session = currentSession

        if (session == null) {
            Log.addToLog("[State-Edit] - Could not get protocol names. No emulator has been loaded.", LogType.ERROR)
            return setOf()
        }

        return session.state.getProtocolNames()
    }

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
                                        val ruleCond = compute(rule.condition.condition, localState)

                                        if (ruleCond == null) {
                                            Log.addToLog("[Update Rule] - Skipped a Rule because of an error.", LogType.WARNING)
                                            return@withLock
                                        }

                                        if (ruleCond) {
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
                                                        val computation = compute(action.update, localState)
                                                        if (computation != null) {
                                                            updateStash.add(StashedUpdate(action.varName, computation, syst.name))
                                                        } else {
                                                            Log.addToLog("[Update Action] - Skipped an Action because of an error.", LogType.WARNING)
                                                        }
                                                    }
                                                }
                                            }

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
                                                            val computation = compute(action.update, localState)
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

                                        for (update in updateStash) {
                                            val result = localState.setValue(update.varname, update.computation, update.scope)

                                            if (updatedVariables.contains(update.varname) && result == 0) {
                                                Log.addToLog("[State] - Variable ${update.varname} was updated more than once in one step.", LogType.WARNING)
                                            } else if (result == 0) {
                                                updatedVariables.add(update.varname)
                                            }
                                        }
                                        updateCurrentState(localState, localCurrentState)
                                    } catch (e : Exception) {
                                        Log.addToLog("[Scheduler] - An error occurred while performing a step update of the variables.", LogType.ERROR)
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
                Log.addToLog(e.printStackTrace().toString(), LogType.ERROR)
            }

        }

    }

    fun startEmulator() {
        //TODO: What happens if an update is inbound or outbound. This can destroy the functionality of the system,
        // while at the same time, response time can be vital in DT, so you don't always want to wait for updates.
        // This is fixed with Mutex. Writing tasks share a "key" that they need to update. If the other has it, it has to wait.

        //TODO: What if outbound updates happen at the same time as scheduled updates? They might be sent mid-update.
        // We use the snapshot pattern.
        // Atomic Swap / Immutable State patterns?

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
            val readSession = Session(session.fileName, session.emulator, session.usecase, session.state, job, session.currentState)
            val protocols = readSession.usecase.protocols
            currentSession = readSession
            job.start()

            protocols.forEach {
                when (it) {
                    is MQTTComponent -> {
                        startMQTTClient(it, readSession)
                    }
                    is WebSocketComponent -> {
                        //startWebsocketServer(it, readSession)
                        startWebsocketClient(it, readSession)
                    }
                    is SocketIOComponent -> {
                        startSocketIOClient(it, readSession)
                    }
                }
            }
        }
        // We want to start fresh
        else {
            val protocols = session.usecase.protocols
            session.job.start()

            protocols.forEach {
                when (it) {
                    is MQTTComponent -> {
                        startMQTTClient(it, session)
                    }
                    is WebSocketComponent -> {
                        //startWebsocketServer(it, session)
                        startWebsocketClient(it, session)
                    }
                    is SocketIOComponent -> {
                        startSocketIOClient(it, session)
                    }
                }
            }
        }
    }

    private fun startMQTTClient(protocol: MQTTComponent, session : Session) {
        val scope = CoroutineScope(Dispatchers.IO + session.job)

        scope.launch {
            val state = session.state
            val client = Mqtt3Client.builder()
                .identifier("tester-${java.util.UUID.randomUUID()}")
                .serverHost(protocol.broker.host)
                .serverPort(protocol.broker.port)
                .buildAsync()

            client.connect()

            session.job.invokeOnCompletion {
                client.disconnect()
                Log.addToLog("[Client] - Client disconnected", LogType.MQTT)
            }

            val TOPIC = "sipkens/dsl/test"

            client.subscribeWith().topicFilter("$TOPIC/in/+").callback {
                val detailedTopic = it.topic.toString()
                val varName = detailedTopic.substringAfterLast('/')

                scope.launch(Dispatchers.Default) {
                    mutex.withLock {
                        val currentValue = state.getValue(varName, " ", ignoreScope = true) ?: run {
                            Log.addToLog("[Client] - Skipped unknown variable $varName", LogType.MQTT)
                            return@withLock
                        }

                        val isMutable = state.isMutable(varName, protocol.name) ?: run {
                            Log.addToLog("[Client] - Skipped update for unknown variable $varName or unknown protocol ${protocol.name}.", LogType.MQTT)
                            return@withLock
                        }
                        if (!isMutable) {
                            return@withLock
                        }

                        val msg = String(it.payloadAsBytes, StandardCharsets.UTF_8)
                        Log.addToLog("[Client-Receive] - Received on $detailedTopic: $msg", LogType.MQTT)

                        scope.launch(Dispatchers.Default) {
                            mutex.withLock {
                                val result = state.setValue(varName, stringToAcceptableType(msg, currentValue::class), " ", true)
                                if (result == -1) {
                                    Log.addToLog("[Client-Receive] - Skipped update of variable $varName", LogType.MQTT)
                                }
                                updateCurrentState(state, session.currentState)
                            }
                        }
                    }
                }
            }.send()

            Log.addToLog("[Client-Receive] - Subscribed to $TOPIC/in/+", LogType.MQTT)

            var environment = mapOf<String, Variable>()
            mutex.withLock {
                environment = state.getEnvironment()
            }

            for (variable in environment) {

                launch(Dispatchers.Default) {
                    delay(variable.value.cooldown.milliseconds)

                    while(isActive) {
                        var currentValue : Any? = null
                        var skip = false

                        mutex.withLock {
                            val isVisible = state.isVisible(variable.key, protocol.name)

                            if (isVisible == null) {
                                Log.addToLog("[Client-Receive] - Skipped update for unknown variable ${variable.key} or unknown protocol ${protocol.name}", LogType.MQTT)
                                skip = true
                            } else {
                                if (isVisible) {
                                    currentValue = state.getValue(variable.key, " ", true)
                                } else {
                                    skip = true
                                }
                            }
                        }

                        if (!skip) {
                            if (currentValue == null) {
                                Log.addToLog("[Client-Receive] - Skipped update for variable ${variable.key} to protocol ${protocol.name}.", LogType.MQTT)
                            } else {
                                val topic = TOPIC + "/out/" + variable.key
                                client.publishWith()
                                    .topic(topic)
                                    .payload(currentValue.toString().toByteArray())
                                    .send()
                                Log.addToLog("[Client-Send] - Sent on $topic: ${currentValue}", LogType.MQTT)
                            }
                        }

                        delay(variable.value.cooldown.milliseconds)
                    }
                }
            }
        }
    }

    private fun startWebsocketServer(protocol : WebSocketComponent, session : Session) {
        CoroutineScope(Dispatchers.IO + session.job).launch {
            val connectedClients = ConcurrentHashMap.newKeySet<DefaultWebSocketServerSession>()

            val server = embeddedServer(ServerCIO, port = protocol.port) {
                //val connectedClients: MutableSet<DefaultWebSocketServerSession> = Collections.synchronizedSet(LinkedHashSet())
                install(ServerWebSockets)

                routing {
                    webSocket("/test") {
                        connectedClients.add(this)
                        Log.addToLog("[Server] - A new client connected. Total clients: ${connectedClients.size}", LogType.WEBSOCKET)

                        try {
                            incoming.consumeEach { frame ->
                                if (frame is Frame.Text) {
                                    val textReceived = frame.readText()
                                    Log.addToLog("[Server] - Broadcasting to all clients: $textReceived", LogType.WEBSOCKET)

                                    val currentSession = this
                                    connectedClients.forEach { client ->
                                        if (client != currentSession) {
                                            client.send(Frame.Text(textReceived))
                                        }
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            Log.addToLog("[Server] - Connection lost with a client.", LogType.WEBSOCKET)
                        } finally {
                            connectedClients.remove(this)
                            Log.addToLog("[Server] - Client left. Total remaining: ${connectedClients.size}", LogType.WEBSOCKET)
                        }
                    }
                }
            }.start(wait = false)
            Log.addToLog("[Server] - Server is listening on port ${protocol.port}.", LogType.WEBSOCKET)

            session.job.invokeOnCompletion {
                server.stop(1000, 2000)
                Log.addToLog("[Server] - Server closed on port ${protocol.port}.", LogType.WEBSOCKET)
            }
        }
    }

    private fun startWebsocketClient(protocol : WebSocketComponent, session : Session) {
        val scope = CoroutineScope(Dispatchers.IO + session.job)
        scope.launch {
            val state = session.state
            // Small delay so the server can boot up
            delay(1000.milliseconds)
            val client = HttpClient(ClientCIO) {
                install(ClientWebSockets)
            }

            try {
                while(isActive) {
                    try {
                        client.clientWebSocket(protocol.url) {
                            Log.addToLog("[Client] - Connected successfully to ${protocol.url}.", LogType.WEBSOCKET)
                            var mode : String = ""
                            var startUp = true



                            var environment = mapOf<String, Variable>()
                            mutex.withLock {
                                environment = state.getEnvironment()

                                val readMode = state.getValue("mode", " ", true)
                                if (readMode == null) {
                                    Log.addToLog("[Client] - Set mode to Physical Mode.", LogType.WEBSOCKET)
                                    mode = "Physical Mode"
                                } else {
                                    if (readMode == "Simulation Mode" || readMode == "Physical Mode") {
                                        mode = readMode.toString()
                                    } else {
                                        Log.addToLog("[Client] - Set mode to Physical Mode.", LogType.WEBSOCKET)
                                        mode = "Physical Mode"
                                    }
                                }
                            }

                            for (variable in environment) {
                                launch(Dispatchers.Default) {
                                    while (isActive) {
                                        var currentValue : Any? = null
                                        var skip = false

                                        mutex.withLock {
                                            val isVisible = state.isVisible(variable.key, protocol.name)

                                            if (isVisible == null) {
                                                Log.addToLog(
                                                    "[Client-Receive] - Skipped update for unknown variable ${variable.key} or unknown protocol ${protocol.name}",
                                                    LogType.WEBSOCKET
                                                )
                                                skip = true
                                            } else {
                                                if (isVisible) {
                                                    currentValue = state.getValue(variable.key, " ", true)
                                                } else {
                                                    skip = true
                                                }
                                            }
                                        }
                                        if (!skip) {
                                            if (currentValue == null) {
                                                Log.addToLog("[Client-Receive] - Skipped update for variable ${variable.key} to protocol ${protocol.name}.", LogType.WEBSOCKET)
                                            } else {
                                                if (currentValue is String && (currentValue == "Simulation Mode" || currentValue == "Physical Mode")) {
                                                    if (!startUp && currentValue != mode) {
                                                        send(Frame.Text(currentValue))
                                                        if (currentValue == "Physical Mode") {
                                                            delay(50.milliseconds)
                                                            send(Frame.Text(currentValue))
                                                        }
                                                        mode = currentValue
                                                    } else if (startUp) {
                                                        send(Frame.Text(currentValue))
                                                        if (currentValue == "Physical Mode") {
                                                            delay(50.milliseconds)
                                                            send(Frame.Text(currentValue))
                                                        }
                                                        mode = currentValue
                                                        startUp = false
                                                    }

                                                } else {
                                                    val payload = "[${currentValue::class.simpleName}] ${variable.key} : ${currentValue}"
                                                    send(Frame.Text(payload))
                                                    Log.addToLog("[Client-Send] - Sent on ${protocol.url} : $payload", LogType.WEBSOCKET)
                                                }
                                            }
                                        }

                                        delay(variable.value.cooldown.milliseconds)

                                    }
                                }
                            }

                            val numericKeys = listOf(
                                "Temperature_Organic", "Humidity_Organic", "Distance_Organic",
                                "Temperature_PMD", "Humidity_PMD", "Distance_PMD",
                                "Temperature_Paper", "Humidity_Paper", "Distance_Paper"
                            )
                            val boolKeys = listOf("Organic_isFull", "PMD_isFull", "Paper_isFull")

                            // Special launch for JSON
                            launch(Dispatchers.Default) {
                                while (isActive) {
                                    if (mode == "Simulation Mode") {
                                        val jsonPayload = mutex.withLock {
                                            buildJsonObject {
                                                for (key in numericKeys) {
                                                    val value = state.getValue(key, " ", true)
                                                    put(key, value?.toString()?.toDoubleOrNull() ?: 0.0)
                                                }
                                                for (key in boolKeys) {
                                                    val value = state.getValue(key, " ", true)
                                                    put(key, value?.toString()?.toBooleanStrictOrNull() ?: false)
                                                }
                                            }.toString()
                                        }

                                        send(Frame.Text(jsonPayload))
                                        Log.addToLog("[Client-Send] - Sent JSON on ${protocol.url} : $jsonPayload", LogType.WEBSOCKET)
                                    }
                                    delay(protocol.jsonCooldown.milliseconds)
                                }
                            }

                            // Continuous message consumer loop
                            incoming.consumeEach { frame ->
                                if (frame is Frame.Text) {
                                    val message = frame.readText()
                                    Log.addToLog("[Client-Receive] - Received from Server: $message", LogType.WEBSOCKET)

                                    if (message.trim().startsWith("{")) {
                                        try {
                                            val jsonObject = Json.parseToJsonElement(message).jsonObject

                                            mutex.withLock {
                                                jsonObject.forEach { (key, element) ->
                                                    val primitive = element.jsonPrimitive
                                                    val typedValue: Any = when {
                                                        primitive.isString -> primitive.content
                                                        primitive.booleanOrNull != null -> primitive.booleanOrNull!!
                                                        primitive.doubleOrNull != null -> primitive.doubleOrNull!!
                                                        else -> primitive.content
                                                    }

                                                    val result = session.state.setValue(key, typedValue, " ", true)
                                                    if (result == -1) {
                                                        Log.addToLog("[Client-Receive] - Could not update variable $key. Update skipped.", LogType.WEBSOCKET)
                                                    }
                                                }
                                                updateCurrentState(session.state, session.currentState)
                                            }
                                        } catch (e: CancellationException) {
                                            throw e
                                        } catch (e: Exception) {
                                            Log.addToLog("[Client-Receive] - Failed to parse JSON: ${e.localizedMessage}", LogType.WEBSOCKET)
                                        }
                                    }
                                }
                            }
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.addToLog("[Client] - Critical Error : ${e.localizedMessage}", LogType.WEBSOCKET)
                    }

                    if (isActive){
                        delay(3000.milliseconds)
                    }
                }
            }
             finally {
                client.close()
                Log.addToLog("[Client] - Disconnected.", LogType.WEBSOCKET)
            }
        }
    }

    private fun startSocketIOClient(protocol : SocketIOComponent, session : Session) {
        val scope = CoroutineScope(Dispatchers.IO + session.job)
        scope.launch {
            val state = session.state

            val options = IO.Options.builder().build()
            val socket = IO.socket(protocol.url, options)

            socket.on(Socket.EVENT_CONNECT) {
                Log.addToLog("[Client] - Connected successfully to ${protocol.url}.", LogType.SOCKETIO)
            }

            socket.on(Socket.EVENT_CONNECT_ERROR) { args ->

                Log.addToLog("[Connection] Connection of client to server failed.", LogType.SOCKETIO)
            }

            socket.on("inputUpdate") { args ->
                val payload = args[0] as String
                Log.addToLog("[Client-Receive] - Received from Server: $payload", LogType.SOCKETIO)

                val received = payload.split(':')
                if (received.size == 2) {
                    val variable = received[0]
                    val valueReceived = received[1]

                    if (!session.state.isInEnvironment(variable)) {
                        Log.addToLog("[Client-receive] - Received a message with an unknown variable name ($variable). Update skipped.", LogType.SOCKETIO)
                        return@on
                    }

                    val currentType = session.state.getType(variable)

                    if (currentType == null) {
                        Log.addToLog("[Client-receive] - Received a message with an unknown variable name ($variable). Update skipped.", LogType.SOCKETIO)
                        return@on
                    }

                    val value = stringToAcceptableType(valueReceived, currentType)

                    val result = session.state.setValue(variable, value, " ", true)
                    if (result == -1) {
                        Log.addToLog("[Client-Receive] - Could not update variable $variable. Update skipped.", LogType.SOCKETIO)
                    }
                    updateCurrentState(session.state, session.currentState)
                } else {
                    Log.addToLog("[Client-Receive] - Recevied a message in an incorrect format '$payload'. It should be 'varName:value'.", LogType.SOCKETIO)
                }
            }

            socket.connect()

            try {
                var environment = mapOf<String, Variable>()
                mutex.withLock {
                    environment = state.getEnvironment()
                }

                for (variable in environment) {
                    launch(Dispatchers.Default) {
                        while (isActive) {

                            if (!socket.connected()) {
                                delay(1000.milliseconds)
                                continue
                            }

                            var currentValue : Any? = null
                            var skip = false

                            mutex.withLock {
                                val isVisible = state.isVisible(variable.key, protocol.name)

                                if (isVisible == null) {
                                    Log.addToLog(
                                        "[Client-Receive] - Skipped update for unknown variable ${variable.key} or unknown protocol ${protocol.name}",
                                        LogType.SOCKETIO
                                    )
                                    skip = true
                                } else {
                                    if (isVisible) {
                                        currentValue = state.getValue(variable.key, " ", true)
                                    } else {
                                        skip = true
                                    }
                                }
                            }
                            if (!skip) {
                                if (currentValue == null) {
                                    Log.addToLog("[Client-Receive] - Skipped update for variable ${variable.key} to protocol ${protocol.name}.", LogType.SOCKETIO)
                                } else {
                                    val payload = "${variable.key}:${currentValue}"

                                    socket.emit(protocol.outputEvent, payload)

                                    Log.addToLog("[Client-Send] - Sent on ${protocol.url} : $payload", LogType.SOCKETIO)
                                }
                            }

                            delay(variable.value.cooldown.milliseconds)
                        }
                    }
                }

                kotlinx.coroutines.awaitCancellation()

            } catch (e: Exception) {
                Log.addToLog("[Client] - Critical Error : ${e.localizedMessage}", LogType.SOCKETIO)
            } finally {
                socket.disconnect()
                Log.addToLog("[Client] - Disconnected.", LogType.SOCKETIO)
            }
        }
    }
}