package com.github.ThomSipkens.view.control

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.github.ThomSipkens.engine.Engine

class Controller {
    private val engine : Engine = Engine()

    val read get() = engine.read
    val currentUseCase get() = engine.currentUsecase
    val useCases get() = engine.useCases
    val currentState get() = engine.currentState
    val currentFileName get() = engine.currentFileName
    var refresh by mutableStateOf(false)
    var showModel by mutableStateOf(false)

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

    fun swapUsecase(name : String) {
        engine.swapUsecase(name)
    }

    fun toggleModel() {
        showModel = !showModel
    }

    fun clearLogView() {
        refresh = !refresh
    }
}