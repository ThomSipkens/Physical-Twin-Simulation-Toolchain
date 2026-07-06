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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.isActive
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.Collections
import kotlin.collections.mutableListOf
import kotlin.math.abs
import kotlin.random.Random
import kotlin.reflect.KClass
import kotlin.reflect.full.isSubclassOf
import kotlin.system.exitProcess
import kotlin.time.Duration.Companion.milliseconds

const val ORANGE = "\u001b[38;2;255;165;0m"
const val RED = "\u001B[31m"
const val ENDCOLOR = "\u001b[0m"

const val MAX_DOUBLE_PRECISION = 2e53
const val MAX_FLOAT_PRECISION = 2e24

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

class EmulatorSystem(val sharedInternalVars : MutableList<SystemProperty>, val subSystems : List<SubSystem>, val cooldown : Long) {

}

class EmulatorSettings(val settings: Settings)

fun emulator(init : EmulatorBuilder.() -> Unit) : DTEmulator {
    val emulatorBuilder = EmulatorBuilder()
    emulatorBuilder.init()
    return emulatorBuilder.build()
}

class EmulatorBuilder() {
    private val propertiesBuilder = PropertiesBuilder()
    private val protocolBuilder = ProtocolBuilder()
    private val systemBuilder = SystemBuilder()
    private val settingsBuilder = SettingsBuilder()

    fun properties(init : PropertiesBuilder.() -> Unit)  {
        propertiesBuilder.init()
    }

    fun protocol(init : ProtocolBuilder.() -> Unit) {
        protocolBuilder.init()
    }

    fun system(init : SystemBuilder.() -> Unit) {
        systemBuilder.init()
    }

    fun settings(init : SettingsBuilder.() -> Unit) {
        settingsBuilder.init()
    }

    fun build() : DTEmulator {
        return DTEmulator(propertiesBuilder.build(), protocolBuilder.build(), systemBuilder.build(), settingsBuilder.build())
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
    private val internalSharedVars = mutableListOf<SystemProperty>()
    private var cooldown : Long = 5000L

    fun isDefined(varName : String) : Boolean {
        for (property in internalSharedVars) {
            if (property.getName() == varName) return true
        }
        return false
    }

    fun cooldown(cooldown : Long) {
        this.cooldown = cooldown
    }

    fun sharedVar(name : String, value : Any) {
        if (isDefined(name)) {
            throw Exception("[System] - Error - Could not register internal shared variable $name. This variable has a duplicate definition within its scope.")
        }
        internalSharedVars.add(SystemProperty(name, value))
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
        sharedVar(name, value)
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
        val foundNames = mutableListOf<String>()
        for (subsys in subSystemBuilders) {
            if (foundNames.contains(subsys.subSystemName)) {
                throw Exception("[system] - Error - Could not register Subsystem ${subsys.subSystemName}. A duplicate subsystem name was detected.")
            }
            foundNames.add(subsys.subSystemName)
        }

        val subSystems : List<SubSystem> = subSystemBuilders.map { it.build() }
        return EmulatorSystem(internalSharedVars, subSystems, cooldown)
    }
}

class SubSystemBuilder(val subSystemName : String) {
    private val rulesBuilder = RulesBuilder(subSystemName)
    private val internalVars = mutableListOf<SubsystemProperty>()

    fun isDefined(varName : String) : Boolean {
        for (property in internalVars) {
            if (property.getName() == varName) return true
        }
        return false
    }

    fun internalVar(name : String, value : Any) {
        if (isDefined(name)) {
            throw Exception("[System] - Error - Could not register internal subsystem variable $name. This variable has a duplicate definition within its scope.")
        }
        internalVars.add(SubsystemProperty(name, value, subSystemName))
    }

    fun internalByteVar(name : String, value : Byte) {
        internalVar(name, value)
    }

    fun internalShortVar(name : String, value : Short) {
        internalVar(name, value)
    }

    fun internalIntVar(name : String, value : Int) {
        internalVar(name, value)
    }

    fun internalLongVar(name : String, value : Long) {
        internalVar(name, value)
    }

    fun internalFloatVar(name : String, value : Float) {
        internalVar(name, value)
    }

    fun internalDoubleVar(name : String, value : Double) {
        internalVar(name, value)
    }

    fun internalUByteVar(name : String, value : UByte) {
        internalVar(name, value)
    }

    fun internalUShortVar(name : String, value : UShort) {
        internalVar(name, value)
    }

    fun internalUIntVar(name : String, value : UInt) {
        internalVar(name, value)
    }

    fun internalULongVar(name : String, value : ULong) {
        internalVar(name, value)
    }

    fun internalBoolVar(name : String, value : Boolean) {
        internalVar(name, value)
    }

    fun internalCharVar(name : String, value : Char) {
        internalVar(name, value)
    }

    fun internalStringVar(name : String, value : String) {
        internalVar(name, value)
    }

    fun rules(init : RulesBuilder.() -> Unit) {
        rulesBuilder.init()
    }

    fun build() : SubSystem {
        return SubSystem(subSystemName,internalVars, rulesBuilder.build())
    }
}

class RulesBuilder(val subsystemName : String) {
    private val rules = mutableListOf<SystemRule>()

    fun rule(init: RuleBuilder.() -> Unit) {
        val ruleBuilder = RuleBuilder(subsystemName)
        ruleBuilder.init()
        rules.add(ruleBuilder.build())
    }

    fun build() : List<SystemRule> {
        return rules.toList()
    }
}

class RuleBuilder(val subsystemName : String) {
    private val actionsBuilder = ActionsBuilder(subsystemName)
    private val conditionBuilder = ConditionBuilder(subsystemName)

    fun condition(init: ConditionBuilder.() -> Unit) {
        conditionBuilder.init()
    }

    fun action(init: ActionsBuilder.() -> Unit) {
        actionsBuilder.init()
    }

    fun v(v : String) : Variable {
        return Variable(v)
    }

