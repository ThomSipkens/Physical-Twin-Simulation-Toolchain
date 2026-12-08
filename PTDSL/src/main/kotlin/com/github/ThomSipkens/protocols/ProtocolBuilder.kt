package com.github.ThomSipkens.protocols

import com.github.ThomSipkens.util.DSLTag
import com.github.ThomSipkens.protocols.mqtt.MQTTBuilder
import com.github.ThomSipkens.protocols.mqtt.MQTTProtocol
import com.github.ThomSipkens.protocols.opcua.OPCUABuilder
import com.github.ThomSipkens.protocols.opcua.OPCUAProtocol
import com.github.ThomSipkens.protocols.websockets.SocketIOBuilder
import com.github.ThomSipkens.protocols.websockets.SocketIOProtocol
import com.github.ThomSipkens.protocols.websockets.WebsocketBuilder
import com.github.ThomSipkens.protocols.websockets.WebsocketProtocol
import java.lang.Exception

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

@DSLTag
sealed interface Protocols {
    fun MQTT(name : String, init : MQTTProtocol.() -> Unit)
    fun websocket(name : String, init : WebsocketProtocol.() -> Unit)
    fun socketIO(name : String, init : SocketIOProtocol.() -> Unit)
    fun OPCUA(name : String, init : OPCUAProtocol.() -> Unit)
}

// Build a list of Protocol components
internal class ProtocolBuilder : Protocols {
    val mqttBuilders = mutableListOf<MQTTBuilder>()
    val websocketBuilders = mutableListOf<WebsocketBuilder>()
    val socketIOBuilders = mutableListOf<SocketIOBuilder>()
    val opcuaBuilders = mutableListOf<OPCUABuilder>()

    // Create an MQTT component
    override fun MQTT(name : String, init: MQTTProtocol.() -> Unit) {
        val mqttBuilder = MQTTBuilder(name)
        mqttBuilder.init()
        mqttBuilders.add(mqttBuilder)
    }

    // Create a websocket component
    override fun websocket(name : String, init: WebsocketProtocol.() -> Unit) {
        val websocketBuilder = WebsocketBuilder(name)
        websocketBuilder.init()
        websocketBuilders.add(websocketBuilder)
    }

    // Create a SocketIO component
    override fun socketIO(name : String, init: SocketIOProtocol.() -> Unit) {
        val socketIOBuilder = SocketIOBuilder(name)
        socketIOBuilder.init()
        socketIOBuilders.add(socketIOBuilder)
    }

    // Create an OPC-UA component
    override fun OPCUA(name : String, init: OPCUAProtocol.() -> Unit) {
        val opcuaBuilder = OPCUABuilder(name)
        opcuaBuilder.init()
        opcuaBuilders.add(opcuaBuilder)
    }

    // Build and check for duplicate names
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

        for (builder in socketIOBuilders) {
            if (foundNames.contains(builder.name)) {
                throw Exception("[system] - Error - Could not register SocketIO Protocol ${builder.name}. A duplicate protocol name was detected.")
            }
            foundNames.add(builder.name)
        }

        for (builder in opcuaBuilders) {
            if (foundNames.contains(builder.name)) {
                throw Exception("[system] - Error - Could not register OPC-UA Protocol ${builder.name}. A duplicate protocol name was detected.")
            }
            foundNames.add(builder.name)
        }

        return mqttBuilders.map { it.build() } + websocketBuilders.map { it.build() } + socketIOBuilders.map { it.build() } + opcuaBuilders.map { it.build() }
    }
}