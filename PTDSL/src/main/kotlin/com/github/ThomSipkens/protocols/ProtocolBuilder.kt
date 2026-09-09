package com.github.ThomSipkens.protocols

import com.github.ThomSipkens.Util.DSLTag
import com.github.ThomSipkens.protocols.mqtt.MQTTBuilder
import com.github.ThomSipkens.protocols.mqtt.MQTTProtocol
import com.github.ThomSipkens.protocols.websockets.WebsocketBuilder
import com.github.ThomSipkens.protocols.websockets.WebsocketProtocol

@DSLTag
sealed interface Protocols {
    fun MQTT(init : MQTTProtocol.() -> Unit)
    fun websocket(init : WebsocketProtocol.() -> Unit)
}

internal class ProtocolBuilder : Protocols {
    val mqttProtocolList = mutableListOf<MQTTBuilder>()
    val websocketProtocolList = mutableListOf<WebsocketBuilder>()

    override fun MQTT(init: MQTTProtocol.() -> Unit) {
        val mqttBuilder = MQTTBuilder()
        mqttBuilder.init()
        mqttProtocolList.add(mqttBuilder)
    }

    override fun websocket(init: WebsocketProtocol.() -> Unit) {
        val websocketBuilder = WebsocketBuilder()
        websocketBuilder.init()
        websocketProtocolList.add(websocketBuilder)
    }

    fun build() : List<ProtocolComponent> = mqttProtocolList.map { it.build() } + websocketProtocolList.map { it.build() }
}