    // Variables + Basic Types
    // Boolean is only relevant for String + Boolean
    operator fun Variable.plus(inc : Number) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "+", subsystemName)
    operator fun Variable.plus(inc : UByte) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "+", subsystemName)
    operator fun Variable.plus(inc : UShort) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "+", subsystemName)
    operator fun Variable.plus(inc : UInt) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "+", subsystemName)
    operator fun Variable.plus(inc : ULong) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "+", subsystemName)
    operator fun Variable.plus(inc : String) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "+", subsystemName)
    operator fun Variable.plus(inc : Char) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "+", subsystemName)
    operator fun Variable.plus(inc : Boolean) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "+", subsystemName)
    operator fun Number.plus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "+", subsystemName)
    operator fun UByte.plus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "+", subsystemName)
    operator fun UShort.plus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "+", subsystemName)
    operator fun UInt.plus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "+", subsystemName)
    operator fun ULong.plus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "+", subsystemName)
    operator fun String.plus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "+", subsystemName)
    operator fun Char.plus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "+", subsystemName)
    operator fun Boolean.plus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "+", subsystemName)

    // Variables - Basic Types
    operator fun Variable.minus(inc : Number) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "-", subsystemName)
    operator fun Variable.minus(inc : UByte) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "-", subsystemName)
    operator fun Variable.minus(inc : UShort) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "-", subsystemName)
    operator fun Variable.minus(inc : UInt) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "-", subsystemName)
    operator fun Variable.minus(inc : ULong) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "-", subsystemName)
    operator fun Variable.minus(inc : String) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "-", subsystemName)
    operator fun Variable.minus(inc : Char) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "-", subsystemName)
    operator fun Number.minus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "-", subsystemName)
    operator fun UByte.minus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "-", subsystemName)
    operator fun UShort.minus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "-", subsystemName)
    operator fun UInt.minus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "-", subsystemName)
    operator fun ULong.minus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "-", subsystemName)
    operator fun String.minus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "-", subsystemName)
    operator fun Char.minus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "-", subsystemName)

    // Variable * Basic Types (Strings and Chars do not support this)
    operator fun Variable.times(inc : Number) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "*", subsystemName)
    operator fun Variable.times(inc : UByte) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "*", subsystemName)
    operator fun Variable.times(inc : UShort) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "*", subsystemName)
    operator fun Variable.times(inc : UInt) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "*", subsystemName)
    operator fun Variable.times(inc : ULong) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "*", subsystemName)
    operator fun Number.times(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "*", subsystemName)
    operator fun UByte.times(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "*", subsystemName)
    operator fun UShort.times(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "*", subsystemName)
    operator fun UInt.times(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "*", subsystemName)
    operator fun ULong.times(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "*", subsystemName)

    // Variable / Basic Types (Strings and Chars do not support this)
    operator fun Variable.div(inc : Number) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "/", subsystemName)
    operator fun Variable.div(inc : UByte) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "/", subsystemName)
    operator fun Variable.div(inc : UShort) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "/", subsystemName)
    operator fun Variable.div(inc : UInt) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "/", subsystemName)
    operator fun Variable.div(inc : ULong) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "/", subsystemName)
    operator fun Number.div(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "/", subsystemName)
    operator fun UByte.div(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "/", subsystemName)
    operator fun UShort.div(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "/", subsystemName)
    operator fun UInt.div(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "/", subsystemName)
    operator fun ULong.div(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "/", subsystemName)

    // RuleExpression + Basic Types
    // Boolean is only relevant for String + Boolean
    operator fun RuleExpression.plus(inc : Number) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "+")
    operator fun RuleExpression.plus(inc : UByte) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "+")
    operator fun RuleExpression.plus(inc : UShort) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "+")
    operator fun RuleExpression.plus(inc : UInt) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "+")
    operator fun RuleExpression.plus(inc : ULong) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "+")
    operator fun RuleExpression.plus(inc : String) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "+")
    operator fun RuleExpression.plus(inc : Char) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "+")
    operator fun RuleExpression.plus(inc : Boolean) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "+")
    operator fun Number.plus(expr: RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "+")
    operator fun UByte.plus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "+")
    operator fun UShort.plus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "+")
    operator fun UInt.plus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "+")
    operator fun ULong.plus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "+")
    operator fun String.plus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "+")
    operator fun Char.plus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "+")
    operator fun Boolean.plus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "+")

    // RuleExpression - Basic Types
    operator fun RuleExpression.minus(inc : Number) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "-")
    operator fun RuleExpression.minus(inc : UByte) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "-")
    operator fun RuleExpression.minus(inc : UShort) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "-")
    operator fun RuleExpression.minus(inc : UInt) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "-")
    operator fun RuleExpression.minus(inc : ULong) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "-")
    operator fun RuleExpression.minus(inc : String) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "-")
    operator fun RuleExpression.minus(inc : Char) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "-")
    operator fun Number.minus(expr: RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "-")
    operator fun UByte.minus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "-")
    operator fun UShort.minus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "-")
    operator fun UInt.minus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "-")
    operator fun ULong.minus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "-")
    operator fun String.minus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "-")
    operator fun Char.minus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "-")

    // RuleExpression * Basic Types (Strings and Chars do not support this)
    operator fun RuleExpression.times(inc : Number) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "*")
    operator fun RuleExpression.times(inc : UByte) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "*")
    operator fun RuleExpression.times(inc : UShort) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "*")
    operator fun RuleExpression.times(inc : UInt) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "*")
    operator fun RuleExpression.times(inc : ULong) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "*")
    operator fun Number.times(expr: RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "*")
    operator fun UByte.times(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "*")
    operator fun UShort.times(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "*")
    operator fun UInt.times(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "*")
    operator fun ULong.times(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "*")

    // RuleExpression / Basic Types (Strings and Chars do not support this)
    operator fun RuleExpression.div(inc : Number) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "/")
    operator fun RuleExpression.div(inc : UByte) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "/")
    operator fun RuleExpression.div(inc : UShort) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "/")
    operator fun RuleExpression.div(inc : UInt) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "/")
    operator fun RuleExpression.div(inc : ULong) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "/")
    operator fun Number.div(expr: RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "/")
    operator fun UByte.div(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "/")
    operator fun UShort.div(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "/")
    operator fun UInt.div(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "/")
    operator fun ULong.div(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "/")


    // Variables + Variables
    operator fun Variable.plus(v : Variable) : VariableVariableRuleExpression = VariableVariableRuleExpression(this.name, v.name, "+", subsystemName)

    // Variables - Variables
    operator fun Variable.minus(v : Variable) : VariableVariableRuleExpression = VariableVariableRuleExpression(this.name, v.name, "-", subsystemName)

    // Variables * Variables
    operator fun Variable.times(v : Variable) : VariableVariableRuleExpression = VariableVariableRuleExpression(this.name, v.name, "*", subsystemName)

    // Variables / Variables
    operator fun Variable.div(v : Variable) : VariableVariableRuleExpression = VariableVariableRuleExpression(this.name, v.name, "/", subsystemName)

    // Variables + RuleExpression
    operator fun Variable.plus(expr : RuleExpression) : VariableRuleExpressionRuleExpression = VariableRuleExpressionRuleExpression(this.name, expr, "+", subsystemName)
    operator fun RuleExpression.plus(v : Variable) : VariableRuleExpressionRuleExpression = VariableRuleExpressionRuleExpression(v.name, this, "+", subsystemName)

    // Variables - RuleExpression
    operator fun Variable.minus(expr : RuleExpression) : VariableRuleExpressionRuleExpression = VariableRuleExpressionRuleExpression(this.name, expr, "-", subsystemName)
    operator fun RuleExpression.minus(v : Variable) : VariableRuleExpressionRuleExpression = VariableRuleExpressionRuleExpression(v.name, this, "-", subsystemName)

    // Variables * RuleExpression
    operator fun Variable.times(expr : RuleExpression) : VariableRuleExpressionRuleExpression = VariableRuleExpressionRuleExpression(this.name, expr, "*", subsystemName)
    operator fun RuleExpression.times(v : Variable) : VariableRuleExpressionRuleExpression = VariableRuleExpressionRuleExpression(v.name, this, "*", subsystemName)

    // Variables / RuleExpression
    operator fun Variable.div(expr : RuleExpression) : VariableRuleExpressionRuleExpression = VariableRuleExpressionRuleExpression(this.name, expr, "/", subsystemName)
    operator fun RuleExpression.div(v : Variable) : VariableRuleExpressionRuleExpression = VariableRuleExpressionRuleExpression(v.name, this, "/", subsystemName)

    // RuleExpression + RuleExpression
    operator fun RuleExpression.plus(expr : RuleExpression) : RuleExpressionRuleExpression = RuleExpressionRuleExpression(this, expr, "+")

    // RuleExpression - RuleExpression
    operator fun RuleExpression.minus(expr : RuleExpression) : RuleExpressionRuleExpression = RuleExpressionRuleExpression(this, expr, "-")

    // RuleExpression * RuleExpression
    operator fun RuleExpression.times(expr : RuleExpression) : RuleExpressionRuleExpression = RuleExpressionRuleExpression(this, expr, "*")

    // RuleExpression / RuleExpression
    operator fun RuleExpression.div(expr : RuleExpression) : RuleExpressionRuleExpression = RuleExpressionRuleExpression(this, expr, "/")

    // RuleCondition + String
    operator fun RuleCondition.plus(value : String) : RuleConditionBasicRuleExpression = RuleConditionBasicRuleExpression(this, value, "+")
    operator fun String.plus(value : RuleCondition) : RuleConditionBasicRuleExpression = RuleConditionBasicRuleExpression(value, this, "+")

    // RuleCondition + Variable
    operator fun RuleCondition.plus(v : Variable) : RuleConditionVarRuleExpression = RuleConditionVarRuleExpression(this, v.name, "+", subsystemName)
    operator fun Variable.plus(condition : RuleCondition) : RuleConditionVarRuleExpression = RuleConditionVarRuleExpression(condition, this.name, "+", subsystemName)

    // RuleCondition + RuleExpression
    operator fun RuleCondition.plus(expr : RuleExpression) : RuleConditionRuleExpressionRuleExpression = RuleConditionRuleExpressionRuleExpression(this, expr, "+")
    operator fun RuleExpression.plus(condition : RuleCondition) : RuleConditionRuleExpressionRuleExpression = RuleConditionRuleExpressionRuleExpression(condition, this, "+")

    // Above this line: Expressions
    //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
    // Below this line: Conditions


    // By doing it with infix, we can check for the right types compile time.
    infix fun Variable.eq(target : Number) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "eq")
    infix fun Variable.eq(target : UByte) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "eq")
    infix fun Variable.eq(target : UShort) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "eq")
    infix fun Variable.eq(target : UInt) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "eq")
    infix fun Variable.eq(target : ULong) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "eq")
    infix fun Variable.eq(target : String) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "eq")
    infix fun Variable.eq(target : Char) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "eq")
    infix fun Variable.eq(target : Boolean) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "eq")
    infix fun Number.eq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "eq")
    infix fun UByte.eq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "eq")
    infix fun UShort.eq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "eq")
    infix fun UInt.eq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "eq")
    infix fun ULong.eq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "eq")
    infix fun String.eq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "eq")
    infix fun Char.eq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "eq")
    infix fun Boolean.eq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "eq")

    // Variable neq Basic
    infix fun Variable.neq(target : Number) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "neq")
    infix fun Variable.neq(target : UByte) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "neq")
    infix fun Variable.neq(target : UShort) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "neq")
    infix fun Variable.neq(target : UInt) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "neq")
    infix fun Variable.neq(target : ULong) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "neq")
    infix fun Variable.neq(target : String) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "neq")
    infix fun Variable.neq(target : Char) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "neq")
    infix fun Variable.neq(target : Boolean) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "neq")
    infix fun Number.neq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "neq")
    infix fun UByte.neq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "neq")
    infix fun UShort.neq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "neq")
    infix fun UInt.neq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "neq")
    infix fun ULong.neq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "neq")
    infix fun String.neq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "neq")
    infix fun Char.neq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "neq")
    infix fun Boolean.neq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "neq")

    // Variable geq Basic
    // Booleans are not included
    infix fun Variable.geq(target : Number) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "geq")
    infix fun Variable.geq(target : UByte) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "geq")
    infix fun Variable.geq(target : UShort) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "geq")
    infix fun Variable.geq(target : UInt) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "geq")
    infix fun Variable.geq(target : ULong) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "geq")
    infix fun Variable.geq(target : String) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "geq")
    infix fun Variable.geq(target : Char) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "geq")
    infix fun Number.geq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "geq")
    infix fun UByte.geq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "geq")
    infix fun UShort.geq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "geq")
    infix fun UInt.geq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "geq")
    infix fun ULong.geq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "geq")
    infix fun String.geq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "geq")
    infix fun Char.geq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "geq")

    // Variable leq Basic
    // Booleans are not included
    infix fun Variable.leq(target : Number) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "leq")
    infix fun Variable.leq(target : UByte) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "leq")
    infix fun Variable.leq(target : UShort) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "leq")
    infix fun Variable.leq(target : UInt) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "leq")
    infix fun Variable.leq(target : ULong) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "leq")
    infix fun Variable.leq(target : String) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "leq")
    infix fun Variable.leq(target : Char) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "leq")
    infix fun Number.leq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "leq")
    infix fun UByte.leq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "leq")
    infix fun UShort.leq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "leq")
    infix fun UInt.leq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "leq")
    infix fun ULong.leq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "leq")
    infix fun String.leq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "leq")
    infix fun Char.leq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "leq")

    // Variable gt Basic
    // Booleans are not included
    infix fun Variable.gt(target : Number) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "gt")
    infix fun Variable.gt(target : UByte) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "gt")
    infix fun Variable.gt(target : UShort) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "gt")
    infix fun Variable.gt(target : UInt) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "gt")
    infix fun Variable.gt(target : ULong) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "gt")
    infix fun Variable.gt(target : String) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "gt")
    infix fun Variable.gt(target : Char) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "gt")
    infix fun Number.gt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "gt")
    infix fun UByte.gt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "gt")
    infix fun UShort.gt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "gt")
    infix fun UInt.gt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "gt")
    infix fun ULong.gt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "gt")
    infix fun String.gt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "gt")
    infix fun Char.gt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "gt")

    // Variable lt Basic
    infix fun Variable.lt(target : Number) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "lt")
    infix fun Variable.lt(target : UByte) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "lt")
    infix fun Variable.lt(target : UShort) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "lt")
    infix fun Variable.lt(target : UInt) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "lt")
    infix fun Variable.lt(target : ULong) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "lt")
    infix fun Variable.lt(target : String) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "lt")
    infix fun Variable.lt(target : Char) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "lt")
    infix fun Number.lt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "lt")
    infix fun UByte.lt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "lt")
    infix fun UShort.lt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "lt")
    infix fun UInt.lt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "lt")
    infix fun ULong.lt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "lt")
    infix fun String.lt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "lt")
    infix fun Char.lt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "lt")

    // RuleExpression eq Basic
    infix fun RuleExpression.eq(target : Number) : RuleCondition = ExpressionRuleCondition(this, target, "eq")
    infix fun RuleExpression.eq(target : UByte) : RuleCondition = ExpressionRuleCondition(this, target, "eq")
    infix fun RuleExpression.eq(target : UShort) : RuleCondition = ExpressionRuleCondition(this, target, "eq")
    infix fun RuleExpression.eq(target : UInt) : RuleCondition = ExpressionRuleCondition(this, target, "eq")
    infix fun RuleExpression.eq(target : ULong) : RuleCondition = ExpressionRuleCondition(this, target, "eq")
    infix fun RuleExpression.eq(target : String) : RuleCondition = ExpressionRuleCondition(this, target, "eq")
    infix fun RuleExpression.eq(target : Char) : RuleCondition = ExpressionRuleCondition(this, target, "eq")
    infix fun RuleExpression.eq(target : Boolean) : RuleCondition = ExpressionRuleCondition(this, target, "eq")
    infix fun Number.eq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "eq")
    infix fun UByte.eq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "eq")
    infix fun UShort.eq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "eq")
    infix fun UInt.eq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "eq")
    infix fun ULong.eq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "eq")
    infix fun String.eq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "eq")
    infix fun Char.eq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "eq")
    infix fun Boolean.eq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "eq")

    // RuleExpression neq Basic
    infix fun RuleExpression.neq(target : Number) : RuleCondition = ExpressionRuleCondition(this, target, "neq")
    infix fun RuleExpression.neq(target : UByte) : RuleCondition = ExpressionRuleCondition(this, target, "neq")
    infix fun RuleExpression.neq(target : UShort) : RuleCondition = ExpressionRuleCondition(this, target, "neq")
    infix fun RuleExpression.neq(target : UInt) : RuleCondition = ExpressionRuleCondition(this, target, "neq")
    infix fun RuleExpression.neq(target : ULong) : RuleCondition = ExpressionRuleCondition(this, target, "neq")
    infix fun RuleExpression.neq(target : String) : RuleCondition = ExpressionRuleCondition(this, target, "neq")
    infix fun RuleExpression.neq(target : Char) : RuleCondition = ExpressionRuleCondition(this, target, "neq")
    infix fun RuleExpression.neq(target : Boolean) : RuleCondition = ExpressionRuleCondition(this, target, "neq")
    infix fun Number.neq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "neq")
    infix fun UByte.neq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "neq")
    infix fun UShort.neq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "neq")
    infix fun UInt.neq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "neq")
    infix fun ULong.neq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "neq")
    infix fun String.neq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "neq")
    infix fun Char.neq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "neq")
    infix fun Boolean.neq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "neq")

    // RuleExpression geq Basic
    // Booleans are not included
    infix fun RuleExpression.geq(target : Number) : RuleCondition = ExpressionRuleCondition(this, target, "geq")
    infix fun RuleExpression.geq(target : UByte) : RuleCondition = ExpressionRuleCondition(this, target, "geq")
    infix fun RuleExpression.geq(target : UShort) : RuleCondition = ExpressionRuleCondition(this, target, "geq")
    infix fun RuleExpression.geq(target : UInt) : RuleCondition = ExpressionRuleCondition(this, target, "geq")
    infix fun RuleExpression.geq(target : ULong) : RuleCondition = ExpressionRuleCondition(this, target, "geq")
    infix fun RuleExpression.geq(target : String) : RuleCondition = ExpressionRuleCondition(this, target, "geq")
    infix fun RuleExpression.geq(target : Char) : RuleCondition = ExpressionRuleCondition(this, target, "geq")
    infix fun Number.geq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "geq")
    infix fun UByte.geq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "geq")
    infix fun UShort.geq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "geq")
    infix fun UInt.geq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "geq")
    infix fun ULong.geq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "geq")
    infix fun String.geq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "geq")
    infix fun Char.geq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "geq")

    // RuleExpression leq Basic
    // Booleans are not included
    infix fun RuleExpression.leq(target : Number) : RuleCondition = ExpressionRuleCondition(this, target, "leq")
    infix fun RuleExpression.leq(target : UByte) : RuleCondition = ExpressionRuleCondition(this, target, "leq")
    infix fun RuleExpression.leq(target : UShort) : RuleCondition = ExpressionRuleCondition(this, target, "leq")
    infix fun RuleExpression.leq(target : UInt) : RuleCondition = ExpressionRuleCondition(this, target, "leq")
    infix fun RuleExpression.leq(target : ULong) : RuleCondition = ExpressionRuleCondition(this, target, "leq")
    infix fun RuleExpression.leq(target : String) : RuleCondition = ExpressionRuleCondition(this, target, "leq")
    infix fun RuleExpression.leq(target : Char) : RuleCondition = ExpressionRuleCondition(this, target, "leq")
    infix fun Number.leq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "leq")
    infix fun UByte.leq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "leq")
    infix fun UShort.leq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "leq")
    infix fun UInt.leq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "leq")
    infix fun ULong.leq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "leq")
    infix fun String.leq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "leq")
    infix fun Char.leq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "leq")

    // RuleExpression gt Basic
    // Booleans are not included
    infix fun RuleExpression.gt(target : Number) : RuleCondition = ExpressionRuleCondition(this, target, "gt")
    infix fun RuleExpression.gt(target : UByte) : RuleCondition = ExpressionRuleCondition(this, target, "gt")
    infix fun RuleExpression.gt(target : UShort) : RuleCondition = ExpressionRuleCondition(this, target, "gt")
    infix fun RuleExpression.gt(target : UInt) : RuleCondition = ExpressionRuleCondition(this, target, "gt")
    infix fun RuleExpression.gt(target : ULong) : RuleCondition = ExpressionRuleCondition(this, target, "gt")
    infix fun RuleExpression.gt(target : String) : RuleCondition = ExpressionRuleCondition(this, target, "gt")
    infix fun RuleExpression.gt(target : Char) : RuleCondition = ExpressionRuleCondition(this, target, "gt")
    infix fun Number.gt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "gt")
    infix fun UByte.gt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "gt")
    infix fun UShort.gt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "gt")
    infix fun UInt.gt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "gt")
    infix fun ULong.gt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "gt")
    infix fun String.gt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "gt")
    infix fun Char.gt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "gt")

    // RuleExpression lt Basic
    // Booleans are not included
    infix fun RuleExpression.lt(target : Number) : RuleCondition = ExpressionRuleCondition(this, target, "lt")
    infix fun RuleExpression.lt(target : UByte) : RuleCondition = ExpressionRuleCondition(this, target, "lt")
    infix fun RuleExpression.lt(target : UShort) : RuleCondition = ExpressionRuleCondition(this, target, "lt")
    infix fun RuleExpression.lt(target : UInt) : RuleCondition = ExpressionRuleCondition(this, target, "lt")
    infix fun RuleExpression.lt(target : ULong) : RuleCondition = ExpressionRuleCondition(this, target, "lt")
    infix fun RuleExpression.lt(target : String) : RuleCondition = ExpressionRuleCondition(this, target, "lt")
    infix fun RuleExpression.lt(target : Char) : RuleCondition = ExpressionRuleCondition(this, target, "lt")
    infix fun Number.lt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "lt")
    infix fun UByte.lt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "lt")
    infix fun UShort.lt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "lt")
    infix fun UInt.lt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "lt")
    infix fun ULong.lt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "lt")
    infix fun String.lt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "lt")
    infix fun Char.lt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "lt")

    // Variable eq Variable
    infix fun Variable.eq(target : Variable) : RuleCondition = VarVarRuleCondition(this.name, target.name, subsystemName, "eq")

    // Variable neq Variable
    infix fun Variable.neq(target : Variable) : RuleCondition = VarVarRuleCondition(this.name, target.name, subsystemName, "neq")

    // Variable geq Variable
    infix fun Variable.geq(target : Variable) : RuleCondition = VarVarRuleCondition(this.name, target.name, subsystemName, "geq")

    // Variable leq Variable
    infix fun Variable.leq(target : Variable) : RuleCondition = VarVarRuleCondition(this.name, target.name, subsystemName, "leq")

    // Variable gt Variable
    infix fun Variable.gt(target : Variable) : RuleCondition = VarVarRuleCondition(this.name, target.name, subsystemName, "gt")

    // Variable lt Variable
    infix fun Variable.lt(target : Variable) : RuleCondition = VarVarRuleCondition(this.name, target.name, subsystemName, "lt")

    // Variable eq RuleExpression
    infix fun Variable.eq(target : RuleExpression) : RuleCondition = VarExpressionRuleCondition(this.name, target, subsystemName, "eq")
    infix fun RuleExpression.eq(target : Variable) : RuleCondition = VarExpressionRuleCondition(target.name, this, subsystemName, "eq")

    // Variable neq RuleExpression
    infix fun Variable.neq(target : RuleExpression) : RuleCondition = VarExpressionRuleCondition(this.name, target, subsystemName, "neq")
    infix fun RuleExpression.neq(target : Variable) : RuleCondition = VarExpressionRuleCondition(target.name, this, subsystemName, "neq")

    // Variable geq RuleExpression
    infix fun Variable.geq(target : RuleExpression) : RuleCondition = VarExpressionRuleCondition(this.name, target, subsystemName, "geq")
    infix fun RuleExpression.geq(target : Variable) : RuleCondition = VarExpressionRuleCondition(target.name, this, subsystemName, "geq")

    // Variable leq RuleExpression
    infix fun Variable.leq(target : RuleExpression) : RuleCondition = VarExpressionRuleCondition(this.name, target, subsystemName, "leq")
    infix fun RuleExpression.leq(target : Variable) : RuleCondition = VarExpressionRuleCondition(target.name, this, subsystemName, "leq")

    // Variable gt RuleExpression
    infix fun Variable.gt(target : RuleExpression) : RuleCondition = VarExpressionRuleCondition(this.name, target, subsystemName, "gt")
    infix fun RuleExpression.gt(target : Variable) : RuleCondition = VarExpressionRuleCondition(target.name, this, subsystemName, "gt")

    // Variable lt RuleExpression
    infix fun Variable.lt(target : RuleExpression) : RuleCondition = VarExpressionRuleCondition(this.name, target, subsystemName, "lt")
    infix fun RuleExpression.lt(target : Variable) : RuleCondition = VarExpressionRuleCondition(target.name, this, subsystemName, "lt")

    // RuleExpression eq RuleExpression
    infix fun RuleExpression.eq(target : RuleExpression) : RuleCondition = ExpressionExpressionRuleCondition(this, target, "eq")

    // RuleExpression neq RuleExpression
    infix fun RuleExpression.neq(target : RuleExpression) : RuleCondition = ExpressionExpressionRuleCondition(this, target, "neq")

    // RuleExpression geq RuleExpression
    infix fun RuleExpression.geq(target : RuleExpression) : RuleCondition = ExpressionExpressionRuleCondition(this, target, "geq")

    // RuleExpression leq RuleExpression
    infix fun RuleExpression.leq(target : RuleExpression) : RuleCondition = ExpressionExpressionRuleCondition(this, target, "leq")

    // RuleExpression gt RuleExpression
    infix fun RuleExpression.gt(target : RuleExpression) : RuleCondition = ExpressionExpressionRuleCondition(this, target, "gt")

    // RuleExpression lt RuleExpression
    infix fun RuleExpression.lt(target : RuleExpression) : RuleCondition = ExpressionExpressionRuleCondition(this, target, "lt")

    // RuleCondition eq bool
    infix fun RuleCondition.eq(target : Boolean) : RuleCondition = RuleConditionBoolRuleCondition(this, target, "eq")
    infix fun Boolean.eq(target : RuleCondition) : RuleCondition = RuleConditionBoolRuleCondition(target, this, "eq")

    // RuleCondition neq bool
    infix fun RuleCondition.neq(target : Boolean) : RuleCondition = RuleConditionBoolRuleCondition(this, target, "neq")
    infix fun Boolean.neq(target : RuleCondition) : RuleCondition = RuleConditionBoolRuleCondition(target, this, "neq")

    // RuleCondition eq Variable
    infix fun RuleCondition.eq(target : Variable) : RuleCondition = RuleConditionVarRuleCondition(this, target.name, subsystemName, "eq")
    infix fun Variable.eq(target : RuleCondition) : RuleCondition = RuleConditionVarRuleCondition(target, this.name, subsystemName, "eq")

    // RuleCondition neq Variable
    infix fun RuleCondition.neq(target : Variable) : RuleCondition = RuleConditionVarRuleCondition(this, target.name, subsystemName, "neq")
    infix fun Variable.neq(target : RuleCondition) : RuleCondition = RuleConditionVarRuleCondition(target, this.name, subsystemName, "neq")

    // RuleCondition eq RuleExpression
    infix fun RuleCondition.eq(target : RuleExpression) : RuleCondition = RuleConditionRuleExpressionRuleCondition(this, target, "eq")
    infix fun RuleExpression.eq(target : RuleCondition) : RuleCondition = RuleConditionRuleExpressionRuleCondition(target, this, "eq")

    // RuleCondition neq RuleExpression
    infix fun RuleCondition.neq(target : RuleExpression) : RuleCondition = RuleConditionRuleExpressionRuleCondition(this, target, "neq")
    infix fun RuleExpression.neq(target : RuleCondition) : RuleCondition = RuleConditionRuleExpressionRuleCondition(target, this, "neq")

    // RuleCondition eq RuleCondition
    infix fun RuleCondition.eq(target : RuleCondition) : RuleCondition = RuleConditionRuleCondition(this, target, "eq")

    // RuleCondition neq RuleCondition
    infix fun RuleCondition.neq(target : RuleCondition) : RuleCondition = RuleConditionRuleCondition(this, target, "neq")

    // Boolean only operators

    // Variable and bool
    infix fun Variable.and(target : Boolean) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "and")
    infix fun Boolean.and(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "and")

    // Variable or bool
    infix fun Variable.or(target : Boolean) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "or")
    infix fun Boolean.or(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "or")

    // Variable and RuleCondition
    infix fun Variable.and(target : RuleCondition) : RuleCondition = RuleConditionVarRuleCondition(target, this.name, subsystemName, "and")
    infix fun RuleCondition.and(target : Variable) : RuleCondition = RuleConditionVarRuleCondition(this, target.name, subsystemName, "and")

    // Variable or RuleCondition
    infix fun Variable.or(target : RuleCondition) : RuleCondition = RuleConditionVarRuleCondition(target, this.name, subsystemName, "or")
    infix fun RuleCondition.or(target : Variable) : RuleCondition = RuleConditionVarRuleCondition(this, target.name, subsystemName, "or")

    // Variable and Variable
    infix fun Variable.and(target : Variable) : RuleCondition = VarVarRuleCondition(this.name, target.name, subsystemName, "and")

    // Variable or Variable
    infix fun Variable.or(target : Variable) : RuleCondition = VarVarRuleCondition(this.name, target.name, subsystemName, "or")

    // RuleCondition and RuleCondition
    infix fun RuleCondition.and(target : RuleCondition) : RuleCondition = RuleConditionRuleCondition(this, target, "and")

    // RuleCondition or RuleCondition
    infix fun RuleCondition.or(target : RuleCondition) : RuleCondition = RuleConditionRuleCondition(this, target, "or")

    fun not(target : Boolean) = DefaultRuleCondition(!target)

    fun not(target : Variable) = NotVarRuleCondition(target.name, subsystemName)

    fun not(target : RuleExpression) = NotExpressionRuleCondition(target)

    fun not(target : RuleCondition) = NotConditionRuleCondition(target)

    fun build() : SystemRule {
        return SystemRule(conditionBuilder.build(), RuleUpdate(actionsBuilder.build()))
    }
}

