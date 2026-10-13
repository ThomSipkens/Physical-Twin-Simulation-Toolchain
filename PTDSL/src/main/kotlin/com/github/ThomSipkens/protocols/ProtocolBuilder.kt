package com.github.ThomSipkens.protocols

import com.github.ThomSipkens.util.DSLTag
import com.github.ThomSipkens.protocols.mqtt.MQTTBuilder
import com.github.ThomSipkens.protocols.mqtt.MQTTProtocol
import com.github.ThomSipkens.protocols.websockets.WebsocketBuilder
import com.github.ThomSipkens.protocols.websockets.WebsocketProtocol
import java.lang.Exception

@DSLTag
sealed interface Protocols {
    fun MQTT(name : String, init : MQTTProtocol.() -> Unit)
    fun websocket(name : String, init : WebsocketProtocol.() -> Unit)
}

internal class ProtocolBuilder : Protocols {
    val mqttBuilders = mutableListOf<MQTTBuilder>()
    val websocketBuilders = mutableListOf<WebsocketBuilder>()

    override fun MQTT(name : String, init: MQTTProtocol.() -> Unit) {
        val mqttBuilder = MQTTBuilder(name)
        mqttBuilder.init()
        mqttBuilders.add(mqttBuilder)
    }

    override fun websocket(name : String, init: WebsocketProtocol.() -> Unit) {
        val websocketBuilder = WebsocketBuilder(name)
        websocketBuilder.init()
        websocketBuilders.add(websocketBuilder)
    }

    fun build() : List<ProtocolComponent> {
        val foundNames = mutableListOf<String>()
        for (builder in mqttBuilders) {
            if (foundNames.contains(builder.name)) {
                throw Exception("[system] - Error - Could not register MQTT Protocol ${builder.name}. A duplicate protocol name was detected.")
            }
            foundNames.add(builder.name)
        }

        for (builder in websocketBuilders) {
            if (foundNames.contains(builder.name)) {
                throw Exception("[system] - Error - Could not register Websocket Protocol ${builder.name}. A duplicate protocol name was detected.")
            }
            foundNames.add(builder.name)
        }

        return mqttBuilders.map { it.build() } + websocketBuilders.map { it.build() }
    }
}