package com.github.ThomSipkens.view.control

import com.github.ThomSipkens.engine.Engine

class Controller {
    private val engine : Engine = Engine()

    val read get() = engine.read
    val currentState get() = engine.currentState

    fun loadEmulator(filePath : String) {
        engine.readEmulator(filePath)
    }

    fun startEmulator() {
        engine.startEmulator()
    }

    fun stopEmulator() {
        engine.stopEmulator()
    }

    fun pauseEmulator() {
        engine.pauseEmulator()
    }
}