class ConditionBuilder(val subsystemName : String) {
    private var ruleCondition : RuleCondition = DefaultRuleCondition(true)

    fun evaluate() {
        this.ruleCondition = DefaultRuleCondition(true)
    }

    fun evaluate(condition : Boolean) {
        this.ruleCondition = DefaultRuleCondition(condition)
    }

    fun evaluate(condition: RuleCondition, typeSensitive : Boolean = false) {
        condition.typeSensitive = typeSensitive
        this.ruleCondition = condition
    }

    fun build() : RuleCondition {
        return ruleCondition
    }
}

fun evaluateCondition(value : Any, targetValue : Any, typeSensitive : Boolean, operator : String) : Boolean {
    when (operator) {
        "eq" -> {
            if (value::class == targetValue::class) {
                return targetValue == value
            } else if (!typeSensitive) {
                if ((value is Number || isUnsigned(value)) && (targetValue is Number || isUnsigned(targetValue))) {
                    val valueDouble = toDouble(value)
                    val targetDouble = toDouble(targetValue)
                    return if (valueDouble > MAX_DOUBLE_PRECISION || targetDouble > MAX_DOUBLE_PRECISION) {
                        value.toString() == targetValue.toString()
                    } else {
                        valueDouble == targetDouble
                    }
                }

                if (value is String || targetValue is String || value is Char || targetValue is Char) {
                    return value.toString() == targetValue.toString()
                }
            }
            throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) == $targetValue (${targetValue::class})'. " +
                    "There was no way to evaluate these types. This may be due to type-sensitivity.")
        }
        "neq" -> {
            if (value::class == targetValue::class) {
                return targetValue != value
            } else if (!typeSensitive) {
                if ((value is Number || isUnsigned(value)) && (targetValue is Number || isUnsigned(targetValue))) {
                    val valueDouble = toDouble(value)
                    val targetDouble = toDouble(targetValue)
                    return if (valueDouble > MAX_DOUBLE_PRECISION || targetDouble > MAX_DOUBLE_PRECISION) {
                        value.toString() != targetValue.toString()
                    } else {
                        valueDouble != targetDouble
                    }
                }

                if (value is String || targetValue is String || value is Char || targetValue is Char) {
                    return value.toString() != targetValue.toString()
                }
            }
            throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) != $targetValue (${targetValue::class})'. " +
                    "There was no way to evaluate these types. This may be due to type-sensitivity.")
        }
        "geq" -> {
            if (value::class == targetValue::class) {
                when {
                    value is Number -> {
                        when {
                            value is Int && targetValue is Int -> return value >= targetValue
                            value is Long && targetValue is Long -> return value >= targetValue
                            value is Byte && targetValue is Byte -> return value >= targetValue
                            value is Short && targetValue is Short -> return value >= targetValue
                        }
                    }
                    value is String -> {
                        return value >= targetValue.toString()
                    }
                    value is Char -> {
                        return value >= targetValue.toString().toCharArray()[0]
                    }
                    else ->  {
                        throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) >= $targetValue (${targetValue::class})'. " +
                                "There was no way to evaluate these types. This may be due to type-sensitivity.")
                    }
                }
            } else if(!typeSensitive) {
                if ((value is Number || isUnsigned(value)) && (targetValue is Number || isUnsigned(targetValue))) {
                    val valueDouble = toDouble(value)
                    val targetDouble = toDouble(targetValue)
                    if (valueDouble > MAX_DOUBLE_PRECISION || targetDouble > MAX_DOUBLE_PRECISION) {
                        when {
                            value is Long && targetValue is Long -> return value >= targetValue
                            value is ULong && targetValue is ULong -> return value >= targetValue
                            value is ULong && targetValue is Long -> {
                                if (value > Long.MAX_VALUE.toULong()) {
                                    return true
                                } else {
                                    return value.toLong() >= targetValue
                                }
                            }
                            value is Long && targetValue is ULong -> {
                                if (targetValue > Long.MAX_VALUE.toULong()) {
                                    return false
                                } else {
                                    return value >= targetValue.toLong()
                                }
                            }
                            else -> {
                                throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) >= $targetValue (${targetValue::class})'. " +
                                        "There was no way to evaluate these types. This may be due to type-sensitivity.")
                            }
                        }
                    } else {
                        return valueDouble >= targetDouble
                    }
                }

                if (value is String && targetValue is Char) {
                    return value >= targetValue.toString()
                }

                if (value is Char && targetValue is String) {
                    return value.toString() >= targetValue
                }
            }
            throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) >= $targetValue (${targetValue::class})'. " +
                    "There was no way to evaluate these types. This may be due to type-sensitivity.")
        }
        "leq" -> {
            if (value::class == targetValue::class) {
                when {
                    value is Number -> {
                        when {
                            value is Int && targetValue is Int -> return value <= targetValue
                            value is Long && targetValue is Long -> return value <= targetValue
                            value is Byte && targetValue is Byte -> return value <= targetValue
                            value is Short && targetValue is Short -> return value <= targetValue
                        }
                    }
                    value is String -> {
                        return value <= targetValue.toString()
                    }
                    value is Char -> {
                        return value <= targetValue.toString().toCharArray()[0]
                    }
                    else ->  {
                        throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) <= $targetValue (${targetValue::class})'. " +
                                "There was no way to evaluate these types. This may be due to type-sensitivity.")
                    }
                }
            } else if(!typeSensitive) {
                if ((value is Number || isUnsigned(value)) && (targetValue is Number || isUnsigned(targetValue))) {
                    val valueDouble = toDouble(value)
                    val targetDouble = toDouble(targetValue)
                    if (valueDouble > MAX_DOUBLE_PRECISION || targetDouble > MAX_DOUBLE_PRECISION) {
                        when {
                            value is Long && targetValue is Long -> return value <= targetValue
                            value is ULong && targetValue is ULong -> return value <= targetValue
                            value is ULong && targetValue is Long -> {
                                if (value > Long.MAX_VALUE.toULong()) {
                                    return false
                                } else {
                                    return value.toLong() <= targetValue
                                }
                            }
                            value is Long && targetValue is ULong -> {
                                if (targetValue > Long.MAX_VALUE.toULong()) {
                                    return true
                                } else {
                                    return value <= targetValue.toLong()
                                }
                            }
                            else -> {
                                throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) <= $targetValue (${targetValue::class})'. " +
                                        "There was no way to evaluate these types. This may be due to type-sensitivity.")
                            }
                        }
                    } else {
                        return valueDouble <= targetDouble
                    }
                }

                if (value is String && targetValue is Char) {
                    return value <= targetValue.toString()
                }

                if (value is Char && targetValue is String) {
                    return value.toString() <= targetValue
                }
            }
            throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) <= $targetValue (${targetValue::class})'. " +
                    "There was no way to evaluate these types. This may be due to type-sensitivity.")
        }
        "gt" -> {
            if (value::class == targetValue::class) {
                when {
                    value is Number -> {
                        when {
                            value is Int && targetValue is Int -> return value > targetValue
                            value is Long && targetValue is Long -> return value > targetValue
                            value is Byte && targetValue is Byte -> return value > targetValue
                            value is Short && targetValue is Short -> return value > targetValue
                        }
                    }
                    value is String -> {
                        return value > targetValue.toString()
                    }
                    value is Char -> {
                        return value > targetValue.toString().toCharArray()[0]
                    }
                    else ->  {
                        throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) > $targetValue (${targetValue::class})'. " +
                                "There was no way to evaluate these types. This may be due to type-sensitivity.")
                    }
                }
            } else if(!typeSensitive) {
                if ((value is Number || isUnsigned(value)) && (targetValue is Number || isUnsigned(targetValue))) {
                    val valueDouble = toDouble(value)
                    val targetDouble = toDouble(targetValue)
                    if (valueDouble > MAX_DOUBLE_PRECISION || targetDouble > MAX_DOUBLE_PRECISION) {
                        when {
                            value is Long && targetValue is Long -> return value > targetValue
                            value is ULong && targetValue is ULong -> return value > targetValue
                            value is ULong && targetValue is Long -> {
                                if (value > Long.MAX_VALUE.toULong()) {
                                    return true
                                } else {
                                    return value.toLong() > targetValue
                                }
                            }
                            value is Long && targetValue is ULong -> {
                                if (targetValue > Long.MAX_VALUE.toULong()) {
                                    return false
                                } else {
                                    return value > targetValue.toLong()
                                }
                            }
                            else -> {
                                throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) > $targetValue (${targetValue::class})'. " +
                                        "There was no way to evaluate these types. This may be due to type-sensitivity.")
                            }
                        }
                    } else {
                        return valueDouble > targetDouble
                    }
                }

                if (value is String && targetValue is Char) {
                    return value > targetValue.toString()
                }

                if (value is Char && targetValue is String) {
                    return value.toString() > targetValue
                }
            }
            throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) > $targetValue (${targetValue::class})'. " +
                    "There was no way to evaluate these types. This may be due to type-sensitivity.")
        }
        "lt" -> {
            if (value::class == targetValue::class) {
                when {
                    value is Number -> {
                        when {
                            value is Int && targetValue is Int -> return value < targetValue
                            value is Long && targetValue is Long -> return value < targetValue
                            value is Byte && targetValue is Byte -> return value < targetValue
                            value is Short && targetValue is Short -> return value < targetValue
                        }
                    }
                    value is String -> {
                        return value < targetValue.toString()
                    }
                    value is Char -> {
                        return value < targetValue.toString().toCharArray()[0]
                    }
                    else ->  {
                        throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) < $targetValue (${targetValue::class})'. " +
                                "There was no way to evaluate these types. This may be due to type-sensitivity.")
                    }
                }
            } else if(!typeSensitive) {
                if ((value is Number || isUnsigned(value)) && (targetValue is Number || isUnsigned(targetValue))) {
                    val valueDouble = toDouble(value)
                    val targetDouble = toDouble(targetValue)
                    if (valueDouble > MAX_DOUBLE_PRECISION || targetDouble > MAX_DOUBLE_PRECISION) {
                        when {
                            value is Long && targetValue is Long -> return value < targetValue
                            value is ULong && targetValue is ULong -> return value < targetValue
                            value is ULong && targetValue is Long -> {
                                if (value > Long.MAX_VALUE.toULong()) {
                                    return false
                                } else {
                                    return value.toLong() < targetValue
                                }
                            }
                            value is Long && targetValue is ULong -> {
                                if (targetValue > Long.MAX_VALUE.toULong()) {
                                    return true
                                } else {
                                    return value < targetValue.toLong()
                                }
                            }
                            else -> {
                                throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) < $targetValue (${targetValue::class})'. " +
                                        "There was no way to evaluate these types. This may be due to type-sensitivity.")
                            }
                        }
                    } else {
                        return valueDouble < targetDouble
                    }
                }

                if (value is String && targetValue is Char) {
                    return value < targetValue.toString()
                }

                if (value is Char && targetValue is String) {
                    return value.toString() < targetValue
                }
            }
            throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) < $targetValue (${targetValue::class})'. " +
                    "There was no way to evaluate these types. This may be due to type-sensitivity.")
        }
        "and" -> {
            if (value is Boolean && targetValue is Boolean) {
                return value && targetValue
            }
            throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) and $targetValue (${targetValue::class})'. " +
                    "There was no way to evaluate these types. This operation is Boolean only (or a representative that can evaluate into a Boolean.")
        }
        "or" -> {
            if (value is Boolean && targetValue is Boolean) {
                return value || targetValue
            }
            throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) or $targetValue (${targetValue::class})'. " +
                    "There was no way to evaluate these types. This operation is Boolean only (or a representative that can evaluate into a Boolean.")
        }
        else -> throw Exception("[System] - Error - Could not evaluate RuleCondition. The given operator $operator is not supported. This is likely a backend issue.")
    }
}

