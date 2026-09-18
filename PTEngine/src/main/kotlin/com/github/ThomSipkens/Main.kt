package com.github.ThomSipkens

import com.github.ThomSipkens.Update.StashedUpdate
import com.github.ThomSipkens.Update.compute
import com.github.ThomSipkens.Update.select
import com.github.ThomSipkens.util.ENDCOLOR
import com.github.ThomSipkens.util.RED
import com.github.ThomSipkens.emulator.EmulatorComponent
import com.github.ThomSipkens.state.State
import com.github.ThomSipkens.system.rules.actions.ConditionAction
import com.github.ThomSipkens.system.rules.actions.ExpressionAction
import com.github.ThomSipkens.util.ORANGE

import io.ktor.server.engine.*
import io.ktor.server.cio.CIO as ServerCIO
import io.ktor.server.routing.*
import io.ktor.server.websocket.webSocket
import io.ktor.server.websocket.WebSockets as ServerWebSockets
import io.ktor.server.application.install
import io.ktor.server.websocket.DefaultWebSocketServerSession

import io.ktor.client.plugins.websocket.WebSockets as ClientWebSockets
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO as ClientCIO
import io.ktor.client.plugins.websocket.webSocket as clientWebSocket

import io.ktor.websocket.Frame
import io.ktor.websocket.readText

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.consumeEach
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import java.io.File
import java.util.Collections
import kotlin.collections.forEach
import kotlin.system.exitProcess
import kotlin.time.Duration.Companion.milliseconds

fun main(args: Array<String>) {
    /*require(args.isNotEmpty()) {
        throw Exception("$RED[Engine] - Error - Could not start the engine. A file path is required as an argument.")
    }
    val filePath : String = args[0]
    println("Starting to read Emulator file")
    val emulator : EmulatorComponent = readEmulator(args[0])
    println("Finished reading Emulator file")

    println("Starting Emulator")
    startEmulator(emulator)*/
}


