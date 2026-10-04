package com.github.ThomSipkens.engine.log

import com.github.ThomSipkens.engine.util.BLUE
import com.github.ThomSipkens.engine.util.ENDCOLOR
import com.github.ThomSipkens.engine.util.GREEN
import com.github.ThomSipkens.engine.util.ORANGE
import com.github.ThomSipkens.engine.util.PURPLE
import com.github.ThomSipkens.engine.util.RED
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object Log {
    private val privateFlow = MutableSharedFlow<String>(extraBufferCapacity = 50)
    private val privateFlowProtocol = MutableSharedFlow<String>(extraBufferCapacity = 50)
    val flow = privateFlow.asSharedFlow()
    val protocolFlow = privateFlowProtocol.asSharedFlow()
    const val size = 100

    fun addToLog(message : String, type : LogType) {
        when (type) {
            LogType.INFO -> {
                println("$BLUE[INFO] $message$ENDCOLOR")
                privateFlow.tryEmit("[INFO] $message")
            }
            LogType.WARNING -> {
                println("$ORANGE[WARNING] $message$ENDCOLOR")
                privateFlow.tryEmit("[WARNING] $message")
            }
            LogType.ERROR -> {
                println("$RED[ERROR] $message$ENDCOLOR")
                privateFlow.tryEmit("[ERROR] $message")
            }
            LogType.MQTT -> {
                println("$GREEN[MQTT] $message$ENDCOLOR")
                privateFlowProtocol.tryEmit("[MQTT] $message")
            }
            LogType.WEBSOCKET -> {
                println("$PURPLE[WEBSOCKET] $message$ENDCOLOR]")
                privateFlowProtocol.tryEmit("[WEBSOCKET] $message")
            }
        }
    }

    fun addEmptyLineToLog() {
        println("")
        privateFlow.tryEmit(" ")
    }
}