interface RuleCondition {
    var typeSensitive : Boolean
    // Default condition should be true
    fun evaluate(state : State) : Boolean
}

class DefaultRuleCondition(val result : Boolean, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state : State) : Boolean {
        return result
    }
}

class NotVarRuleCondition(val varName : String, val subsystemName: String, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state: State): Boolean {
        val value = state.getValue(varName, subsystemName)

        if (value is Boolean) {
            return !value
        }
        throw Exception("[System] - Error - Could not evaluate 'NOT(Variable)'. The input variable of the function was not a Boolean.")
    }
}

class NotExpressionRuleCondition(val expression : RuleExpression, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state: State): Boolean {
        val value = expression.compute(state)

        if (value is Boolean) {
            return !value
        }
        throw Exception("[System] - Error - Could not evaluate 'NOT(Expression)'. The input expression did not result in a Boolean.")
    }
}

class NotConditionRuleCondition(val condition : RuleCondition, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state: State): Boolean {
        return !condition.evaluate(state)
    }

}

class VarRuleCondition(val varName : String, val targetValue : Any, val subsystemName: String, val operator : String, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state : State) : Boolean {
        val value = state.getValue(varName, subsystemName)

        return evaluateCondition(value, targetValue, typeSensitive, operator)
    }
}

class VarVarRuleCondition(val varName1 : String, val varName2 : String, val subsystemName : String, val operator : String, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state : State) : Boolean {
        val value = state.getValue(varName1, subsystemName)
        val targetValue = state.getValue(varName2,subsystemName)

