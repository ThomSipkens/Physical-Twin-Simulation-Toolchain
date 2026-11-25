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
import kotlin.time.Duration.Companion.milliseconds

fun startMQTTClient(protocol: MQTTComponent, session : Session, engine : Engine) {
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
                engine.mutex.withLock {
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
                        engine.mutex.withLock {
                            val result = state.setValue(varName, stringToAcceptableType(msg, currentValue::class), " ", true)
                            if (result == -1) {
                                Log.addToLog("[Client-Receive] - Skipped update of variable $varName", LogType.MQTT)
                            }
                            engine.updateCurrentState(state, session.currentState)
                        }
                    }
                }
            }
        }.send()

        Log.addToLog("[Client-Receive] - Subscribed to $TOPIC/in/+", LogType.MQTT)

        var environment = mapOf<String, Variable>()
        engine.mutex.withLock {
            environment = state.getEnvironment()
        }

        for (variable in environment) {

            launch(Dispatchers.Default) {
                delay(variable.value.cooldown.milliseconds)

                while(isActive) {
                    var currentValue : Any? = null
                    var skip = false

                    engine.mutex.withLock {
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