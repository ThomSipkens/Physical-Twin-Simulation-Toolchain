package com.github.ThomSipkens.protocols.websockets

import com.github.ThomSipkens.util.DSLTag
import com.github.ThomSipkens.util.ENDCOLOR
import com.github.ThomSipkens.util.ORANGE
import com.github.ThomSipkens.protocols.WebSocketComponent

@DSLTag
sealed interface WebsocketProtocol {
    fun local(appendix : String, customPort : Int)
    fun custom(customUrl : String, customPort : Int)
    fun cooldown(cooldown : Long)
}

internal class WebsocketBuilder(val name : String) : WebsocketProtocol {
    private var url : String = "ws://localhost:8080/test"
    private var port : Int = 8080
    private var cooldown : Long = 5000L

    override fun local(appendix: String, customPort: Int) {
        url = "ws://localhost:$customPort/$appendix"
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

    override fun cooldown(cooldown: Long) {
        this.cooldown = cooldown
    }

    fun build() : WebSocketComponent = WebSocketComponent(name, url, port, cooldown)
}