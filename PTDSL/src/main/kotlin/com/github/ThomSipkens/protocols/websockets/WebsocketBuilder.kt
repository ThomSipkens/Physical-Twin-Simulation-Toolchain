package com.github.ThomSipkens.protocols.websockets

import com.github.ThomSipkens.util.DSLTag
import com.github.ThomSipkens.util.ENDCOLOR
import com.github.ThomSipkens.util.ORANGE
import com.github.ThomSipkens.protocols.WebSocketComponent

@DSLTag
sealed interface WebsocketProtocol {
    fun local(appendix : String, customPort : Int)
    fun custom(customUrl : String, customPort : Int)
    fun type(type : WebsocketType)
    fun jsoncooldown(jsonCooldown : Long)
    fun delay(delay : Long)
}

internal class WebsocketBuilder(val name : String) : WebsocketProtocol {
    private var url : String = "ws://localhost:8080/"
    private var port : Int = 8080
    private var type : WebsocketType = WebsocketType.CLIENT
    private var jsonCooldown : Long = 1000
    private var delay : Long = 0

    override fun local(appendix: String, customPort: Int) {
        url = "ws://localhost:$customPort/${appendix.trimStart('/').trimStart('\\')}/"
        port = customPort
    }

    override fun custom(customUrl: String, customPort: Int) {
        if (":$customPort" in customUrl) {
            url = customUrl
            port = customPort
        } else {
            println("$ORANGE [Websocket] - Warning - does not match with $customUrl - Using default local server (ws://localhost:8080/test)$ENDCOLOR")
        }
    }

    override fun type(type : WebsocketType) {
        this.type = type
    }

    override fun delay(delay : Long) {
        if (delay < 0) {
            println("$ORANGE [Websocket] - Warning - Delay is negative. Pick a delay >= 0. Delay was set to 0.$ENDCOLOR")
            this.delay = 0
        } else {
            this.delay = delay
        }
    }

    override fun jsoncooldown(jsonCooldown: Long) {
        if (jsonCooldown < 50) {
            println("$ORANGE [Websocket] - Warning - Cooldown is too low. Pick at least 50 ms. Delay was set to 1000 ms.$ENDCOLOR")
            this.jsonCooldown = 1000
        } else {
            this.jsonCooldown = jsonCooldown
        }
    }

    fun build() : WebSocketComponent = WebSocketComponent(name, type, url, port, delay, jsonCooldown)
}