        return evaluateCondition(value, targetValue, typeSensitive, operator)
    }
}

class VarExpressionRuleCondition(val varName1 : String, val expression : RuleExpression, val subsystemName : String, val operator : String, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state : State) : Boolean {
        val value = state.getValue(varName1, subsystemName)
        val targetValue = expression.compute(state)

        return evaluateCondition(value, targetValue, typeSensitive, operator)
    }
}

class ExpressionExpressionRuleCondition(val expression1 : RuleExpression, val expression2 : RuleExpression, val operator : String, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state: State): Boolean {
        val value = expression1.compute(state)
        val targetValue = expression2.compute(state)

        return evaluateCondition(value, targetValue, typeSensitive, operator)
    }
}

class ExpressionRuleCondition(val expression : RuleExpression, val targetValue : Any, val operator : String, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state: State): Boolean {
        val value = expression.compute(state)

        return evaluateCondition(value, targetValue, typeSensitive, operator)
    }

}

class RuleConditionBoolRuleCondition(val condition : RuleCondition, val targetValue : Boolean, val operator : String, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state: State): Boolean {
        val value = condition.evaluate(state)

        return evaluateCondition(value, targetValue, typeSensitive, operator)
    }
}

class RuleConditionVarRuleCondition(val condition : RuleCondition, val varName : String, val operator : String, val subsystemName : String, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state: State): Boolean {
        val value = condition.evaluate(state)
        val targetValue = state.getValue(varName, subsystemName)

        return evaluateCondition(value, targetValue, typeSensitive, operator)
    }
}

class RuleConditionRuleExpressionRuleCondition(val condition : RuleCondition, val expression : RuleExpression, val operator: String, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state: State): Boolean {
        val value = condition.evaluate(state)
        val targetValue = expression.compute(state)

        return evaluateCondition(value, targetValue, typeSensitive, operator)
    }
}

class RuleConditionRuleCondition(val condition1 : RuleCondition, val condition2 : RuleCondition, val operator: String, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state: State): Boolean {
        val value = condition1.evaluate(state)
        val targetValue = condition2.evaluate(state)

        return evaluateCondition(value, targetValue, typeSensitive, operator)
    }

}

// The order can help with efficiency. UInt is put at the front because it's expected to appear most often.
fun isUnsigned(var1 : Any) : Boolean {
    return (var1 is UInt || var1 is ULong || var1 is UByte || var1 is UShort)
}

fun toDouble(var1 : Any) : Double {
    return when (var1) {
        is Number -> var1.toDouble()
        is UInt -> var1.toDouble()
        is ULong -> var1.toDouble()
        is UByte -> var1.toDouble()
        is UShort -> var1.toDouble()
        else -> throw Exception("[System] - Error - Could not transform type ${var1::class} to double. This is likely a backend issue.")
    }
}

