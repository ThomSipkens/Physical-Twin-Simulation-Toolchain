package com.github.ThomSipkens.engine.protocols

import com.github.ThomSipkens.engine.Engine
import com.github.ThomSipkens.engine.log.Log
import com.github.ThomSipkens.engine.log.LogType
import com.github.ThomSipkens.engine.session.Session
import com.github.ThomSipkens.engine.util.stringToAcceptableType
import com.github.ThomSipkens.protocols.SocketIOComponent
import com.github.ThomSipkens.system.variables.Variable
import io.socket.client.IO
import io.socket.client.Socket
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.milliseconds

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

// Created for the xCPS use case. It may thus contain code specifically for that use case.

fun startSocketIOClient(protocol : SocketIOComponent, session : Session, engine : Engine) {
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

        // Receiver end
        socket.on(protocol.inputEvent) { args ->
            val payload = args.firstOrNull() as? String ?: return@on
            Log.addToLog("[Client-Receive] - Received from Server: $payload", LogType.SOCKETIO)

            // Check that the format is varName:Value
            val received = payload.split(':', limit = 2)
            if (received.size == 2) {
                val variable = received[0]
                val valueReceived = received[1]

                scope.launch {
                    engine.mutex.withLock {
                        if (!session.state.isInEnvironment(variable)) {
                            Log.addToLog("[Client-receive] - Received a message with an unknown variable name ($variable). Update skipped.", LogType.SOCKETIO)
                            return@launch
                        }
                        // Obtain the current type of the variable
                        val currentType = session.state.getType(variable)

                        if (currentType == null) {
                            Log.addToLog("[Client-receive] - Received a message with an unknown variable name ($variable). Update skipped.", LogType.SOCKETIO)
                            return@launch
                        }
                        // Check mutability of the variable
                        val isMutable = session.state.isMutable(variable, protocol.name) ?: run {
                            Log.addToLog("[Client-receive] - Skipped update for unknown variable $variable or unknown protocol ${protocol.name}.", LogType.SOCKETIO)
                            return@launch
                        }
                        // Do not update if it is not mutable
                        if (!isMutable) {
                            return@launch
                        }

                        // Guess the correct value type and translate
                        val value = stringToAcceptableType(valueReceived, currentType)

                        // Execute the update
                        val result = session.state.setValue(variable, value, " ", true)
                        if (result == -1) {
                            Log.addToLog("[Client-Receive] - Could not update variable $variable. Update skipped.", LogType.SOCKETIO)
                        }
                        // Update the state view
                        engine.updateCurrentState(session.state, session.currentState)
                    }
                }


            } else {
                Log.addToLog("[Client-Receive] - Recevied a message in an incorrect format '$payload'. It should be 'varName:value'.", LogType.SOCKETIO)
            }
        }

        socket.connect()

        try {
            var environment = mapOf<String, Variable>()
            engine.mutex.withLock {
                environment = state.getEnvironment()
            }

            // Sender end
            // Launch a coroutine for each variable on this protocol with a delay of their cooldown
            for (variable in environment) {
                launch(Dispatchers.Default) {
                    while (isActive) {

                        if (!socket.connected()) {
                            delay(1000.milliseconds)
                            continue
                        }

                        var currentValue : Any? = null
                        var skip = false

                        engine.mutex.withLock {
                            // Check visibility
                            val isVisible = state.isVisible(variable.key, protocol.name)

                            if (isVisible == null) {
                                Log.addToLog(
                                    "[Client-Send] - Skipped update for unknown variable ${variable.key} or unknown protocol ${protocol.name}",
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
                        // Send update if visible
                        if (!skip) {
                            if (currentValue == null) {
                                Log.addToLog("[Client-Send] - Skipped update for variable ${variable.key} to protocol ${protocol.name}.", LogType.SOCKETIO)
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

        } catch (e: CancellationException) {
            throw e
        }catch (e: Exception) {
            Log.addToLog("[Client] - Critical Error : ${e.localizedMessage}", LogType.SOCKETIO)
        } finally {
            socket.disconnect()
            Log.addToLog("[Client] - Disconnected.", LogType.SOCKETIO)
        }
    }
}