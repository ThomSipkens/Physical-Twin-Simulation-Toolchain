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
import com.github.ThomSipkens.properties.PropertiesComponent
import com.github.ThomSipkens.properties.Property
import com.github.ThomSipkens.properties.SubsystemVariable
import com.github.ThomSipkens.protocols.MQTTComponent
import com.github.ThomSipkens.protocols.WebSocketComponent
import com.github.ThomSipkens.protocols.mqtt.MQTTProtocol
import com.github.ThomSipkens.protocols.websockets.WebsocketProtocol
import com.github.ThomSipkens.system.rules.actions.ConditionAction
import com.github.ThomSipkens.system.rules.actions.ExpressionAction
import com.hivemq.client.mqtt.mqtt3.Mqtt3Client
import com.hivemq.client.mqtt.mqtt3.message.publish.Mqtt3Publish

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
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.consumeEach
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import java.io.File
import java.nio.charset.StandardCharsets
import java.util.Collections
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.collections.forEach
import kotlin.system.exitProcess
import kotlin.time.Duration.Companion.milliseconds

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
            val readState = State(readUsecase.properties, readUsecase.system, readUsecase.settings)
            val readCurrentState = mutableStateMapOf<String, String>()
            updateCurrentState(readState, readCurrentState)
            val readJob = generateJob(readUsecase, readState, readCurrentState)

            // Storing the information of the Emulator
            currentSession = Session(fileName, readEmulator, readUsecase, readState, readJob, readCurrentState)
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

        val readState = State(readUsecase.properties, readUsecase.system, readUsecase.settings)
        val readCurrentState = mutableStateMapOf<String, String>()
        updateCurrentState(readState, readCurrentState)
        val readJob = generateJob(readUsecase, readState, readCurrentState)

        currentSession = Session(session.fileName, session.emulator, readUsecase, readState, readJob, readCurrentState)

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
    private fun updateCurrentState(state : State, currentState: SnapshotStateMap<String, String>) {
        val snapshot : Map<String, Property> = state.getEnvironment()

        snapshot.forEach {
            if (it.value is SubsystemVariable) {
                currentState["(${(it.value as SubsystemVariable).subsystemName}) " + it.key] = it.value.value.toString()
            } else {
                currentState[it.key] = it.value.value.toString()
            }
        }
    }

    private fun generateJob(readUseCase : UseCaseComponent, readState : State, readCurrentState: SnapshotStateMap<String, String>) : Job {
        with(readUseCase) {
            val scope = CoroutineScope(Dispatchers.Default)
            return scope.launch(start = CoroutineStart.LAZY) {

                // We give its own reference so that when we update the global state, this job can still finish
                val localState = readState
                val localCurrentState = readCurrentState

                updateCurrentState(localState, localCurrentState)

                while(isActive) {
                    mutex.withLock {
                        try {
                            val updateStash = mutableListOf<StashedUpdate>()
                            for (syst in system.subSystems) {
                                for (rule in syst.rules.rules) {
                                    if (compute(rule.condition.condition, localState)) {
                                        for (action in rule.action.actions) {
                                            when (action) {
                                                is ExpressionAction -> {
                                                    val computation = compute(action.update, localState)
                                                    updateStash.add(StashedUpdate(action.varName, computation, syst.name, action.preserveType))
                                                }
                                                is ConditionAction -> {
                                                    val computation = compute(action.update, localState)
                                                    updateStash.add(StashedUpdate(action.varName, computation, syst.name, action.preserveType))
                                                }
                                            }
                                        }

                                        for (selection in rule.action.selections) {
                                            val updates = select(selection)
                                            for (action in updates) {
                                                when (action) {
                                                    is ExpressionAction -> {
                                                        val computation = compute(action.update, localState)
                                                        updateStash.add(StashedUpdate(action.varName, computation, syst.name, action.preserveType))
                                                    }
                                                    is ConditionAction -> {
                                                        val computation = compute(action.update, localState)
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
                            // actually preferred in an if-else setup.
                            // "We do this first as a backup and if this other thing can also be done, we do that after because its preferred."

                            val updatedVariables = mutableListOf<String>()

                            for (update in updateStash) {
                                localState.setValue(update.varname, update.computation, update.scope, update.preserveType)

                                if (updatedVariables.contains(update.varname)) {
                                    Log.addToLog("[State] - Variable ${update.varname} was updated more than once in one step.", LogType.WARNING)
                                } else {
                                    updatedVariables.add(update.varname)
                                }
                            }
                            updateCurrentState(localState, localCurrentState)
                        } catch (e: Exception) {
                            Log.addToLog("[Scheduler] - An error occurred while performing a step update of the variables.", LogType.ERROR)
                            Log.addToLog("${e.printStackTrace()}", LogType.ERROR)
                            // TODO When evaluating crashes, ensure you change this piece as well.
                            exitProcess(1)
                        }
                    }
                    delay(system.cooldown.milliseconds)
                }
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
            val properties = readSession.usecase.properties
            currentSession = readSession
            job.start()

            protocols.forEach {
                when (it) {
                    is MQTTComponent -> {
                        startMQTTClient(it, properties, readSession)
                    }
                    is WebSocketComponent -> {

                    }
                }
            }
        }
        // We want to start fresh
        else {
            val protocols = session.usecase.protocols
            val properties = session.usecase.properties
            session.job.start()

            protocols.forEach {
                when (it) {
                    is MQTTComponent -> {
                        startMQTTClient(it, properties, session)
                    }
                    is WebSocketComponent -> {

                    }
                }
            }
        }








                /*
            if (protocol.protocol is MQTTProtocol) {
                with(protocol.protocol) {
                    println("Broker and payload: $broker $payload")

                    val client = Mqtt3Client.builder()
                        .identifier("tester-${java.util.UUID.randomUUID()}")
                        .serverHost(broker.host)
                        .serverPort(broker.port)
                        .buildBlocking()

                    println("Connecting to broker...")
                    client.connect()
                    println("Connected!")

                    for (actuator in actuators) {
                        val topic = TOPIC + "/in/" + actuator.name
                        client.toAsync().subscribeWith()
                            .topicFilter(topic)
                            .callback { publish: Mqtt3Publish ->
                                val msg = String(publish.payloadAsBytes, StandardCharsets.UTF_8)
                                println("Received on $topic: $msg")

                                actuator.value = when (actuator.value) {
                                    is Int -> msg.toIntOrNull() ?: {
                                        actuator.value
                                        println("failed to update on $topic because $msg was of a wrong type.")
                                    }
                                    is Boolean -> msg.toBooleanStrictOrNull() ?: {
                                        actuator.value
                                        println("failed to update on $topic because $msg was of a wrong type.")
                                    }
                                    else -> actuator.value
                                }
                            }
                            .send()

                        println("Subscribed to $topic")
                    }

                    val scheduler = Executors.newSingleThreadScheduledExecutor()

                    scheduler.scheduleAtFixedRate({
                        for (observe in actuators + observables) {
                            val topic = TOPIC + "/out/" + observe.name
                            client.publishWith()
                                .topic(topic)
                                .payload(observe.value.toString().toByteArray())
                                .send()

                            println("Updated to $topic: ${observe.value}")
                        }
                    }, 5000L, payload.cooldown, TimeUnit.MILLISECONDS)
                }
            } else if (protocol.protocol is WebSocketProtocol) {
                coroutineScope {
                    launch(Dispatchers.IO) {
                        println("[SYSTEM]: Starting WebServer...")
                        startWebsocketServer(port = protocol.protocol.port)
                    }

                    delay(1000)

                    launch(Dispatchers.IO) {
                        println("[SYSTEM]: Starting WebClient...")
                        startWebsocketClient(url = protocol.protocol.url, cooldown = protocol.protocol.cooldown)
                    }
                }
            }
            */


    }

    private fun startMQTTClient(protocol: MQTTComponent, properties : PropertiesComponent, session : Session) {
        CoroutineScope(Dispatchers.IO + session.job).launch {
            val client = Mqtt3Client.builder()
                .identifier("tester-${java.util.UUID.randomUUID()}")
                .serverHost(protocol.broker.host)
                .serverPort(protocol.broker.port)
                .buildBlocking()

            client.connect()

            session.job.invokeOnCompletion {
                client.disconnect()
                println("client disconnect")
            }

            val TOPIC = "sipkens/dsl/test"

            for (actuator in properties.actuators) {
                val topic = TOPIC + "/in/" + actuator.name
                client.toAsync().subscribeWith()
                    .topicFilter(topic)
                    .callback { publish: Mqtt3Publish ->
                        val msg = String(publish.payloadAsBytes, StandardCharsets.UTF_8)
                        println("Received on $topic: $msg")

                        CoroutineScope(Dispatchers.Default).launch {
                            mutex.withLock {
                                actuator.value = when (actuator.value) {
                                    is Int -> msg.toIntOrNull() ?: run {
                                        println("failed to update on $topic because $msg was of a wrong type.")
                                        actuator.value
                                    }
                                    is Boolean -> msg.toBooleanStrictOrNull() ?: run {
                                        println("failed to update on $topic because $msg was of a wrong type.")
                                        actuator.value
                                    }
                                    else -> actuator.value
                                }
                            }
                        }

                    }
                    .send()

                println("Subscribed to $topic")
            }

            launch(Dispatchers.Default) {
                delay(protocol.payload.cooldown.milliseconds)

                while(isActive) {
                    val snapshot = mutableMapOf<String, String>()
                    // We ensure the mutex takes only the time it needs.
                    mutex.withLock {
                        for (observe in properties.actuators + properties.observables) {
                            snapshot[observe.name] = observe.value.toString()
                        }
                    }

                    for (observe in snapshot) {
                        val topic = TOPIC + "/out/" + observe.key
                        client.publishWith()
                            .topic(topic)
                            .payload(observe.value.toByteArray())
                            .send()

                        println("Updated to $topic: ${observe.value}")
                    }
                    delay(protocol.payload.cooldown.milliseconds)
                }
            }
        }
    }

    private fun startWebsocketServer(port: Int) {
        embeddedServer(ServerCIO, port = port) {
            val connectedClients: MutableSet<DefaultWebSocketServerSession> = Collections.synchronizedSet(LinkedHashSet())

            install(ServerWebSockets)

            routing {
                webSocket("/test") {
                    connectedClients.add(this)
                    println("[SERVER]: A new client connected! Total clients: ${connectedClients.size}")

                    try {
                        incoming.consumeEach { frame ->
                            if (frame is Frame.Text) {
                                val textReceived = frame.readText()
                                println("[SERVER] Broadcast: $textReceived")

                                val currentSession = this
                                connectedClients.forEach { client ->
                                    if (client != currentSession) {
                                        client.send(Frame.Text(textReceived))
                                    }
                                }
                            }
                        }
                    } catch (e: Exception) {
                        println("[SERVER]: Connection lost with a client.")
                    } finally {
                        connectedClients.remove(this)
                        println("[SERVER]: Client left. Total remaining: ${connectedClients.size}")
                    }
                }
            }
        }.start(wait = false)
        println("[SERVER]: Broadcast Engine is listening on port $port...")
    }

    private suspend fun startWebsocketClient(url: String, cooldown: Long) {
        // Fixed: Properly installed the client plugin inside the block!
        val client = HttpClient(ClientCIO) {
            install(ClientWebSockets)
        }

        try {
            client.clientWebSocket(url) {
                println("[CLIENT]: Connected successfully to -> $url")

                // Parallel background pipeline for active sending
                launch {
                    var count = 0
                    while (true) {
                        val payload = "{\"internal\": \"value\": ${20 - count}}"
                        send(Frame.Text(payload))
                        println("[CLIENT] Sending update #$count")

                        count++
                        delay(cooldown)
                    }
                }

                send(Frame.Text("{\"event\": \"engine_started\"}"))

                // Continuous message consumer loop
                incoming.consumeEach { frame ->
                    if (frame is Frame.Text) {
                        val message = frame.readText()
                        println("[CLIENT] Received from Server: $message")
                    }
                }
            }
        } catch (e: Exception) {
            println("[CLIENT CRITICAL ERROR]: ${e.localizedMessage}")
        } finally {
            client.close()
        }
    }
}