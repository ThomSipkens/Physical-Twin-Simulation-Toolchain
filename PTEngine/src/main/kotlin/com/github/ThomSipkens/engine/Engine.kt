package com.github.ThomSipkens.engine

import androidx.compose.runtime.mutableStateMapOf
import com.github.ThomSipkens.emulator.EmulatorComponent
import com.github.ThomSipkens.engine.Update.StashedUpdate
import com.github.ThomSipkens.engine.Update.compute
import com.github.ThomSipkens.engine.Update.select
import com.github.ThomSipkens.engine.log.Log
import com.github.ThomSipkens.engine.log.LogType
import com.github.ThomSipkens.engine.state.State
import com.github.ThomSipkens.engine.util.ENDCOLOR
import com.github.ThomSipkens.engine.util.ORANGE
import com.github.ThomSipkens.engine.util.RED
import com.github.ThomSipkens.properties.Property
import com.github.ThomSipkens.properties.SubsystemVariable
import com.github.ThomSipkens.system.rules.actions.ConditionAction
import com.github.ThomSipkens.system.rules.actions.ExpressionAction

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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.consumeEach
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import java.io.File
import java.util.Collections
import kotlin.collections.forEach
import kotlin.system.exitProcess
import kotlin.time.Duration.Companion.milliseconds

class Engine() {

    private var emulator : EmulatorComponent? = null
    val currentState = mutableStateMapOf<String, String>()

    fun readEmulator(filePath : String) {
        val customJson = Json {
            classDiscriminator = "JsonDiscriminatorType"
            ignoreUnknownKeys = true
        }

        val file : File = File(filePath)

        if (file.exists() && file.canRead()) {
            emulator = customJson.decodeFromString<EmulatorComponent>(file.readText())
            //TODO Remove this line here. It is for testing if the load is successful
            startEmulator(emulator!!)
            return
        }

        throw Exception("$RED[Deserialization] - Error - Could not load emulator file $filePath. Check if the file exists and that there is permission to access it.$ENDCOLOR")
    }

    // Be sure to clear it when you restart
    private fun updateCurrentState(state : State) {
        val snapshot : Map<String, Property> = state.getEnvironment()

        snapshot.forEach {
            if (it.value is SubsystemVariable) {
                currentState["(${(it.value as SubsystemVariable).subsystemName}) " + it.key] = it.value.value.toString()
            } else {
                currentState[it.key] = it.value.value.toString()
            }
        }

    }

    private fun startEmulator(emulator : EmulatorComponent) {
        currentState.clear()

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
                val scheduler = CoroutineScope(Dispatchers.Default + SupervisorJob()).launch {
                    updateCurrentState(state)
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
                                        Log.addToLog("[State] - Variable ${update.varname} was updated more than once in one step.", LogType.WARNING)
                                    } else {
                                        updatedVariables.add(update.varname)
                                    }
                                }
                                updateCurrentState(state)
                            } catch (e: Exception) {
                                Log.addToLog("[Scheduler] - An error occurred while performing a step update of the variables.", LogType.ERROR)
                                Log.addToLog("${e.printStackTrace()}", LogType.ERROR)
                                exitProcess(1)
                            }
                        }
                        delay(system.cooldown.milliseconds)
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