package com.github.thomSipkens

import com.hivemq.client.mqtt.mqtt3.Mqtt3Client
import com.hivemq.client.mqtt.mqtt3.message.publish.Mqtt3Publish
import io.ktor.server.application.install
import java.nio.charset.StandardCharsets
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit


import io.ktor.server.engine.*
import io.ktor.server.cio.CIO as ServerCIO
import io.ktor.server.routing.*
import io.ktor.server.websocket.webSocket
import io.ktor.server.websocket.WebSockets as ServerWebSockets

import io.ktor.client.plugins.websocket.WebSockets as ClientWebSockets
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO as ClientCIO
import io.ktor.client.plugins.websocket.webSocket as clientWebSocket

import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.consumeEach
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

import io.ktor.server.websocket.DefaultWebSocketServerSession
import java.util.Collections
import kotlin.collections.mutableListOf

class DTEmulator(val properties : EmulatorProperties, val protocol : EmulatorProtocol, val system : EmulatorSystem) {

    fun start() = runBlocking {
        val TOPIC = "sipkens/dsl/test"
        val observables = properties.observables.observablesList
        val actuators = properties.actuators.actuatorList

        println("Observables: $observables")
        println("Actuators: $actuators")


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
    }
}

val connectedClients: MutableSet<DefaultWebSocketServerSession> = Collections.synchronizedSet(LinkedHashSet())

