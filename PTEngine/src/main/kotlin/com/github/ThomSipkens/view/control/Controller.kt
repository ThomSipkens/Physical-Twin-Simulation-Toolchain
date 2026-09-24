package com.github.ThomSipkens.view.control

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.github.ThomSipkens.engine.Engine

class Controller {
    private val engine : Engine = Engine()
    var loaded by mutableStateOf(false)
        private set

    val currentState get() = engine.currentState

    fun loadEmulator(filePath : String) {
        engine.readEmulator(filePath)
        loaded = true
    }

    fun startEmulator() {
        engine.startEmulator()
    }
}