fun toLong(var1 : Any, overflowSetting: Feedback) : Long {
    return when (var1) {
        is UInt -> var1.toLong()
        is ULong -> {
            if (var1 > Long.MAX_VALUE.toULong() && overflowSetting != Feedback.NONE) {
                if (overflowSetting == Feedback.ERRORS) {
                    throw Exception("[System] - Error - Could not convert type ULong to Long. The value would overflow. " +
                            "This can be avoided by disabling preserveType, disabling overflow errors, or making the value fit.")
                } else {
                    println("$ORANGE[State] - Warning - The computation with $var1 caused an overflow when converting the type " +
                            "of $var1 (${var1::class}) to the type of ${Long::class}. " +
                            "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                }
            }
            var1.toLong()
        }
        is UByte -> var1.toLong()
        is UShort -> var1.toLong()
        else -> throw Exception("[System] - Error - Could not convert type ${var1::class} to Long. " +
                "This function is meant for unsigned numbers only. This is a backend error.")
    }
}

fun toInt(var1 : Any, overflowSetting: Feedback) : Int {
    return when (var1) {
        is UInt -> {
            if (var1 > Int.MAX_VALUE.toUInt() && overflowSetting != Feedback.NONE) {
                if (overflowSetting == Feedback.ERRORS) {
                    throw Exception("[System] - Error - Could not convert type UInt to Int. The value would overflow. " +
                            "This can be avoided by disabling preserveType, disabling overflow errors, or making the value fit.")
                } else {
                    println("$ORANGE[State] - Warning - The computation with $var1 caused an overflow when converting the type " +
                            "of $var1 (${var1::class}) to the type of ${Int::class}. " +
                            "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                }
            }
            var1.toInt()

        }
        is UByte -> var1.toInt()
        is UShort -> var1.toInt()
        else -> throw Exception("[System] - Error - Could not convert type ${var1::class} to Int. " +
                "This function is meant for UByte, UShort, or UInt. This is a backend error.")
    }
}

// Checks for overflows in Signed and Unsigned Long operations and performs them.
fun safeComputeLong(var1 : Long, var2 : Long, operator : String, isUnsigned : Boolean, overflowSetting: Feedback) : Long {
    if (overflowSetting != Feedback.NONE) {
        when (operator) {
            "+" -> try {
                return Math.addExact(var1, var2)
            } catch (e : ArithmeticException) {
                if (overflowSetting == Feedback.ERRORS) {
                    throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                            "This can be avoided by disabling overflow errors, or making the value fit.", e)
                } else {
                    println("$ORANGE[System] - Warning - Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                            "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                    return var1 + var2
                }
            }
            // Minus is the only operator that could mess with the transfer back to ULong
            "-" -> try {
                val result = Math.subtractExact(var1, var2)
                if (isUnsigned && result < 0L) {
                    if (overflowSetting == Feedback.ERRORS) {
                        throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow " +
                                "because the result has to be converted to an Unsigned Number. " +
                                "This can be avoided by disabling overflow errors, or making the value fit.")
                    } else {
                        println("$ORANGE[System] - Warning - Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow " +
                                "because the result has to be converted to an Unsigned Number. " +
                                "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                        return result
                    }
                }
                return result
            } catch (e : ArithmeticException) {
                if (overflowSetting == Feedback.ERRORS) {
                    throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                            "This can be avoided by disabling overflow errors, or making the value fit.", e)
                } else {
                    println("$ORANGE[System] - Warning - Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                            "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                    return var1 - var2
                }
            }
            "*" -> try {
                return Math.multiplyExact(var1, var2)
            } catch (e : ArithmeticException) {
                if (overflowSetting == Feedback.ERRORS) {
                    throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                            "This can be avoided by disabling overflow errors, or making the value fit.", e)
                } else {
                    println("$ORANGE[System] - Warning - Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                            "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                    return var1 * var2
                }
            }
            "/" -> {
                if (var1 == Long.MIN_VALUE && var2 == -1L) {
                    if (overflowSetting == Feedback.ERRORS) {
                        throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                                "This can be avoided by disabling overflow errors, or making the value fit.")
                    } else {
                        println("$ORANGE[System] - Warning - Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                                "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                        return var1 / var2
                    }
                } else if (var2 == 0L){
                    throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator (${var2::class})' contains a division by 0.")
                } else {
                    return var1 / var2
                }
            }
            else -> throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator (${var2::class})' is not supported.")
        }
    } else {
        // We do not want warnings for overflows.
        return when (operator) {
            "+" -> var1 + var2
            "-" -> var1 - var2
            "*" -> var1 * var2
            "/" -> var1 / var2
            else -> throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' is not supported.")
        }
    }

}

// Checks for overflows in Signed and Unsigned Integer operations and performs them.
fun safeComputeInt(var1 : Int, var2 : Int, operator : String, isUnsigned : Boolean, overflowSetting: Feedback) : Int {
    if (overflowSetting != Feedback.NONE) {
        when (operator) {
            "+" -> try {
                return Math.addExact(var1, var2)
            } catch (e : ArithmeticException) {
                if (overflowSetting == Feedback.ERRORS) {
                    throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                            "This can be avoided by disabling overflow errors, or making the value fit.", e)
                } else {
                    println("$ORANGE[System] - Warning - Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                            "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                    return var1 + var2
                }
            }
            // Minus is the only operator that could mess with the transfer back to UInt
            "-" -> try {
                val result = Math.subtractExact(var1, var2)
                if (isUnsigned && result < 0) {
                    if (overflowSetting == Feedback.ERRORS) {
                        throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow " +
                                "because the result has to be converted to an Unsigned Number. " +
                                "This can be avoided by disabling overflow errors, or making the value fit.")
                    } else {
                        println("$ORANGE[System] - Warning - Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow " +
                                "because the result has to be converted to an Unsigned Number. " +
                                "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                        return result
                    }
                }
                return result
            } catch (e : ArithmeticException) {
                if (overflowSetting == Feedback.ERRORS) {
                    throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                            "This can be avoided by disabling overflow errors, or making the value fit.", e)
                } else {
                    println("$ORANGE[System] - Warning - Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                            "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                    return var1 - var2
                }
            }
            "*" -> try {
                return Math.multiplyExact(var1, var2)
            } catch (e : ArithmeticException) {
                if (overflowSetting == Feedback.ERRORS) {
                    throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                            "This can be avoided by disabling overflow errors, or making the value fit.", e)
                } else {
                    println("$ORANGE[System] - Warning - Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                            "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                    return var1 * var2
                }
            }
            "/" -> {
                if (var1 == Int.MIN_VALUE && var2 == -1) {
                    if (overflowSetting == Feedback.ERRORS) {
                        throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                                "This can be avoided by disabling overflow errors, or making the value fit.")
                    } else {
                        println("$ORANGE[System] - Warning - Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                                "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                        return var1 / var2
                    }
                } else if (var2 == 0){
                    throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator (${var2::class})' contains a division by 0.")
                } else {
                    return var1 / var2
                }
            }
            else -> throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator (${var2::class})' is not supported.")
        }
    } else {
        return when (operator) {
            "+" -> var1 + var2
            "-" -> var1 - var2
            "*" -> var1 * var2
            "/" -> var1 / var2
            else -> throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' is not supported.")
        }
    }
}

// Smart casting is both our enemy and friend in this method. We have to use it properly otherwise the computations
// won't work. But, once it works, you never have to check again for type because its implied everywhere below it.
// We attempt to check in an order of most commonly used expressions to reduce the average number of checks as much
// as possible.
fun computeExpression(var1 : Any, var2 : Any, operator : String, overflowSetting: Feedback) : Any {

    // We have to make use of smart casting, otherwise the operations won't work as the compiler isn't sure which method to pick
    // We use the same widening of types as Kotlin uses to significantly reduce the number of checks.
    if (var1 is Number && var2 is Number) {
        when {
            // The overflow setting will be ignored here for Doubles. They can turn into infinite or NaN,
            // which does not allow us to continue computing.
            var1 is Double || var2 is Double -> {
                val result = when (operator) {
                    "+" -> var1.toDouble() + var2.toDouble()
                    "-" -> var1.toDouble() - var2.toDouble()
                    "*" -> var1.toDouble() * var2.toDouble()
                    "/" -> var1.toDouble() / var2.toDouble()
                    else -> {
                        throw Exception("[System] - Error - Could not compute action update expression. The operator '$operator' is unsupported for Double.")
                    }
                }
                if (result.isInfinite() || result.isNaN()) {
                    throw Exception("[System] - Error - Could not compute action update expression. The operation 'Double $operator Double' resulted in an overflow or invalid result. " +
                            "This can not be disabled as the result cannot be used anymore.")
                }
                if (abs(result) > MAX_DOUBLE_PRECISION && overflowSetting != Feedback.NONE) {
                    if (overflowSetting == Feedback.ERRORS) {
                        throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in a loss of precision. " +
                                "The maximum precision of 2e53 was reached (DOUBLE). " +
                                "This can be avoided by disabling overflow errors, or making the value fit.")
                    } else {
                        println("$ORANGE[System] - Warning - Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in a loss of precision. " +
                                "The maximum precision of 2e53 was reached (DOUBLE). New operations on these values may not be represented correctly.$ENDCOLOR")
                    }
                }
                return result
            }
            var1 is Float || var2 is Float -> {
                val result = when (operator) {
                    "+" -> var1.toFloat() + var2.toFloat()
                    "-" -> var1.toFloat() - var2.toFloat()
                    "*" -> var1.toFloat() * var2.toFloat()
                    "/" -> var1.toFloat() / var2.toFloat()
                    else -> {
                        throw Exception("[System] - Error - Could not compute action update expression. The operator '$operator' is unsupported for Float.")
                    }
                }
                if (result.isInfinite() || result.isNaN()) {
                    throw Exception("[System] - Error - Could not compute action update expression. The operation 'Float $operator Float' resulted in an overflow or invalid result. " +
                            "This can not be disabled as the result cannot be used anymore.")
                }
                if (abs(result) > MAX_FLOAT_PRECISION && overflowSetting != Feedback.NONE) {
                    if (overflowSetting == Feedback.ERRORS) {
                        throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in a loss of precision. " +
                                "The maximum precision of 2e24 was reached (FLOAT). " +
                                "This can be avoided by disabling overflow errors, or making the value fit.")
                    } else {
                        println("$ORANGE[System] - Warning - Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in a loss of precision. " +
                                "The maximum precision of 2e24 was reached (FLOAT). New operations on these values may not be represented correctly.$ENDCOLOR")
                    }
                }
                return result
            }
            var1 is Long || var2 is Long -> {
                return safeComputeLong(var1.toLong(), var2.toLong(), operator, false, overflowSetting)
            }
            else -> {
                return safeComputeInt(var1.toInt(), var2.toInt(), operator, false, overflowSetting)
            }
        }
    }

    // Smart casting works differently with unsigned numbers. We turn everything into signed numbers, check overflow
    // and turn it back. This follows the types that normal artihmatic in Kotlin would do. (UByte + UByte = UInt)
    if (isUnsigned(var1) && isUnsigned(var2)) {
        if (var1 is ULong || var2 is ULong) {
            val v1 = toLong(var1, overflowSetting)
            val v2 = toLong(var2, overflowSetting)
            // The safe function allows us to assume that the transfer back to ULong is possible.
            val result = safeComputeLong(v1, v2, operator, true, overflowSetting)
            return result.toULong()
        } else {
            val v1 = toInt(var1, overflowSetting)
            val v2 = toInt(var2, overflowSetting)
            // The safe function allows us to assume that the transfer back to UInt is possible.
            val result = safeComputeInt(v1, v2, operator, true, overflowSetting)
            return result.toUInt()
        }
    }

    // Strings can be combined with any other supported type for operator '+'
    if ((var1 is String || var2 is String) && operator == "+") {
        return var1.toString() + var2.toString()
    }

    if (var1 is Char && operator == "-") {
        if (var2 is Char) {
            return var1 - var2
        } else if (var2 is Int) {
            return var1 - var2
        }
    }

    if (var1 is Char && operator == "+" && var2 is Int) {
        return var1 + var2
    }

    throw Exception("[System] - Error - Could not compute action update expression. The operation '${var1::class} $operator ${var2::class}' is not supported.'")
}

// This function attempts to make a RuleExpression compatible with the variable that needs to be updated.
fun attemptCompatibility(type1 : KClass<*>, type2 : KClass<*>, operator : String) : Any {


    // Taken from the original check. Could be used here.
    //throw Exception("[System] - Error - The type of variable $updateVar is not equal to the type of its action update expression (${updateVar::class} != ${v::class}). " +
    //        "If these types can match, you may override the original variable type (update(<v>, <e>, preserveType = false)). By default types must match.")


    return false
}

interface RuleExpression {


    // The compute function does not only compute the value of the expression, it also performs multiple checks to ensure that the variable
    // can take the result. After running this, you can safely apply the result to the intended variable without extra checks.
    // You might still want to change the result to preserve the type.
    fun compute(state : State) : Any
}

// Think carefully about using this with the incorrect types. It is any for ease of use.
class BasicRuleExpression(val v : Any) : RuleExpression {
    override fun compute(state : State) : Any {
        return v
    }
}

class VariableRuleExpression(val v : Variable, val subsystemName: String) : RuleExpression {
    override fun compute(state : State) : Any {
        return state.getValue(v.name, subsystemName)
    }
}

class VariableBasicRuleExpression(val varName : String, val value : Any, val operator : String, val subsystemName: String) : RuleExpression {
    override fun compute(state : State) : Any {
        return computeExpression(state.getValue(varName, subsystemName), value, operator, state.getOverflowSetting())
    }
}

class RuleExpressionBasicRuleExpression(val expression : RuleExpression, val value : Any, val operator : String) : RuleExpression {
    override fun compute(state : State) : Any {
        return computeExpression(expression.compute(state), value, operator, state.getOverflowSetting())
    }
}

class VariableVariableRuleExpression(val v1 : String, val v2 : String, val operator : String, val subsystemName: String) : RuleExpression {
    override fun compute(state : State) : Any {
        return computeExpression(state.getValue(v1, subsystemName), state.getValue(v2, subsystemName), operator, state.getOverflowSetting())
    }
}

class VariableRuleExpressionRuleExpression(val varName : String, val expression : RuleExpression, val operator : String, val subsystemName: String) : RuleExpression {
    override fun compute(state : State) : Any {
        return computeExpression(state.getValue(varName, subsystemName), expression.compute(state), operator, state.getOverflowSetting())
    }
}

class RuleExpressionRuleExpression(val expr1 : RuleExpression, val expr2 : RuleExpression, val operator : String) : RuleExpression {
    override fun compute(state : State) : Any {
        return computeExpression(expr1.compute(state), expr2.compute(state), operator, state.getOverflowSetting())
    }
}

class RuleConditionBasicRuleExpression(val condition : RuleCondition, val value : String, val operator : String) : RuleExpression {
    override fun compute(state: State): Any {
        return computeExpression(condition.evaluate(state), value, operator, state.getOverflowSetting())
    }
}

class RuleConditionVarRuleExpression(val condition : RuleCondition, val varName : String, val operator: String, val subSystemName: String) : RuleExpression {
    override fun compute(state : State) : Any {
        return computeExpression(condition.evaluate(state), state.getValue(varName, subSystemName), operator, state.getOverflowSetting())
    }
}

class RuleConditionRuleExpressionRuleExpression(val condition : RuleCondition, val expression : RuleExpression, val operator : String) : RuleExpression {
    override fun compute(state: State): Any {
        return computeExpression(condition.evaluate(state), expression.compute(state), operator, state.getOverflowSetting())
    }
}

class RuleUpdate(val updates : Actions) {
}

class SystemRule(val ruleCondition: RuleCondition, val ruleUpdate: RuleUpdate) {
}

class SubSystem(val name : String, val internalVars : MutableList<SubsystemProperty>, val rules : List<SystemRule>) {

}

class ActionsBuilder(val subsystemName: String) {
    private val actions = mutableListOf<UpdateAction>()
    private val selectionBuilders = mutableListOf<SelectBuilder>()

    fun update(varName : String, value : RuleExpression, preserveType : Boolean = true) {
        actions.add(UpdateExpressionAction(varName, value, preserveType))
    }

    fun update(varName : String, value : RuleCondition, preserveType : Boolean = true) {
        actions.add(UpdateConditionAction(varName, value, preserveType))
    }

    fun update(varName : String, value : Variable, preserveType : Boolean = true) {
        update(varName, VariableRuleExpression(value, subsystemName), preserveType)
    }

    fun update(varName : String, value : Number, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), preserveType)
    }

    fun update(varName : String, value : UByte, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), preserveType)
    }

    fun update(varName : String, value : UShort, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), preserveType)
    }

    fun update(varName : String, value : UInt, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), preserveType)
    }

    fun update(varName : String, value : ULong, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), preserveType)
    }

    fun update(varName : String, value : String, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), preserveType)
    }

    fun update(varName : String, value : Char, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), preserveType)
    }

    // Here we pick Condition, because Expressions cannot be a boolean.
    fun update(varName : String, value : Boolean, preserveType : Boolean = true) {
        update(varName, DefaultRuleCondition(value), preserveType)
    }

    fun select(range : IntRange = 1..1, seed : Long? = null, init : SelectBuilder.() -> Unit) {
        val selectBuilder = SelectBuilder(range, seed, subsystemName)
        selectBuilder.init()
        selectionBuilders.add(selectBuilder)
    }

    fun select(amount : Int, seed : Long? = null, init : SelectBuilder.() -> Unit) {
        val selectBuilder = SelectBuilder(amount..amount, seed, subsystemName)
        selectBuilder.init()
        selectionBuilders.add(selectBuilder)
    }

    fun build(): Actions {
        val selections : List<Selection> = selectionBuilders.map { it.build() }
        return Actions(actions, selections)
    }
}

