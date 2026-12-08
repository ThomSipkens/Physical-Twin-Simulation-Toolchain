package com.github.ThomSipkens.protocols.mqtt

import com.github.ThomSipkens.util.DSLTag
import com.github.ThomSipkens.protocols.MQTTComponent
import com.github.ThomSipkens.util.ENDCOLOR
import com.github.ThomSipkens.util.ORANGE

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

@DSLTag
sealed interface MQTTProtocol {
    fun public()
    fun custom(host : String, port : Int)
    fun topic(topic : String)
}

// Build an MQTT-client component
internal class MQTTBuilder(val name : String) : MQTTProtocol {
    private var host : String = "broker.hivemq.com"
    private var port : Int = 1883
    private var topic : String = "physicalTwinSimulator/mqtt"

    // Use a public broker from the package
    override fun public() {
        host = "broker.hivemq.com"
        port = 1883
    }

    // Use a custom broken
    override fun custom(host: String, port: Int) {
        this.host = host
        this.port = port
    }

    // Set the topic
    override fun topic(topic: String) {
        if (topic.isEmpty()) {
            println("$ORANGE [Websocket] - Warning - Topic is empty. Using the default topic (physicalTwinSimulator/mqtt).$ENDCOLOR")
            this.topic = "physicalTwinSimulator/mqtt"
        } else {
            this.topic = topic.trimStart('/').trimEnd('/')
        }
    }

    fun build() : MQTTComponent {
        return MQTTComponent(name, host, port, topic)
    }
}