package com.github.ThomSipkens.engine.protocols

import com.github.ThomSipkens.engine.Engine
import com.github.ThomSipkens.engine.log.Log
import com.github.ThomSipkens.engine.log.LogType
import com.github.ThomSipkens.engine.session.Session
import com.github.ThomSipkens.engine.util.stringToAcceptableType
import com.github.ThomSipkens.protocols.OPCUAComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock

import org.eclipse.milo.opcua.sdk.client.OpcUaClient
import org.eclipse.milo.opcua.sdk.client.subscriptions.OpcUaMonitoredItem
import org.eclipse.milo.opcua.sdk.client.subscriptions.OpcUaSubscription
import org.eclipse.milo.opcua.stack.core.types.builtin.DataValue
import org.eclipse.milo.opcua.stack.core.types.builtin.NodeId
import org.eclipse.milo.opcua.stack.core.types.builtin.Variant
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.milliseconds

fun startOPCUAClient(protocol : OPCUAComponent, session : Session, engine : Engine) {
    val scope = CoroutineScope(Dispatchers.IO + session.job)
    scope.launch {
        val state = session.state
        var client: OpcUaClient? = null

        try {
            val inputNodeId = NodeId.parse(protocol.inputNode)
            val outputNodeId = NodeId.parse(protocol.outputNode)

            client = OpcUaClient.create(protocol.url)
            client.connect()
            Log.addToLog("[Client] - Connected successfully to ${protocol.url}.", LogType.OPCUA)

            val subscription = OpcUaSubscription(client, 100.0)
            subscription.create()

            val monitoredItem = OpcUaMonitoredItem.newDataItem(inputNodeId)
            monitoredItem.setDataValueListener { _, dataValue ->
                val payload = dataValue.value.value as? String ?: return@setDataValueListener
                Log.addToLog("[Client-Receive] - Received from Server: $payload", LogType.OPCUA)

                val received = payload.split(':', limit = 2)
                if (received.size != 2) {
                    Log.addToLog(
                        "[Client-Receive] - Received a message in an incorrect format '$payload'. It should be 'varName:value'.",
                        LogType.OPCUA
                    )
                    return@setDataValueListener
                }

                val variable = received[0]
                val valueReceived = received[1]

                scope.launch {
                    engine.mutex.withLock {
                        val currentType = state.getType(variable)
                        if (currentType == null) {
                            Log.addToLog(
                                "[Client-Receive] - Received a message with an unknown variable name ($variable). Update skipped.",
                                LogType.OPCUA
                            )
                            return@launch
                        }

                        val isMutable = state.isMutable(variable, protocol.name) ?: run {
                            Log.addToLog(
                                "[Client-Receive] - Skipped update for unknown variable $variable or unknown protocol ${protocol.name}.",
                                LogType.OPCUA
                            )
                            return@launch
                        }
                        if (!isMutable) return@launch

                        val value = stringToAcceptableType(valueReceived, currentType)
                        val result = state.setValue(variable, value, " ", true)
                        if (result == -1) {
                            Log.addToLog(
                                "[Client-Receive] - Could not update variable $variable. Update skipped.",
                                LogType.OPCUA
                            )
                        }
                        engine.updateCurrentState(state, session.currentState)
                    }
                }
            }

            subscription.addMonitoredItem(monitoredItem)
            subscription.synchronizeMonitoredItems()

            val environment = engine.mutex.withLock { state.getEnvironment() }

            for ((key, variable) in environment) {
                launch(Dispatchers.IO) {
                    while (isActive) {
                        var currentValue: Any? = null
                        var skip = false

                        engine.mutex.withLock {
                            val isVisible = state.isVisible(key, protocol.name)
                            if (isVisible == null) {
                                Log.addToLog(
                                    "[Client-Send] - Skipped update for unknown variable $key or unknown protocol ${protocol.name}.",
                                    LogType.OPCUA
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
                                    LogType.OPCUA
                                )
                            } else {
                                val payload = "$key:$currentValue"
                                try {
                                    val statuses = client.writeValues(
                                        listOf(outputNodeId),
                                        listOf(DataValue.valueOnly(Variant(payload)))
                                    )
                                    val status = statuses.firstOrNull()
                                    if (status != null && status.isGood) {
                                        Log.addToLog("[Client-Send] - Sent on ${protocol.url} : $payload", LogType.OPCUA)
                                    } else {
                                        Log.addToLog(
                                            "[Client-Send] - Failed to write '$payload' to ${protocol.outputNode}: $status",
                                            LogType.OPCUA
                                        )
                                    }
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    Log.addToLog(
                                        "[Client-Send] - Error writing '$payload' to ${protocol.url}: ${e.localizedMessage}",
                                        LogType.OPCUA
                                    )
                                }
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
            Log.addToLog("[Client] - Critical Error : ${e.localizedMessage}", LogType.OPCUA)
        } finally {
            try {
                client?.disconnect()
            } catch (_: Exception) {    
            }
            Log.addToLog("[Client] - Disconnected.", LogType.OPCUA)
        }
    }
}
