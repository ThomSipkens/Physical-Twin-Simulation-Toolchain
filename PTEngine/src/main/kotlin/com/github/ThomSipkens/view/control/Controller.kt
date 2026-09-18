package com.github.ThomSipkens.view.control

import com.github.ThomSipkens.engine.Engine

class Controller {
    private val engine : Engine = Engine()

    fun loadEmulator(filePath : String) {
        engine.readEmulator(filePath)
    }
}