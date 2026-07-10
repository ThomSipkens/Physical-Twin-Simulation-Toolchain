package com.github.thomSipkens.protocols.websockets

import com.github.thomSipkens.protocols.WebSocketProtocol

class WebSocketBuilder() {
    var url : String = "ws://localhost:8080/test"
    var port : Int = 8080
    var cooldown : Long = 5000L

    fun local(appendix : String, customPort : Int) {
        url = "ws://localhost:$customPort/$appendix"
        port = customPort
    }

    fun custom(customUrl : String, customPort : Int) {
        if (":$customPort" in customUrl) {
            url = customUrl
            port = customPort
        } else {
            println("$customPort does not match with $customUrl - Using default local server (ws://localhost:8080/test)")
        }
    }

    fun cooldown(cooldown : Long) {
        this.cooldown = cooldown
    }

    fun build() : WebSocketProtocol {
        return WebSocketProtocol(url, port, cooldown)
    }
}