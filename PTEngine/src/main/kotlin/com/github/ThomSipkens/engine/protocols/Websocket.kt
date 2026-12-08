package com.github.ThomSipkens.engine.protocols

import com.github.ThomSipkens.engine.Engine
import com.github.ThomSipkens.engine.log.Log
import com.github.ThomSipkens.engine.log.LogType
import com.github.ThomSipkens.engine.session.Session
import com.github.ThomSipkens.engine.util.stringToAcceptableType
import com.github.ThomSipkens.protocols.WebSocketComponent
import com.github.ThomSipkens.protocols.websockets.WebsocketType
import com.github.ThomSipkens.system.variables.Variable

import io.ktor.server.engine.*
import io.ktor.server.cio.CIO as ServerCIO
import io.ktor.server.routing.*
import io.ktor.server.websocket.webSocket
import io.ktor.server.websocket.WebSockets as ServerWebSockets
import io.ktor.server.application.install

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
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.net.URI
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.milliseconds

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

// Created for the garbage collector use case. It may thus contain code specifically for that use case.
// There is a mode variable for the collector, which may only be sent once, and after only when it changes.
// There is also a JSON update for a list of variables. The tweaking for those will not work.

// Since the garbage collector requires both a server and a client, we start based on what is requested
// Servers and clients can still have the same setup in websockets
fun startWebsocket(protocol : WebSocketComponent, session : Session, engine : Engine) {
    when (protocol.type) {
        WebsocketType.SERVER -> {
            startWebsocketServer(protocol, session, engine)
        }
        WebsocketType.CLIENT -> {
            startWebsocketClient(protocol, session, engine)
        }
    }
}


