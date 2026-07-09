package com.github.thomSipkens.protocols

import com.github.thomSipkens.MQTTBuilder
import com.github.thomSipkens.ProtocolType
import com.github.thomSipkens.WebSocketBuilder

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