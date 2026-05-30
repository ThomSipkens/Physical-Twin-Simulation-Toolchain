package com.github.thomSipkens

import com.hivemq.client.mqtt.mqtt3.Mqtt3Client
import com.hivemq.client.mqtt.mqtt3.message.publish.Mqtt3Publish
import java.nio.charset.StandardCharsets
import java.util.Properties
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/*
class Emulator(val protocol : Protocol) {

    fun run() {
        if (protocol is MQTTProtocol) {
            var host = "Null"
            var port = -1

            if (protocol.broker == "default") {
                host = "broker.hivemq.com"
                port = 1883
            }

            val client = Mqtt3Client.builder()
                .identifier("tester-${java.util.UUID.randomUUID()}")
                .serverHost(host)
                .serverPort(port)
                .buildBlocking()

            println("Connecting...")
            client.connect()
            println("Connected!")

            client.toAsync().subscribeWith()
                .topicFilter(protocol.topic)
                .callback { publish: Mqtt3Publish ->
                    val msg = String(publish.payloadAsBytes, StandardCharsets.UTF_8)
                    println("Received: $msg")
                }
                .send()

            println("Subscribed! Sending test...")

            client.publishWith()
                .topic(protocol.topic)
                .payload(protocol.payload.toString().toByteArray())
                .send()

            Thread.sleep(5000)
            client.disconnect()
        }
    }
}

class ProtocolBuilder() {

    var broker = "null"
    var topic = "sipkens/thesis/topics"
    var payload : Any = -1

    fun build() : Protocol {
        return MQTTProtocol(broker, topic, payload)
    }
}

class EmulatorBuilder {

    private val protocolBuilder : ProtocolBuilder = ProtocolBuilder()

    fun protocol(init : ProtocolBuilder.() -> Unit) {protocolBuilder.init() }

    fun build() : Emulator {
        return Emulator(this.protocolBuilder.build())
    }
}

fun buildEmulator(init : EmulatorBuilder.()->Unit) : Emulator {
    val builder = EmulatorBuilder()
    builder.init()
    return builder.build()
}




open class Protocol(val type : ProtocolType) {

}

class MQTTProtocol(val broker : String, val topic : String, val payload : Any) : Protocol(ProtocolType.MQTT) {

}

enum class ProtocolType {
    MQTT
}
*/

class DTEmulator(val properties : EmulatorProperties, val protocol : EmulatorProtocol, val system : EmulatorSystem) {

    fun start() {
        val TOPIC = "sipkens/DSL/test"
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

    fun observeVar(name : String, value : Any) {
        observablesList.add(DTProperty(name, value, true))
    }

    //TODO, add functions for separate types. This is to avoid inference if that may not be appropriate.
}

class Actuators() {
    internal val actuatorList = mutableListOf<DTProperty>()

    fun actuateVar(name : String, value : Any) {
        actuatorList.add(DTProperty(name, value, false))
    }

    //TODO, add functions for separate types. This is to avoid inference if that may not be appropriate.
}

data class DTProperty(val name : String, val value : Any, val observable : Boolean)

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

