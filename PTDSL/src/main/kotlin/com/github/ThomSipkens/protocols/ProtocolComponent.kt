package com.github.ThomSipkens.protocols

import com.github.ThomSipkens.protocols.mqtt.BrokerComponent
import com.github.ThomSipkens.protocols.mqtt.PayloadComponent
import com.github.ThomSipkens.protocols.websockets.WebsocketType
import kotlinx.serialization.Serializable

@Serializable
sealed interface ProtocolComponent {
    val name : String
}

@Serializable
data class MQTTComponent(override val name : String, val broker : BrokerComponent, val payload : PayloadComponent) : ProtocolComponent

@Serializable
data class WebSocketComponent(override val name : String, val type : WebsocketType, val url : String, val port : Int, val startDelay : Long, val jsonCooldown : Long) : ProtocolComponent

@Serializable
data class SocketIOComponent(override val name : String, val url : String, val port : Int, val inputEvent : String, val outputEvent : String) : ProtocolComponent