fun startWebsocketServer(protocol : WebSocketComponent, session : Session, engine : Engine) {
    val scope = CoroutineScope(Dispatchers.IO + session.job)
    scope.launch {
        try {
            // Delay if chosen
            delay(protocol.startDelay.milliseconds)
            val server = embeddedServer(ServerCIO, port = protocol.port) {
                install(ServerWebSockets)

                routing {
                    val serverPath = URI(protocol.url).path.ifEmpty { "/" }
                    webSocket(serverPath) {
                        try {
                            var mode : String = ""

                            var environment = mapOf<String, Variable>()
                            // Set the mode based on the input model
                            engine.mutex.withLock {
                                environment = session.state.getEnvironment()

                                val readMode = session.state.getValue("mode", " ", true)
                                if (readMode == null) {
                                    Log.addToLog("[Server] - Set mode to Physical Mode.", LogType.WEBSOCKET)
                                    mode = "Physical Mode"
                                } else {
                                    if (readMode == "Simulation Mode" || readMode == "Physical Mode") {
                                        mode = readMode.toString()
                                    } else {
                                        Log.addToLog("[Server] - Set mode to Physical Mode.", LogType.WEBSOCKET)
                                        mode = "Physical Mode"
                                    }
                                }
                            }

                            // Sender end
                            // Launch a coroutine for each variable on this protocol with a delay of their cooldown
                            // The variables included in the JSON are not visible and won't be shared individually
                            for ((key, value) in environment) {
                                launch(Dispatchers.Default) {
                                    while (isActive) {
                                        var currentValue : Any? = null
                                        var skip = false

                                        engine.mutex.withLock {
                                            // Check visibility
                                            val isVisible = session.state.isVisible(key, protocol.name)

                                            if (isVisible == null) {
                                                Log.addToLog(
                                                    "[Server-Send] - Skipped update for unknown variable $key or unknown protocol ${protocol.name}",
                                                    LogType.WEBSOCKET
                                                )
                                                skip = true
                                            } else {
                                                if (isVisible) {
                                                    currentValue = session.state.getValue(key, " ", true)
                                                } else {
                                                    skip = true
                                                }
                                            }
                                        }
                                        // Send update if visible
                                        if (!skip) {
                                            if (currentValue == null) {
                                                Log.addToLog("[Server-Send] - Skipped update for variable $key to protocol ${protocol.name}.", LogType.WEBSOCKET)
                                            } else {
                                                val payload = "$key:${currentValue}"
                                                send(Frame.Text(payload))
                                                Log.addToLog("[Server-Send] - Sent on ${protocol.url} : $payload", LogType.WEBSOCKET)
                                            }
                                        }
                                        delay(value.cooldown.milliseconds)
                                    }
                                }
                            }

                            // List of variables for JSON
                            val numericKeys = listOf(
                                "Temperature_Organic", "Humidity_Organic", "Distance_Organic",
                                "Temperature_PMD", "Humidity_PMD", "Distance_PMD",
                                "Temperature_Paper", "Humidity_Paper", "Distance_Paper"
                            )
                            val boolKeys = listOf("Organic_isFull", "PMD_isFull", "Paper_isFull")

                            // Special launch for JSON
                            launch(Dispatchers.Default) {
                                while (isActive) {
                                    if (mode == "Physical Mode") {
                                        val jsonPayload = engine.mutex.withLock {
                                            buildJsonObject {
                                                for (key in numericKeys) {
                                                    val value = session.state.getValue(key, " ", true)
                                                    put(key, value?.toString()?.toDoubleOrNull() ?: 0.0)
                                                }
                                                for (key in boolKeys) {
                                                    val value = session.state.getValue(key, " ", true)
                                                    put(key, value?.toString()?.toBooleanStrictOrNull() ?: false)
                                                }
                                            }.toString()
                                        }

                                        send(Frame.Text(jsonPayload))
                                        Log.addToLog("[Server-Send] - Sent JSON on ${protocol.url} : $jsonPayload", LogType.WEBSOCKET)
                                    }
                                    delay(protocol.jsonCooldown.milliseconds)
                                }
                            }

                            // Receiver end
                            incoming.consumeEach { frame ->
                                if (frame is Frame.Text) {
                                    val message = frame.readText()
                                    Log.addToLog("[Server-Receive] - Received from Client: $message", LogType.WEBSOCKET)

                                    // Process the JSON
                                    if (message.trim().startsWith("{")) {
                                        try {
                                            val jsonObject = Json.parseToJsonElement(message).jsonObject

                                            engine.mutex.withLock {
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
                                                        Log.addToLog("[Server-Receive] - Could not update variable $key. Update skipped.", LogType.WEBSOCKET)
                                                    }
                                                }
                                                engine.updateCurrentState(session.state, session.currentState)
                                            }
                                        } catch (e: CancellationException) {
                                            throw e
                                        } catch (e: Exception) {
                                            Log.addToLog("[Server-Receive] - Failed to parse JSON: ${e.localizedMessage}", LogType.WEBSOCKET)
                                        }
                                    } else {
                                        // Process a regular variable and check if format is varName:value
                                        val received = message.split(':', limit = 2)
                                        if (received.size == 2) {
                                            val variable = received[0]
                                            val valueReceived = received[1]

                                            if (!session.state.isInEnvironment(variable)) {
                                                Log.addToLog("[Server-receive] - Received a message with an unknown variable name ($variable). Update skipped.", LogType.WEBSOCKET)
                                                return@consumeEach
                                            }

                                            engine.mutex.withLock {

                                                // Obtain current type of variable
                                                val currentType = session.state.getType(variable)

                                                if (currentType == null) {
                                                    Log.addToLog("[Server-receive] - Received a message with an unknown variable name ($variable). Update skipped.", LogType.WEBSOCKET)
                                                    return@consumeEach
                                                }
                                                // Check mutability
                                                val isMutable = session.state.isMutable(variable, protocol.name) ?: run {
                                                    Log.addToLog("[Server-receive] - Skipped update for unknown variable $variable or unknown protocol ${protocol.name}.", LogType.WEBSOCKET)
                                                    return@consumeEach
                                                }
                                                if (!isMutable) {
                                                    return@consumeEach
                                                }
                                                // Guess the correct value type and translate
                                                val value = stringToAcceptableType(valueReceived, currentType)

                                                val result = session.state.setValue(variable, value, " ", true)
                                                if (result == -1) {
                                                    Log.addToLog("[Server-Receive] - Could not update variable $variable. Update skipped.", LogType.WEBSOCKET)
                                                }
                                                // Update state view
                                                engine.updateCurrentState(session.state, session.currentState)
                                            }
                                        } else {
                                            // Change the mode if received
                                            if (message == "Physical Mode" || message == "Simulation Mode") {
                                                if (!session.state.isInEnvironment("mode")) {
                                                    mode = message
                                                    Log.addToLog("[Server-Receive] - Set mode to $message.", LogType.WEBSOCKET)
                                                } else {
                                                    engine.mutex.withLock {
                                                        val result = session.state.setValue("mode", message, " ", true)
                                                        if (result == -1) {
                                                            Log.addToLog("[Server-Receive] - Could not update variable mode. Update skipped.", LogType.WEBSOCKET)
                                                        }
                                                        mode = message
                                                        Log.addToLog("[Server-Receive] - Set mode to $message.", LogType.WEBSOCKET)
                                                        engine.updateCurrentState(session.state, session.currentState)
                                                    }
                                                }
                                            } else {
                                                Log.addToLog("[Server-Receive] - Recevied a message in an incorrect format '$message'. It should be 'varName:value'.", LogType.WEBSOCKET)
                                            }
                                        }
                                    }
                                }
                            }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            Log.addToLog("[Server] - Critical Error : ${e.localizedMessage}", LogType.WEBSOCKET)
                        }
                    }
                }
            }.start(wait = false)
            Log.addToLog("[Server] - Server started on port ${protocol.port}.", LogType.WEBSOCKET)

            session.job.invokeOnCompletion {
                server.stop(1000, 2000)
                Log.addToLog("[Server] - Server closed on port ${protocol.port}.", LogType.WEBSOCKET)
            }
        } catch (e : Exception) {
            Log.addToLog("[Server] - Critical Error : ${e.localizedMessage}", LogType.WEBSOCKET)
        }

    }
}

