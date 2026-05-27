package com.github.ThomSipkens

import com.hivemq.client.mqtt.mqtt3.Mqtt3Client
import com.hivemq.client.mqtt.mqtt3.message.publish.Mqtt3Publish
import java.nio.charset.StandardCharsets

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
fun main() {
    val emulator = buildEmulator {
        protocol {
            broker = "default"
            topic = "sipkens/thesis/topics/test"
            payload = true
        }
    }

    emulator.run()
}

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