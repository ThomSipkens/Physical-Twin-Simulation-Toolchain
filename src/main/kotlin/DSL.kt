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

class EmulatorSystem(val sharedInternalVars : MutableMap<String, Any>, val subSystems : List<SubSystem>) {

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
    private val subSystemBuilders = mutableListOf<SubSystemBuilder>()
    private val internalSharedVars = mutableMapOf<String, Any>()

    fun sharedVar(name : String, value : Any) {
        if (internalSharedVars.containsKey(name)) {
            println("[System] Internal shared variable: $name is defined multiple times. It will be overwritten.")
        }
        internalSharedVars[name] = value
    }

    fun sharedByteVar(name : String, value : Byte) {
        sharedVar(name, value)
    }

    fun sharedShortVar(name : String, value : Short) {
        sharedVar(name, value)
    }

    fun sharedIntVar(name : String, value : Int) {
        sharedVar(name, value)
    }

    fun sharedLongVar(name : String, value : Long) {
        sharedVar(name, value)
    }

    fun sharedFloatVar(name : String, value : Float) {

    }

    fun sharedDoubleVar(name : String, value : Double) {
        sharedVar(name, value)
    }

    fun sharedUByteVar(name : String, value : UByte) {
        sharedVar(name, value)
    }

    fun sharedUShortVar(name : String, value : UShort) {
        sharedVar(name, value)
    }

    fun sharedUIntVar(name : String, value : UInt) {
        sharedVar(name, value)
    }

    fun sharedULongVar(name : String, value : ULong) {
        sharedVar(name, value)
    }

    fun sharedBoolVar(name : String, value : Boolean) {
        sharedVar(name, value)
    }

    fun sharedCharVar(name : String, value : Char) {
        sharedVar(name, value)
    }

    fun sharedStringVar(name : String, value : String) {
        sharedVar(name, value)
    }

    fun subsystem(name : String, init : SubSystemBuilder.() -> Unit) {
        val subSystemBuilder = SubSystemBuilder(name)
        subSystemBuilder.init()
        subSystemBuilders.add(subSystemBuilder)
    }

    fun build() : EmulatorSystem {
        val subSystems : List<SubSystem> = subSystemBuilders.map { it.build() }
        return EmulatorSystem(internalSharedVars, subSystems)
    }
}

class SubSystemBuilder(val subSystemName : String) {
    private val rulesBuilder = RulesBuilder()
    private val internalVars = mutableMapOf<String, Any>()

    fun internalVar(name : String, value : Any) {
        if (internalVars.containsKey(name)) {
            println("[SubSystem $subSystemName] Internal Var: $name is defined multiple times. It will be overwritten.")
        }
        internalVars[name] = value
    }

    fun rules(init : RulesBuilder.() -> Unit) {
        rulesBuilder.init()
    }

    fun build() : SubSystem {
        return SubSystem(internalVars, rulesBuilder.build())
    }
}

class RulesBuilder() {
    private val rules = mutableListOf<SystemRule>()

    fun rule(init: RuleBuilder.() -> Unit) {
        val ruleBuilder = RuleBuilder()
        ruleBuilder.init()
        rules.add(ruleBuilder.build())
    }

    fun build() : List<SystemRule> {
        return rules.toList()
    }
}

class RuleBuilder() {
    private val actionsBuilder = ActionsBuilder()
    private val conditionBuilder = ConditionBuilder()

    fun condition(init: ConditionBuilder.() -> Unit) {
        conditionBuilder.init()
    }

    fun action(init: ActionsBuilder.() -> Unit) {
        actionsBuilder.init()
    }

    fun build() : SystemRule{
        return SystemRule(conditionBuilder.build(), RuleUpdate(actionsBuilder.build()))
    }
}

class ConditionBuilder() {
    private var ruleCondition : RuleCondition = DefaultRuleCondition()

    fun evaluate(condition: RuleCondition) {
        this.ruleCondition = condition
    }

    infix fun String.eq(target : Any) : RuleCondition {
        return EqualsRuleCondition(this, target)
    }

