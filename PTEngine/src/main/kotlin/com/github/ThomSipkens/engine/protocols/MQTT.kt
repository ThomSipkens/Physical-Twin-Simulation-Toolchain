package com.github.ThomSipkens.engine.protocols

import com.github.ThomSipkens.engine.Engine
import com.github.ThomSipkens.engine.log.Log
import com.github.ThomSipkens.engine.log.LogType
import com.github.ThomSipkens.engine.session.Session
import com.github.ThomSipkens.engine.util.stringToAcceptableType
import com.github.ThomSipkens.protocols.MQTTComponent
import com.github.ThomSipkens.system.variables.Variable
import com.hivemq.client.mqtt.mqtt3.Mqtt3Client
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock
import java.nio.charset.StandardCharsets
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.milliseconds

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

fun startMQTTClient(protocol: MQTTComponent, session: Session, engine: Engine) {
    val scope = CoroutineScope(Dispatchers.IO + session.job)

    scope.launch {
        val state = session.state
        val client = Mqtt3Client.builder()
            .identifier("simulator-${java.util.UUID.randomUUID()}")
            .serverHost(protocol.host)
            .serverPort(protocol.port)
            .automaticReconnectWithDefaultConfig()
            .buildAsync()

        try {
            client.connect().join()
            Log.addToLog("[Client] - Connected successfully to ${protocol.host}:${protocol.port}.", LogType.MQTT)

            val topic = protocol.topic

            // Receiver end
            client.subscribeWith()
                .topicFilter("$topic/in/+")
                .callback { publish ->
                    // Obtain variable based on topic
                    val detailedTopic = publish.topic.toString()
                    val varName = detailedTopic.substringAfterLast('/')
                    val msg = String(publish.payloadAsBytes, StandardCharsets.UTF_8)
                    Log.addToLog("[Client-Receive] - Received on $detailedTopic: $msg", LogType.MQTT)

                    scope.launch(Dispatchers.Default) {
                        // Use mutex when accessing state
                        engine.mutex.withLock {
                            // Obtain type of variable that is received
                            val currentType = state.getType(varName) ?: run {
                                Log.addToLog("[Client-Receive] - Skipped unknown variable $varName.", LogType.MQTT)
                                return@withLock
                            }
                            // Check if the variable is mutable
                            val isMutable = state.isMutable(varName, protocol.name) ?: run {
                                Log.addToLog(
                                    "[Client-Receive] - Skipped update for unknown variable $varName or unknown protocol ${protocol.name}.",
                                    LogType.MQTT
                                )
                                return@withLock
                            }
                            // Do not update if not mutable
                            if (!isMutable) return@withLock

                            // Guess the correct value type and translate
                            val value = stringToAcceptableType(msg, currentType)
                            // Update the variable
                            val result = state.setValue(varName, value, " ", true)
                            if (result == -1) {
                                Log.addToLog("[Client-Receive] - Could not update variable $varName. Update skipped.", LogType.MQTT)
                            }
                            // Update the state view
                            engine.updateCurrentState(state, session.currentState)
                        }
                    }
                }
                .send()
                .join()

            Log.addToLog("[Client-Receive] - Subscribed to $topic/in/+", LogType.MQTT)

            val environment = engine.mutex.withLock { state.getEnvironment() }

            // Sender end
            // Launch a coroutine for each variable on this protocol with a delay of their cooldown
            for ((key, variable) in environment) {
                launch(Dispatchers.Default) {
                    delay(variable.cooldown.milliseconds)

                    // Keep going until shut down
                    while (isActive) {
                        if (!client.state.isConnected) {
                            delay(1000.milliseconds)
                            continue
                        }

                        var currentValue: Any? = null
                        var skip = false

                        // Check if the variable is visible.
                        engine.mutex.withLock {
                            val isVisible = state.isVisible(key, protocol.name)
                            if (isVisible == null) {
                                Log.addToLog(
                                    "[Client-Send] - Skipped update for unknown variable $key or unknown protocol ${protocol.name}.",
                                    LogType.MQTT
                                )
                                skip = true
                            } else if (isVisible) {
                                currentValue = state.getValue(key, " ", true)
                            } else {
                                skip = true
                            }
                        }

                        // Send the variable if it is visible
                        if (!skip) {
                            if (currentValue == null) {
                                Log.addToLog(
                                    "[Client-Send] - Skipped update for variable $key to protocol ${protocol.name}.",
                                    LogType.MQTT
                                )
                            } else {
                                val outTopic = "$topic/out/$key"
                                client.publishWith()
                                    .topic(outTopic)
                                    .payload(currentValue.toString().toByteArray(StandardCharsets.UTF_8))
                                    .send()
                                Log.addToLog("[Client-Send] - Sent on $outTopic: $currentValue", LogType.MQTT)
                            }
                        }

                        delay(variable.cooldown.milliseconds)
                    }
                }
            }

            kotlinx.coroutines.awaitCancellation()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.addToLog("[Client] - Critical Error : ${e.localizedMessage}", LogType.MQTT)
        } finally {
            try {
                if (client.state.isConnectedOrReconnect) {
                    client.disconnect().join()
                }
            } catch (_: Exception) {
            }
            Log.addToLog("[Client] - Disconnected.", LogType.MQTT)
        }
    }
}