class Actions(val actions : List<UpdateAction>, val selections : List<Selection>)

interface UpdateAction {
    val varName : String
    val update : Any
    val preserveType : Boolean
    val weight : Double
}

class UpdateExpressionAction(override val varName : String, override val update : RuleExpression, override val preserveType : Boolean, override val weight : Double = 1.0) : UpdateAction

class UpdateConditionAction(override val varName : String, override val update : RuleCondition, override val preserveType: Boolean, override val weight : Double = 1.0) : UpdateAction

class StashedUpdate(val varname : String, val computation : Any, val scope : String, val preserveType: Boolean)

class Selection(val range : IntRange, val seed : Long?, val options : MutableList<UpdateAction>) {
    private val random : Random =
        if (seed == null) {
            Random.Default
        } else {
            Random(seed)
        }

    init {

        require(range.last <= options.size) {
            "[System] - Error - Could not parse selection. The range/amount given ($range) exceeds the amount of given updates."
        }

        require(range.first >= 0) {
            "[System] - Error - Could not parse selection. The range/amount given was less than 0."
        }
    }

    fun select() : MutableList<UpdateAction> {
        val actions = mutableListOf<UpdateAction>()
        val amount = range.random(random)
        val remainingOptions = options.toMutableList()

        repeat(amount) {
            val weights = mutableListOf<Double>()
            val totalWeight : Double
            var currentWeight = 0.0

            for (option in remainingOptions) {
                currentWeight += option.weight
                weights.add(currentWeight)
            }
            totalWeight = currentWeight

            val chosenWeight = random.nextDouble() * totalWeight
            val chosenIndex = weights.binarySearch(chosenWeight)
            val actualIndex : Int

            // Transform according to Kotlins negative return
            if (chosenIndex < 0) {
                actualIndex = -(chosenIndex + 1)
            } else {
                actualIndex = chosenIndex
            }

            actions.add(remainingOptions[actualIndex])
            remainingOptions.remove(remainingOptions[actualIndex])

            weights.clear()
        }
        return actions
    }
}

class SelectBuilder(val range : IntRange, val seed : Long?, val subsystemName: String) {
    private val options = mutableListOf<UpdateAction>()

    fun update(varName : String, value : RuleExpression, weight : Double, preserveType : Boolean = true) {
        options.add(UpdateExpressionAction(varName, value, preserveType, weight))
    }

    fun update(varName : String, value : RuleCondition, weight : Double, preserveType : Boolean = true) {
        options.add(UpdateConditionAction(varName, value, preserveType, weight))
    }

    fun update(varName : String, value : Variable, weight : Double, preserveType : Boolean = true) {
        update(varName, VariableRuleExpression(value, subsystemName), weight, preserveType)
    }

    fun update(varName : String, value : Number, weight : Double, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), weight, preserveType)
    }

    fun update(varName : String, value : UByte, weight : Double, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), weight, preserveType)
    }

    fun update(varName : String, value : UShort, weight : Double, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), weight, preserveType)
    }

    fun update(varName : String, value : UInt, weight : Double, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), weight, preserveType)
    }

    fun update(varName : String, value : ULong, weight : Double, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), weight, preserveType)
    }

    fun update(varName : String, value : String, weight : Double, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), weight, preserveType)
    }

    fun update(varName : String, value : Char, weight : Double, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), weight, preserveType)
    }

    // Here we pick Condition, because Expressions cannot be a boolean.
    fun update(varName : String, value : Boolean, weight : Double, preserveType : Boolean = true) {
        update(varName, DefaultRuleCondition(value), weight, preserveType)
    }

    fun build() : Selection{
        return Selection(range, seed, options)
    }
}

class SettingsBuilder() {
    var overflowsettings : Feedback = Feedback.WARNINGS

    fun overflowFeedback(feedback : Feedback) {
        this.overflowsettings = feedback
    }

    fun build() : EmulatorSettings {
        return EmulatorSettings(Settings(overflowsettings))
    }
}

class Settings(val overflowSettings : Feedback)

enum class Feedback {
    NONE, WARNINGS, ERRORS
}
class State(val properties : EmulatorProperties, val system : EmulatorSystem, val settings : Settings) {
    private val environment = mutableMapOf<String, DTProperty>()
    private val subsystemNames = mutableListOf<String>()

    init {
        for (property in properties.observables.observablesList) {
            if (!isInEnvironment(property.getName())) {
                environment[property.getName()] = property
            } else {
                throw Exception("[Properties] - Error - Could not add Observable Property into environment. A duplicate property name was detected (${property.getName()}). " +
                        "There are no duplicate names allowed across any scope.")
            }
        }

        for (property in properties.actuators.actuatorList) {
            if (!isInEnvironment(property.getName())) {
                environment[property.getName()] = property
            } else {
                throw Exception("[Properties] - Error - Could not add Actuator Property into environment. A duplicate property name was detected (${property.getName()}). " +
                        "There are no duplicate names allowed across any scope.")
            }
        }

        for (property in system.sharedInternalVars) {
            if (!isInEnvironment(property.getName())) {
                environment[property.getName()] = property
            } else {
                throw Exception("[System] - Error - Could not add Shared System Variable into environment. A duplicate variable name was detected (${property.getName()}). " +
                        "There are no duplicate names allowed across any scope.")
            }
        }

        for (subsystem in system.subSystems) {
            for (property in subsystem.internalVars) {
                if (!isInEnvironment(property.getName())) {
                    environment[property.getName()] = property
                } else {
                    throw Exception("[System] - Error - Could not add Internal Subsystem Variable into environment. A duplicate variable name was detected (${property.getName()}). " +
                            "There are no duplicate names allowed across any scope.")
                }
            }

            // We may assume there are no duplicate names. A check is performed during the creation of the EmulatorSystem.
            subsystemNames.add(subsystem.name)

        }
    }

    fun isInEnvironment(name : String) : Boolean {
        return environment.containsKey(name)
    }

    fun isInScopedEnvironment(name : String, scope : String) : Boolean {
        if (isInEnvironment(name)) {
            return when (val property = environment[name]!!) {
                is GeneralProperty -> true
                is SystemProperty -> true
                is SubsystemProperty -> {
                    scope == property.getSystemName()
                }
                else -> throw Exception("[State] - Error - Could not verify the scope of variable $name. An incorrect PropertyType was stored in the environment. " +
                        "This is a backend issue.")
            }
        } else {
            throw Exception("[State] - Error - Could not retrieve value of variable $name. There was no definition for this variable.")
        }
    }

    fun getOverflowSetting() : Feedback {
        return settings.overflowSettings
    }

    // This function also checks if there should be access to the property, if not, it should return an error.
    fun getValue(varName : String, scope : String) : Any {
        if (scope in subsystemNames) {
            if (isInScopedEnvironment(varName, scope)) {
                return environment.getValue(varName).getValue()
            } else {
                throw Exception("[State] - Error - Could not retrieve value of variable $varName. This value is unknown in its scope. " +
                        "The referenced variables is likely in another subsystem.")
            }
        } else {
            throw Exception("[State] - Error - Could not retrieve value of variable $varName. An invalid scope was passed on. This is likely a backend issue.")
        }
    }

    // This function also checks if the types match and should be maintained.
    fun setValue(varName : String, value : Any, scope : String, preserveType: Boolean) {
        // This will take care of checking if we can access it in our scope. You cannot access internal variables from
        // other subsystems.
        val currentValue = getValue(varName, scope)

        // We know this exist due to the request above, so we assume not null.
        val property = environment[varName]!!

        if (currentValue::class == value::class) {
            // This uses a reference and changes the original property.
            property.setValue(value)
            println("[State] - Info - Variable $varName was set to value $value.")
        } else {
            // The type of the variable you want to set is different from the type of value you have.
            // We still wish to preserve the type here, so we must adjust it.
            if (preserveType) {
                val adjustedValue = getTypeCompatibleValue(currentValue, value, getOverflowSetting())
                property.setValue(adjustedValue)
                println("[State] - Info - Variable $varName was set to value $adjustedValue.")
            } else {
                // We do not mind it if the type gets overwritten
                property.setValue(value)
                println("[State] - Info - Variable $varName was set to value $value.")
                println("$ORANGE[State] - Warning - The type of variable $varName has changed from '${currentValue::class}' to '${value::class}'.$ENDCOLOR")
            }
        }
    }
}

// Check if type of var2 is compatible with var1 and returns a compatible value to match the type.
fun getTypeCompatibleValue(var1 : Any, var2 : Any, overflowSetting : Feedback) : Any {
    if (isAcceptableType(var2)) {
        if (var1::class == var2::class) {
            println("$ORANGE[State] - Warning - A type compatibility check was performed when it was not required. This is likely a backend error.$ENDCOLOR")
            return var2
        }

        if ((var1 is Number || isUnsigned(var1)) && (var2 is Number || isUnsigned(var2))) {
            if (overflowSetting != Feedback.NONE) {
                val sizeVar1 = getNumberTypeSize(var1)
                val sizeVar2 = getNumberTypeSize(var2)

                // The type can be converted because the target type is wider than the update type
                if (sizeVar1 > sizeVar2) {
                    return convertNumberTypes(var1, var2, true, overflowSetting)
                } else {
                    // The type of the update is smaller than the target, BUT it may still currently have a value that fits
                    // This includes UInt to Int. The Max value of UInt is larger than the Max value of Int.
                    return convertNumberTypes(var1, var2, false, overflowSetting)
                }
            } else {
                // No need to warn for overflows. We just translate the types and whatever happens is accepted.
                // Therefore, we say we checked when in fact, we didn't.
                return convertNumberTypes(var1, var2, true, overflowSetting)
            }
        }

        if (var1 is String) { return var2.toString() }

        throw Exception("[State] - Error - Could not update variable. The $var1 cannot be updated with the $var2 due to a type mismatch.")

    } else {
        throw Exception("[State] - Error - Could not update variable. An invalid type was passed (${var2::class})")
    }
}