fun startWebsocketServer(port: Int) {
    embeddedServer(ServerCIO, port = port) {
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

suspend fun startWebsocketClient(url: String, cooldown: Long) {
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

class EmulatorProperties(val observables : Observables, val actuators: Actuators)

class EmulatorProtocol(val protocol : Protocol) {

}

class EmulatorSystem() {

}

fun emulator(init : EmulatorBuilder.() -> Unit) : DTEmulator {
    val emulatorBuilder = EmulatorBuilder()
    emulatorBuilder.init()
    return emulatorBuilder.build()
}

class EmulatorBuilder() {
    private val propertiesBuilder = PropertiesBuilder()
    private val protocolBuilder = ProtocolBuilder()
    private val systemBuilder = SystemBuilder()

    fun properties(init : PropertiesBuilder.() -> Unit)  {
        propertiesBuilder.init()
    }

    fun protocol(init : ProtocolBuilder.() -> Unit) {
        protocolBuilder.init()
    }

    fun system(init : SystemBuilder.() -> Unit) {
        systemBuilder.init()
    }

    fun build() : DTEmulator {
        return DTEmulator(propertiesBuilder.build(), protocolBuilder.build(), systemBuilder.build())
    }
}

class PropertiesBuilder() {

    private val observables = Observables()
    private val actuators = Actuators()

    fun observe(init : Observables.() -> Unit){
        observables.init()
    }

    fun actuate(init : Actuators.() -> Unit) {
        actuators.init()
    }

    fun build() : EmulatorProperties {
        return EmulatorProperties(observables, actuators)
    }
}

class ProtocolBuilder() {
    private val mqttBuilder = MQTTBuilder()
    private val webSocketBuilder = WebSocketBuilder()
    private var protocolType = ProtocolType.MQTT

    fun MQTT(init : MQTTBuilder.() -> Unit) {
        mqttBuilder.init()
        protocolType = ProtocolType.MQTT
    }

    fun websocket(init : WebSocketBuilder.() -> Unit) {
        webSocketBuilder.init()
        protocolType = ProtocolType.WEBSOCKET
    }

    fun build() : EmulatorProtocol {
        return when (protocolType) {
            ProtocolType.MQTT -> EmulatorProtocol(mqttBuilder.build())
            ProtocolType.WEBSOCKET -> EmulatorProtocol(webSocketBuilder.build())
        }
    }
}

class SystemBuilder() {
    private val moduleBuilder = ModuleBuilder()

    fun module(init : ModuleBuilder.() -> Unit) {
        moduleBuilder.init()
    }

    fun build() : EmulatorSystem {
        return EmulatorSystem()
    }
}

class ModuleBuilder() {

}

class Observables() {
    internal val observablesList = mutableListOf<DTProperty>()

    /**
     * Defines a system variable that can only be observed by external connections.
     * The type is inferred: use type-specific functions if this may cause issues.
     */
    fun observeVar(name : String, value : Any) {
        observablesList.add(DTProperty(name, value, true))
    }

    fun byteVar(name : String, value : Byte) {
        observablesList.add(DTProperty(name, value, true))
    }

    fun shortVar(name : String, value : Short) {
        observablesList.add(DTProperty(name, value, true))
    }

    fun intVar(name : String, value : Int) {
        observablesList.add(DTProperty(name, value, true))
    }

    fun longVar(name : String, value : Long) {
        observablesList.add(DTProperty(name, value, true))
    }

    fun floatVar(name : String, value : Float) {
        observablesList.add(DTProperty(name, value, true))
    }

    fun doubleVar(name : String, value : Double) {
        observablesList.add(DTProperty(name, value, true))
    }

    fun uByteVar(name : String, value : UByte) {
        observablesList.add(DTProperty(name, value, true))
    }

    fun uShortVar(name : String, value : UShort) {
        observablesList.add(DTProperty(name, value, true))
    }

    fun uIntVar(name: String, value: UInt) {
        observablesList.add(DTProperty(name, value, true))
    }

    fun uLongVar(name : String, value : ULong) {
        observablesList.add(DTProperty(name, value, true))
    }

    fun boolVar(name : String, value : Boolean) {
        observablesList.add(DTProperty(name, value, true))
    }

    fun charVar(name : String, value : Char) {
        observablesList.add(DTProperty(name, value, true))
    }

    fun stringVar(name : String, value : String) {
        observablesList.add(DTProperty(name, value, true))
    }
}

class Actuators() {
    internal val actuatorList = mutableListOf<DTProperty>()

    /**
     * Defines a system variable that can be observed and mutated by external connections.
     * The type is inferred: use type-specific functions if this may cause issues.
     */
    fun actuateVar(name : String, value : Any) {
        actuatorList.add(DTProperty(name, value, false))
    }

    fun byteVar(name : String, value : Byte) {
        actuatorList.add(DTProperty(name, value, false))
    }

    fun shortVar(name : String, value : Short) {
        actuatorList.add(DTProperty(name, value, false))
    }

    fun intVar(name : String, value : Int) {
        actuatorList.add(DTProperty(name, value, false))
    }

    fun longVar(name : String, value : Long) {
        actuatorList.add(DTProperty(name, value, false))
    }

    fun floatVar(name : String, value : Float) {
        actuatorList.add(DTProperty(name, value, false))
    }

    fun doubleVar(name : String, value : Double) {
        actuatorList.add(DTProperty(name, value, false))
    }

    fun uByteVar(name : String, value : UByte) {
        actuatorList.add(DTProperty(name, value, false))
    }

    fun uShortVar(name : String, value : UShort) {
        actuatorList.add(DTProperty(name, value, false))
    }

    fun uIntVar(name: String, value: UInt) {
        actuatorList.add(DTProperty(name, value, false))
    }

    fun uLongVar(name : String, value : ULong) {
        actuatorList.add(DTProperty(name, value, false))
    }

    fun boolVar(name : String, value : Boolean) {
        actuatorList.add(DTProperty(name, value, false))
    }

    fun charVar(name : String, value : Char) {
        actuatorList.add(DTProperty(name, value, false))
    }

    fun stringVar(name : String, value : String) {
        actuatorList.add(DTProperty(name, value, false))
    }
}

data class DTProperty(val name : String, var value : Any, val observable : Boolean)

class MQTTBuilder() {
    private val brokerBuilder = BrokerBuilder()
    private val payloadBuilder = PayloadBuilder()

    fun broker(init : BrokerBuilder.() -> Unit) {
        brokerBuilder.init()
    }

    fun payload(init: PayloadBuilder.() -> Unit) {
        payloadBuilder.init()
    }

    fun build() : MQTTProtocol {
        return MQTTProtocol(brokerBuilder.build(), payloadBuilder.build())
    }
}

open class Protocol(val type : ProtocolType) {

}

class MQTTProtocol(val broker : Broker, val payload : Payload) : Protocol(ProtocolType.MQTT) {

}

class WebSocketProtocol(val url : String, val port : Int, val cooldown: Long) : Protocol(ProtocolType.WEBSOCKET)

class WebSocketBuilder() {
    var url : String = "ws://localhost:8080/test"
    var port : Int = 8080
    var cooldown : Long = 5000L

    fun local(appendix : String, customPort : Int) {
        url = "ws://localhost:$customPort/$appendix"
        port = customPort
    }

    fun custom(customUrl : String, customPort : Int) {
        if (":$customPort" in customUrl) {
            url = customUrl
            port = customPort
        } else {
            println("$customPort does not match with $customUrl - Using default local server (ws://localhost:8080/test)")
        }
    }

    fun cooldown(cooldown : Long) {
        this.cooldown = cooldown
    }

    fun build() : WebSocketProtocol {
        return WebSocketProtocol(url, port, cooldown)
    }
}

enum class ProtocolType {
    MQTT, WEBSOCKET
}

class BrokerBuilder {
    var host : String = "broker.hivemq.com"
    var port : Int = 1883

    fun local() {
        host = "broker.hivemq.com"
        port = 1883
    }

    fun custom(host : String, port : Int) = apply { this.host = host; this.port = port }

    fun build() : Broker {
        return Broker(host, port)
    }
}

data class Broker(val host : String, val port : Int)

class PayloadBuilder() {
    var type : PayloadType = PayloadType.PLAINTEXT
    var cooldown : Long = 5000

    fun cooldown(cooldown : Long) = apply { this.cooldown = cooldown }

    fun plaintext() {
        type = PayloadType.PLAINTEXT
    }

    fun singleJSON() {
        type = PayloadType.SINGLEJSON
    }

    fun sharedJSON() {
        type = PayloadType.SHAREDJSON
    }

    fun build() : Payload {
        return Payload(type, cooldown)
    }
}

data class Payload(val type : PayloadType, val cooldown : Long)

enum class PayloadType {
    PLAINTEXT, SINGLEJSON, SHAREDJSON
}

