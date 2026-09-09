package com.github.ThomSipkens.protocols

import com.github.ThomSipkens.protocols.mqtt.BrokerComponent
import com.github.ThomSipkens.protocols.mqtt.PayloadComponent
import kotlinx.serialization.Serializable

@Serializable
sealed interface ProtocolComponent {
    val type : ProtocolType
}

@Serializable
data class MQTTComponent(val broker : BrokerComponent, val payload : PayloadComponent, override val type: ProtocolType = ProtocolType.MQTT) : ProtocolComponent

@Serializable
data class WebSocketComponent(val url : String, val port : Int, val cooldown: Long, override val type: ProtocolType = ProtocolType.WEBSOCKET) : ProtocolComponent