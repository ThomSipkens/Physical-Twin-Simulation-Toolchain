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
                engine.updateCurrentState(session.state, session.currentState)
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