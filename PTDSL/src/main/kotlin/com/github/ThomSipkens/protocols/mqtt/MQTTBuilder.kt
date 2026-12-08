package com.github.ThomSipkens.protocols.mqtt

import com.github.ThomSipkens.util.DSLTag
import com.github.ThomSipkens.protocols.MQTTComponent
import com.github.ThomSipkens.util.ENDCOLOR
import com.github.ThomSipkens.util.ORANGE

@DSLTag
sealed interface MQTTProtocol {
    fun public()
    fun custom(host : String, port : Int)
    fun topic(topic : String)
}

internal class MQTTBuilder(val name : String) : MQTTProtocol {
    private var host : String = "broker.hivemq.com"
    private var port : Int = 1883
    private var topic : String = "physicalTwinSimulator/mqtt"

    override fun public() {
        host = "broker.hivemq.com"
        port = 1883
    }

    override fun custom(host: String, port: Int) {
        this.host = host
        this.port = port
    }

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