    infix fun RuleCondition.and(target: RuleCondition) : RuleCondition {
        return AndRuleCondition(this, target)
    }

    fun build() : RuleCondition {
        return ruleCondition
    }
}

interface RuleCondition {
    // Default condition should be true
    fun evaluate(state : State) : Boolean
}

class DefaultRuleCondition : RuleCondition {
    override fun evaluate(state : State) : Boolean {
        return true
    }
}

class EqualsRuleCondition(val varName : String, val targetValue : Any) : RuleCondition {
    override fun evaluate(state : State) : Boolean {
        val value = state.getValue(varName)

        if (value::class == targetValue::class) {
            return value == targetValue
        } else {
            //TODO Error, something went wrong
            return false
        }
    }
}

class AndRuleCondition(val inputCondition : RuleCondition, val targetCondition : RuleCondition) : RuleCondition {
    override fun evaluate(state : State) : Boolean {
        return inputCondition.evaluate(state) && targetCondition.evaluate(state)
    }
}

class RuleExpression() {
    // For updates
}

class RuleUpdate(val actions : MutableList<RuleExpression>) {
}

class SystemRule(val ruleCondition: RuleCondition, val ruleUpdate: RuleUpdate) {
}

class SubSystem(val internalVars : MutableMap<String, Any>, val rules : List<SystemRule>) {

}

class ActionsBuilder() {
    private val actions = mutableListOf<RuleExpression>()

    infix fun String.becomes(ruleExpression: RuleExpression) {

    }

    infix fun String.increases(ruleExpression: RuleExpression) {

    }

    infix fun String.decreases(ruleExpression: RuleExpression) {

    }

    fun build(): MutableList<RuleExpression> {
        return actions
    }
}

class State(val properties : EmulatorProperties, val system : EmulatorSystem) {

    fun getValue(varName : String) : Any {
        // TODO value lookup
        return true
    }
}

//TODO Make sure that variables can not be defined multiple times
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
        observeVar(name, value)
    }

    fun shortVar(name : String, value : Short) {
        observeVar(name, value)
    }

    fun intVar(name : String, value : Int) {
        observeVar(name, value)
    }

    fun longVar(name : String, value : Long) {
        observeVar(name, value)
    }

    fun floatVar(name : String, value : Float) {
        observeVar(name, value)
    }

    fun doubleVar(name : String, value : Double) {
        observeVar(name, value)
    }

    fun uByteVar(name : String, value : UByte) {
        observeVar(name, value)
    }

    fun uShortVar(name : String, value : UShort) {
        observeVar(name, value)
    }

    fun uIntVar(name: String, value: UInt) {
        observeVar(name, value)
    }

    fun uLongVar(name : String, value : ULong) {
        observeVar(name, value)
    }

    fun boolVar(name : String, value : Boolean) {
        observeVar(name, value)
    }

    fun charVar(name : String, value : Char) {
        observeVar(name, value)
    }

    fun stringVar(name : String, value : String) {
        observeVar(name, value)
    }
}

//TODO Make sure that variables can not be defined multiple times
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
        actuateVar(name, value)
    }

    fun shortVar(name : String, value : Short) {
        actuateVar(name, value)
    }

    fun intVar(name : String, value : Int) {
        actuateVar(name, value)
    }

    fun longVar(name : String, value : Long) {
        actuateVar(name, value)
    }

    fun floatVar(name : String, value : Float) {
        actuateVar(name, value)
    }

    fun doubleVar(name : String, value : Double) {
        actuateVar(name, value)
    }

    fun uByteVar(name : String, value : UByte) {
        actuateVar(name, value)
    }

    fun uShortVar(name : String, value : UShort) {
        actuateVar(name, value)
    }

    fun uIntVar(name: String, value: UInt) {
        actuateVar(name, value)
    }

    fun uLongVar(name : String, value : ULong) {
        actuateVar(name, value)
    }

    fun boolVar(name : String, value : Boolean) {
        actuateVar(name, value)
    }

    fun charVar(name : String, value : Char) {
        actuateVar(name, value)
    }

    fun stringVar(name : String, value : String) {
        actuateVar(name, value)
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

