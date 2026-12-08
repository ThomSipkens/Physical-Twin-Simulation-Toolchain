package com.github.ThomSipkens.protocols.websockets

import com.github.ThomSipkens.protocols.SocketIOComponent
import com.github.ThomSipkens.util.DSLTag
import com.github.ThomSipkens.util.ENDCOLOR
import com.github.ThomSipkens.util.ORANGE

@DSLTag
sealed interface SocketIOProtocol {
    fun local(appendix : String, customPort : Int)
    fun custom(customUrl : String, customPort : Int)
    fun input(inputEvent : String)
    fun output(outputEvent : String)
}

internal class SocketIOBuilder(val name : String) : SocketIOProtocol {
    private var url : String = "ws://localhost:3000/hal"
    private var port : Int = 3000
    private var inputEvent : String = "inputUpdate"
    private var outputEvent : String = "outputUpdate"

    override fun local(appendix: String, customPort: Int) {
        val trimmedAppendix = appendix.trimStart('/')
        url = "ws://localhost:$customPort/$trimmedAppendix"
        port = customPort
    }

    override fun custom(customUrl: String, customPort: Int) {
        if (":$customPort" in customUrl) {
            url = customUrl
            port = customPort
        } else {
            println("$ORANGE [SocketIO] - Warning - $customPort does not match with $customUrl - Using default local server (ws://localhost:3000/hal).$ENDCOLOR")
            url = "ws://localhost:3000/hal"
            port = 3000
        }
    }

    override fun input(inputEvent : String) {
        if (!inputEvent.isEmpty()) {
            this.inputEvent = inputEvent
        } else {
            println("$ORANGE [SocketIO] - Warning - inputEvent is empty - Using default value (inputUpdate).$ENDCOLOR")
            this.inputEvent = "inputUpdate"
        }
    }

    override fun output(outputEvent : String) {
        if (!outputEvent.isEmpty()) {
            this.outputEvent = outputEvent
        } else {
            println("$ORANGE [SocketIO] - Warning - outputEvent is empty - Using default value (outputUpdate).$ENDCOLOR")
            this.outputEvent = "outputUpdate"
        }
    }

    fun build() : SocketIOComponent = SocketIOComponent(name, url, port, inputEvent, outputEvent)
}