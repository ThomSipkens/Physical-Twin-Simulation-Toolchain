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

            client.subscribeWith()
                .topicFilter("$topic/in/+")
                .callback { publish ->
                    val detailedTopic = publish.topic.toString()
                    val varName = detailedTopic.substringAfterLast('/')
                    val msg = String(publish.payloadAsBytes, StandardCharsets.UTF_8)
                    Log.addToLog("[Client-Receive] - Received on $detailedTopic: $msg", LogType.MQTT)

                    scope.launch(Dispatchers.Default) {
                        engine.mutex.withLock {
                            val currentType = state.getType(varName) ?: run {
                                Log.addToLog("[Client-Receive] - Skipped unknown variable $varName.", LogType.MQTT)
                                return@withLock
                            }

                            val isMutable = state.isMutable(varName, protocol.name) ?: run {
                                Log.addToLog(
                                    "[Client-Receive] - Skipped update for unknown variable $varName or unknown protocol ${protocol.name}.",
                                    LogType.MQTT
                                )
                                return@withLock
                            }
                            if (!isMutable) return@withLock

                            val value = stringToAcceptableType(msg, currentType)
                            val result = state.setValue(varName, value, " ", true)
                            if (result == -1) {
                                Log.addToLog("[Client-Receive] - Could not update variable $varName. Update skipped.", LogType.MQTT)
                            }
                            engine.updateCurrentState(state, session.currentState)
                        }
                    }
                }
                .send()
                .join()

            Log.addToLog("[Client-Receive] - Subscribed to $topic/in/+", LogType.MQTT)

            val environment = engine.mutex.withLock { state.getEnvironment() }

            for ((key, variable) in environment) {
                launch(Dispatchers.Default) {
                    delay(variable.cooldown.milliseconds)

                    while (isActive) {
                        if (!client.state.isConnected) {
                            delay(1000.milliseconds)
                            continue
                        }

                        var currentValue: Any? = null
                        var skip = false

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
                // Ignore disconnect errors during shutdown
            }
            Log.addToLog("[Client] - Disconnected.", LogType.MQTT)
        }
    }
}