package com.github.thomSipkens.protocols

import com.github.thomSipkens.Broker
import com.github.thomSipkens.Payload
import com.github.thomSipkens.ProtocolType

sealed interface Protocol {
    val type : ProtocolType
}

data class MQTTProtocol(val broker : Broker, val payload : Payload, override val type: ProtocolType = ProtocolType.MQTT) : Protocol

data class WebSocketProtocol(val url : String, val port : Int, val cooldown: Long, override val type: ProtocolType = ProtocolType.WEBSOCKET) : Protocol