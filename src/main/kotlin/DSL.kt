package com.github.thomSipkens

import com.hivemq.client.mqtt.mqtt3.Mqtt3Client
import com.hivemq.client.mqtt.mqtt3.message.publish.Mqtt3Publish
import java.nio.charset.StandardCharsets
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class DTEmulator(val properties : EmulatorProperties, val protocol : EmulatorProtocol, val system : EmulatorSystem) {

    fun start() {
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
        }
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

    fun MQTT(init : MQTTBuilder.() -> Unit) {
        mqttBuilder.init()
    }

    fun build() : EmulatorProtocol {
        return EmulatorProtocol(mqttBuilder.build())
    }
}

class SystemBuilder() {
    fun build() : EmulatorSystem {
        return EmulatorSystem()
    }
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

enum class ProtocolType {
    MQTT
}

class BrokerBuilder {
    var host : String = "broker.hivemq.com"
    var port : Int = 1883

    fun default() {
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