fun convertNumberTypes(var1 : Any, var2 : Any, checkedFit : Boolean, overflowSettings: Feedback) : Any {

    if (var2 is Number) {

        if (!checkedFit) {
            val var2Double = var2.toDouble()
            val doesFit = when (var1) {
                is Int -> var2Double <= Int.MAX_VALUE.toDouble() && var2Double >= Int.MIN_VALUE.toDouble()
                is Long -> var2Double <= Long.MAX_VALUE.toDouble() && var2Double >= Long.MIN_VALUE.toDouble()
                is Byte -> var2Double <= Byte.MAX_VALUE.toDouble() && var2Double >= Byte.MIN_VALUE.toDouble()
                is Short -> var2Double <= Short.MAX_VALUE.toDouble() && var2Double >= Short.MIN_VALUE.toDouble()
                is Float -> var2Double <= Float.MAX_VALUE.toDouble() && var2Double >= -Float.MAX_VALUE.toDouble()
                is UInt -> var2Double <= UInt.MAX_VALUE.toDouble() && var2Double >= UInt.MIN_VALUE.toDouble()
                is ULong -> var2Double <= ULong.MAX_VALUE.toDouble() && var2Double >= ULong.MIN_VALUE.toDouble()
                is UByte -> var2Double <= UByte.MAX_VALUE.toDouble() && var2Double >= UByte.MIN_VALUE.toDouble()
                is UShort -> var2Double <= UShort.MAX_VALUE.toDouble() && var2Double >= UShort.MIN_VALUE.toDouble()
                is Double -> true
                else -> throw Exception("[State] - Error - Could not convert type of variable to preserve types (signed fit check). This is likely a backend issue.")
            }

            if (!doesFit) {
                if (overflowSettings == Feedback.ERRORS) {
                    throw Exception("[State] - Error - Could not perform action update ($var1 = $var2). The update value did not fit. " +
                            "This can be avoided by disabling preserveType, disabling overflow errors, or making the value fit.")
                } else {
                    println("$ORANGE[State] - Warning - The update ($var1 = $var2) caused an overflow when converting the type " +
                            "of $var1 (${var1::class}) to the type of $var2 (${var2::class}). " +
                            "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                }
            }
        }

        when (var1) {
            is Int -> return var2.toInt()
            is Long -> return var2.toLong()
            is Double -> {
                if (overflowSettings != Feedback.NONE && abs(var2.toDouble()) > MAX_DOUBLE_PRECISION) {
                    if (overflowSettings == Feedback.ERRORS) {
                        throw Exception("[System] - Error - Could not update variable '$var1 (${var1::class}) with $var2 (${var2::class})'. The type conversion resulted in a loss of precision. " +
                                "The maximum precision of 2e53 was reached (DOUBLE). " +
                                "This can be avoided by disabling preserveType, disabling overflow errors, or making the value fit.")
                    } else {
                        println("$ORANGE[System] - Warning - The update '$var1 (${var1::class}) with $var2 (${var2::class})' resulted in a loss of precision. " +
                                "The maximum precision of 2e53 was reached (DOUBLE). New operations on these values may not be represented correctly. This can be avoided by disabling preserveType.$ENDCOLOR")
                    }
                }
                return var2.toDouble()
            }
            is Float -> {
                if (overflowSettings != Feedback.NONE && abs(var2.toFloat()) > MAX_FLOAT_PRECISION) {
                    if (overflowSettings == Feedback.ERRORS) {
                        throw Exception("[System] - Error - Could not update variable '$var1 (${var1::class}) with $var2 (${var2::class})'. The type conversion resulted in a loss of precision. " +
                                "The maximum precision of 2e24 was reached (FLOAT). " +
                                "This can be avoided by disabling preserveType, disabling overflow errors, or making the value fit.")
                    } else {
                        println("$ORANGE[System] - Warning - The update '$var1 (${var1::class}) with $var2 (${var2::class})' resulted in a loss of precision. " +
                                "The maximum precision of 2e24 was reached (FLOAT). New operations on these values may not be represented correctly. This can be avoided by disabling preserveType.$ENDCOLOR")
                    }
                }
                return var2.toFloat()
            }
            is Byte -> return var2.toByte()
            is Short -> return var2.toShort()
            is UInt -> {
                return when (var2) {
                    is Double -> var2.toUInt()
                    is Float -> var2.toUInt()
                    else -> var2.toLong().toUInt()
                }
            }
            is ULong -> {
                return when (var2) {
                    is Double -> var2.toULong()
                    is Float -> var2.toULong()
                    else -> var2.toLong().toULong()
                }
            }
            is UByte -> {
                return when (var2) {
                    is Double -> var2.toUInt().toUByte()
                    is Float -> var2.toUInt().toUByte()
                    else -> var2.toLong().toUByte()
                }
            }
            is UShort -> {
                return when (var2) {
                    is Double -> var2.toUInt().toUShort()
                    is Float -> var2.toUInt().toUShort()
                    else -> var2.toLong().toUShort()
                }
            }
            else -> throw Exception("[State] - Error - Could not convert type of variable to preserve types (signed translation). This is likely a backend issue.")
        }
    }
    if (isUnsigned(var2)) {
        val var2ULong = when (var2) {
            is UInt -> var2.toULong()
            is ULong -> var2
            is UByte -> var2.toULong()
            is UShort -> var2.toULong()
            else -> throw Exception("[State] - Error - Could not convert type of variable to preserve types (unsigned long conversion). This is likely a backend issue.")
        }

        if (!checkedFit) {
            // It is not needed to check Float and Double, as they will not trigger a fit check.
            val doesFit = when (var1) {
                is UInt -> var2ULong <= UInt.MAX_VALUE
                is UByte -> var2ULong <= UByte.MAX_VALUE
                is UShort -> var2ULong <= UShort.MAX_VALUE
                is Int -> var2ULong <= Int.MAX_VALUE.toULong()
                is Long -> var2ULong <= Long.MAX_VALUE.toULong()
                is Byte -> var2ULong <= Byte.MAX_VALUE.toULong()
                is Short -> var2ULong <= Short.MAX_VALUE.toULong()
                is ULong -> true
                else -> throw Exception("[State] - Error - Could not convert type of variable to preserve types (unsigned fit check). This is likely a backend issue.")
            }
            if (!doesFit) {
                if (overflowSettings == Feedback.ERRORS) {
                    throw Exception("[State] - Error - Could not perform action update ($var1 = $var2). The update value did not fit. " +
                            "This can be avoided by disabling preserveType, disabling overflow errors, or making the value fit.")
                } else {
                    println("$ORANGE[State] - Warning - The update ($var1 = $var2) caused an overflow when converting the type " +
                            "of $var1 (${var1::class}) to the type of $var2 (${var2::class}). " +
                            "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                }
            }
        }

        when (var1) {
            is UInt -> return var2ULong.toUInt()
            is ULong -> return var2ULong
            is UByte -> return var2ULong.toUByte()
            is UShort -> return var2ULong.toUShort()
            is Int -> return var2ULong.toInt()
            is Double -> {
                if (overflowSettings != Feedback.NONE && abs(var2ULong.toDouble()) > MAX_DOUBLE_PRECISION) {
                    if (overflowSettings == Feedback.ERRORS) {
                        throw Exception("[System] - Error - Could not update variable '$var1 (${var1::class}) with $var2 (${var2::class})'. The type conversion resulted in a loss of precision. " +
                                "The maximum precision of 2e53 was reached (DOUBLE). " +
                                "This can be avoided by disabling preserveType, disabling overflow errors, or making the value fit.")
                    } else {
                        println("$ORANGE[System] - Warning - The update '$var1 (${var1::class}) with $var2 (${var2::class})' resulted in a loss of precision. " +
                                "The maximum precision of 2e53 was reached (DOUBLE). New operations on these values may not be represented correctly. This can be avoided by disabling preserveType.$ENDCOLOR")
                    }
                }
                return var2ULong.toDouble()
            }
            is Float -> {
                if (overflowSettings != Feedback.NONE && abs(var2ULong.toFloat()) > MAX_FLOAT_PRECISION) {
                    if (overflowSettings == Feedback.ERRORS) {
                        throw Exception("[System] - Error - Could not update variable '$var1 (${var1::class}) with $var2 (${var2::class})'. The type conversion resulted in a loss of precision. " +
                                "The maximum precision of 2e24 was reached (FLOAT). " +
                                "This can be avoided by disabling preserveType, disabling overflow errors, or making the value fit.")
                    } else {
                        println("$ORANGE[System] - Warning - The update '$var1 (${var1::class}) with $var2 (${var2::class})' resulted in a loss of precision. " +
                                "The maximum precision of 2e24 was reached (FLOAT). New operations on these values may not be represented correctly. This can be avoided by disabling preserveType.$ENDCOLOR")
                    }
                }
                return var2ULong.toFloat()
            }
            is Long -> return var2ULong.toLong()
            is Byte -> return var2ULong.toByte()
            is Short -> return var2ULong.toShort()
        }
    }

    throw Exception("[State] - Error - Could not convert type of variable to preserve types. An invalid types was used. This is likely a backend issue.")
}

// Going from smallest to largest. The order is mixed up intentionally to put (expected) most common ones on top
fun getNumberTypeSize(var1 : Any) : Int {
    return when (var1) {
        is Int, UInt -> 3
        is Double -> 6
        is Float -> 5
        is Long, ULong -> 4
        is Byte, UByte -> 1
        is Short, UShort -> 2
        else -> throw Exception("[State] - Error - Could not check the size of a number type for type preservation. " +
                "The given type was not a number. This is likely a backend error.")
    }
}

//TODO keep up to date with accepted types
fun isAcceptableType(var2 : Any) : Boolean {
    return (var2 is Number || var2 is Boolean || var2 is UInt || var2 is ULong || var2 is UByte || var2 is UShort || var2 is String || var2 is Char)
}

// TODO check if this can be used for all variables to make it more efficient.
// We do not store the value because this is only to have a class for our infix and operator functions
data class Variable(val name : String)

//TODO ensure that you cannot define types that are not accepted
class Observables() {
    internal val observablesList = mutableListOf<GeneralProperty>()

    /**
     * Defines a system variable that can only be observed by external connections.
     * The type is inferred: use type-specific functions if this may cause issues.
     */
    fun observeVar(name : String, value : Any) {
        observablesList.add(GeneralProperty(name, value, true))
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

//TODO ensure that you cannot define types that are not accepted
class Actuators() {
    internal val actuatorList = mutableListOf<GeneralProperty>()

    /**
     * Defines a system variable that can be observed and mutated by external connections.
     * The type is inferred: use type-specific functions if this may cause issues.
     */
    fun actuateVar(name : String, value : Any) {
        actuatorList.add(GeneralProperty(name, value, false))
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

interface DTProperty {
    fun getName() : String
    fun getValue() : Any
    fun setValue(value : Any)
}

class GeneralProperty(name : String, value : Any, val observable : Boolean) : DTProperty {
    private val propertyName = name
    private var propertyValue = value

    override fun getName(): String {
        return propertyName
    }

    override fun getValue(): Any {
        return propertyValue
    }

    // This allows the value to be set to anything, which must be allowed. The state will ensure nothing will be applied
    // that does not fit the property.
    override fun setValue(value: Any) {
        this.propertyValue = value
    }

    fun isObservable() : Boolean {
        return observable
    }
}

class SystemProperty(name : String, value : Any) : DTProperty {
    private val propertyName = name
    private var propertyValue = value

    override fun getName(): String {
        return propertyName
    }

    override fun getValue(): Any {
        return propertyValue
    }

    // This allows the value to be set to anything, which must be allowed. The state will ensure nothing will be applied
    // that does not fit the property.
    override fun setValue(value: Any) {
        this.propertyValue = value
    }
}

class SubsystemProperty(name : String, value : Any, systemName : String) : DTProperty {
    private val propertyName = name
    private var propertyValue = value
    private val propertySystemName = systemName

    override fun getName(): String {
        return propertyName;
    }

    override fun getValue(): Any {
        return propertyValue
    }

    // This allows the value to be set to anything, which must be allowed. The state will ensure nothing will be applied
    // that does not fit the property.
    override fun setValue(value: Any) {
        this.propertyValue = value
    }

    fun getSystemName() : String {
        return propertySystemName;
    }
}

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