fun startWebsocketClient(protocol : WebSocketComponent, session : Session, engine : Engine) {
    try {
        val scope = CoroutineScope(Dispatchers.IO + session.job)
        scope.launch {
            val state = session.state
            // Delay if chosen
            delay(protocol.startDelay.milliseconds)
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
                            engine.mutex.withLock {
                                environment = state.getEnvironment()
                                // Read the mode at the start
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

                            // Sender end
                            // Launch a coroutine for each variable on this protocol with a delay of their cooldown
                            // The variables included in the JSON are not visible and won't be shared individually
                            for ((key, value) in environment) {
                                launch(Dispatchers.Default) {
                                    while (isActive) {
                                        var currentValue : Any? = null
                                        var skip = false

                                        engine.mutex.withLock {
                                            // Check visibility
                                            val isVisible = state.isVisible(key, protocol.name)

                                            if (isVisible == null) {
                                                Log.addToLog(
                                                    "[Client-Send] - Skipped update for unknown variable $key or unknown protocol ${protocol.name}",
                                                    LogType.WEBSOCKET
                                                )
                                                skip = true
                                            } else {
                                                if (isVisible) {
                                                    currentValue = state.getValue(key, " ", true)
                                                } else {
                                                    skip = true
                                                }
                                            }
                                        }
                                        // Send update if visibile. Send mode only when it changes
                                        if (!skip) {
                                            if (currentValue == null) {
                                                Log.addToLog("[Client-Send] - Skipped update for variable $key to protocol ${protocol.name}.", LogType.WEBSOCKET)
                                            } else {
                                                if (currentValue is String && (currentValue == "Simulation Mode" || currentValue == "Physical Mode")) {
                                                    if (!startUp && currentValue != mode) {
                                                        send(Frame.Text(currentValue))
                                                        Log.addToLog("[Client-Send] - Sent on ${protocol.url} : $currentValue", LogType.WEBSOCKET)
                                                        mode = currentValue
                                                    } else if (startUp) {
                                                        send(Frame.Text(currentValue))
                                                        Log.addToLog("[Client-Send] - Sent on ${protocol.url} : $currentValue", LogType.WEBSOCKET)
                                                        mode = currentValue
                                                        startUp = false
                                                    }
                                                } else {
                                                    val payload = "$key:${currentValue}"
                                                    send(Frame.Text(payload))
                                                    Log.addToLog("[Client-Send] - Sent on ${protocol.url} : $payload", LogType.WEBSOCKET)
                                                }
                                            }
                                        }

                                        delay(value.cooldown.milliseconds)

                                    }
                                }
                            }

                            // Variables for JSON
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
                                        val jsonPayload = engine.mutex.withLock {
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

                            // Receiver end
                            incoming.consumeEach { frame ->
                                if (frame is Frame.Text) {
                                    val message = frame.readText()
                                    Log.addToLog("[Client-Receive] - Received from Server: $message", LogType.WEBSOCKET)

                                    // Receiving JSON update
                                    if (message.trim().startsWith("{")) {
                                        try {
                                            val jsonObject = Json.parseToJsonElement(message).jsonObject

                                            engine.mutex.withLock {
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
                                                engine.updateCurrentState(session.state, session.currentState)
                                            }
                                        } catch (e: CancellationException) {
                                            throw e
                                        } catch (e: Exception) {
                                            Log.addToLog("[Client-Receive] - Failed to parse JSON: ${e.localizedMessage}", LogType.WEBSOCKET)
                                        }
                                    } else {
                                        // Receiving regular variables and checking if format is varName:value
                                        val received = message.split(':', limit = 2)
                                        if (received.size == 2) {
                                            val variable = received[0]
                                            val valueReceived = received[1]

                                            if (!session.state.isInEnvironment(variable)) {
                                                Log.addToLog("[Client-receive] - Received a message with an unknown variable name ($variable). Update skipped.", LogType.WEBSOCKET)
                                                return@consumeEach
                                            }

                                            engine.mutex.withLock {
                                                // Obtain current type of variable
                                                val currentType = session.state.getType(variable)

                                                if (currentType == null) {
                                                    Log.addToLog("[Client-receive] - Received a message with an unknown variable name ($variable). Update skipped.", LogType.WEBSOCKET)
                                                    return@consumeEach
                                                }
                                                //Check mutability
                                                val isMutable = session.state.isMutable(variable, protocol.name) ?: run {
                                                    Log.addToLog("[Client-receive] - Skipped update for unknown variable $variable or unknown protocol ${protocol.name}.", LogType.WEBSOCKET)
                                                    return@consumeEach
                                                }
                                                if (!isMutable) {
                                                    return@consumeEach
                                                }
                                                // Guess the correct value type and translate
                                                val value = stringToAcceptableType(valueReceived, currentType)
                                                // Execute the update
                                                val result = session.state.setValue(variable, value, " ", true)
                                                if (result == -1) {
                                                    Log.addToLog("[Client-Receive] - Could not update variable $variable. Update skipped.", LogType.WEBSOCKET)
                                                }
                                                // Update state view
                                                engine.updateCurrentState(session.state, session.currentState)
                                            }
                                        } else {
                                            Log.addToLog("[Client-Receive] - Recevied a message in an incorrect format '$message'. It should be 'varName:value'.", LogType.WEBSOCKET)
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
    } catch (e : Exception) {
        Log.addToLog("[Client] - Critical Error : ${e.localizedMessage}", LogType.WEBSOCKET)
    }
}