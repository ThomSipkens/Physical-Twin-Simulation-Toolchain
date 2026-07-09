package com.github.thomSipkens.emulator

import com.github.thomSipkens.EmulatorProperties
import com.github.thomSipkens.EmulatorProtocol
import com.github.thomSipkens.EmulatorSettings
import com.github.thomSipkens.EmulatorSystem
import com.github.thomSipkens.StashedUpdate
import com.github.thomSipkens.State
import com.github.thomSipkens.UpdateConditionAction
import com.github.thomSipkens.UpdateExpressionAction
import com.github.thomSipkens.emulator.state.State
import com.github.thomSipkens.properties.EmulatorProperties
import com.github.thomSipkens.protocols.EmulatorProtocol
import com.github.thomSipkens.settings.EmulatorSettings
import com.github.thomSipkens.system.EmulatorSystem
import com.github.thomSipkens.system.rules.UpdateConditionAction
import com.github.thomSipkens.system.rules.UpdateExpressionAction
import com.github.thomSipkens.util.ENDCOLOR
import com.github.thomSipkens.util.ORANGE
import com.github.thomSipkens.util.RED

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
import kotlinx.coroutines.channels.consumeEach
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

import java.util.Collections
import kotlin.collections.forEach
import kotlin.system.exitProcess
import kotlin.time.Duration.Companion.milliseconds

class DTEmulator(val properties : EmulatorProperties, val protocol : EmulatorProtocol, val system : EmulatorSystem, val settings : EmulatorSettings) {

    fun start() {
        val TOPIC = "sipkens/dsl/test"
        val observables = properties.observables.observablesList
        val actuators = properties.actuators.actuatorList
        val state = State(properties, system, settings.settings)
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
                            for (rule in syst.rules) {
                                if (rule.ruleCondition.evaluate(state)) {
                                    for (action in rule.ruleUpdate.updates.actions) {
                                        when (action) {
                                            is UpdateExpressionAction -> {
                                                val computation = action.update.compute(state)
                                                updateStash.add(StashedUpdate(action.varName, computation, syst.name, action.preserveType))
                                            }
                                            is UpdateConditionAction -> {
                                                val computation = action.update.evaluate(state)
                                                updateStash.add(StashedUpdate(action.varName, computation, syst.name, action.preserveType))
                                            }
                                        }
                                    }
                                    for (selection in rule.ruleUpdate.updates.selections) {
                                        val updates = selection.select()
                                        for (action in updates) {
                                            when (action) {
                                                is UpdateExpressionAction -> {
                                                    val computation = action.update.compute(state)
                                                    updateStash.add(StashedUpdate(action.varName, computation, syst.name, action.preserveType))
                                                }
                                                is UpdateConditionAction -> {
                                                    val computation = action.update.evaluate(state)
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