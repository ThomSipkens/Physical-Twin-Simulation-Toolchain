package com.github.ThomSipkens.engine.log

import com.github.ThomSipkens.engine.util.BLUE
import com.github.ThomSipkens.engine.util.ENDCOLOR
import com.github.ThomSipkens.engine.util.GREEN
import com.github.ThomSipkens.engine.util.ORANGE
import com.github.ThomSipkens.engine.util.PURPLE
import com.github.ThomSipkens.engine.util.RED
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

// Singleton, everything in the project can access it and print something to a log. The correct log is chosen based
// on the log type. All protocols go into the protocolFlow. All other logs go into the regular flow.
// Log is printed both in the view through emit and in console.
object Log {
    private val privateFlow = MutableSharedFlow<String>(extraBufferCapacity = 50)
    private val privateFlowProtocol = MutableSharedFlow<String>(extraBufferCapacity = 50)
    val flow = privateFlow.asSharedFlow()
    val protocolFlow = privateFlowProtocol.asSharedFlow()
    const val size = 256

    fun addToLog(message : String, type : LogType) {
        val time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
        when (type) {
            LogType.INFO -> {
                println("$BLUE[INFO] $message$ENDCOLOR")
                privateFlow.tryEmit("$time [INFO] $message")
            }
            LogType.WARNING -> {
                println("$ORANGE[WARNING] $message$ENDCOLOR")
                privateFlow.tryEmit("$time [WARNING] $message")
            }
            LogType.ERROR -> {
                println("$RED[ERROR] $message$ENDCOLOR")
                privateFlow.tryEmit("$time [ERROR] $message")
            }
            LogType.MQTT -> {
                println("$GREEN[MQTT] $message$ENDCOLOR")
                privateFlowProtocol.tryEmit("$time [MQTT] $message")
            }
            LogType.WEBSOCKET -> {
                println("$PURPLE[WEBSOCKET] $message$ENDCOLOR")
                privateFlowProtocol.tryEmit("$time [WEBSOCKET] $message")
            }
            LogType.SOCKETIO -> {
                println("$PURPLE[SOCKETIO] $message$ENDCOLOR")
                privateFlowProtocol.tryEmit("$time [SOCKETIO] $message")
            }
            LogType.OPCUA -> {
                println("$PURPLE[OPCUA] $message$ENDCOLOR")
                privateFlowProtocol.tryEmit("$time [OPCUA] $message")
            }
        }
    }
}