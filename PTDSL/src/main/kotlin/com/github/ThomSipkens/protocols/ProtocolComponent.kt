package com.github.ThomSipkens.protocols

import com.github.ThomSipkens.protocols.websockets.WebsocketType
import kotlinx.serialization.Serializable

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

@Serializable
sealed interface ProtocolComponent {
    val name : String
}

@Serializable
data class MQTTComponent(override val name : String, val host : String, val port : Int, val topic : String) : ProtocolComponent

@Serializable
data class OPCUAComponent(override val name: String, val url: String, val inputNode: String, val outputNode: String) : ProtocolComponent

@Serializable
data class WebSocketComponent(override val name : String, val type : WebsocketType, val url : String, val port : Int, val startDelay : Long, val jsonCooldown : Long) : ProtocolComponent

@Serializable
data class SocketIOComponent(override val name : String, val url : String, val port : Int, val inputEvent : String, val outputEvent : String) : ProtocolComponent