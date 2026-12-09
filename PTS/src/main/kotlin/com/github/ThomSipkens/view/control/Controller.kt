package com.github.ThomSipkens.view.control

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.github.ThomSipkens.engine.Engine
import com.github.ThomSipkens.engine.log.Log
import com.github.ThomSipkens.engine.log.LogType
import com.github.ThomSipkens.view.formatting.formatModel

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

class Controller {
    // The one instance of the engine
    private val engine : Engine = Engine()

    // Variables to obtain the information from the engine and to provide information to the view
    val read get() = engine.read
    val currentUseCase get() = engine.currentUsecase
    val useCases get() = engine.useCases
    val currentState get() = engine.currentState
    val currentFileName get() = engine.currentFileName
    val currentSimulator get() = engine.currentSimulator
    var refresh by mutableStateOf(false)
    var refreshProtocol by mutableStateOf(false)
    var showModel by mutableStateOf(false)

    fun loadSimulator(filePath : String) {
        engine.readSimulator(filePath)
    }

    fun startSimulator() {
        engine.startSimulator()
    }

    fun stopSimulator() {
        engine.stopSimulator()
    }

    fun pauseSimulator() {
        engine.pauseSimulator()
    }

    fun swapUsecase(name : String) {
        engine.swapUsecase(name)
    }

    fun toggleModel() {
        showModel = !showModel
    }

    fun closeModel() {
        showModel = false
    }

    fun clearLogView() {
        refresh = !refresh
    }

    fun clearProtocolLogView() {
        refreshProtocol = !refreshProtocol
    }

    fun setVariable(varName : String, value : String) {
        engine.updateVariable(varName, value)
    }

    fun makeVisible(varName : String, protocolName : String) {
        engine.makeVisible(varName, protocolName)
    }

    fun makeInvisible(varName : String, protocolName : String) {
        engine.makeInvisible(varName, protocolName)
    }

    fun makeMutable(varName : String, protocolName : String) {
        engine.makeMutable(varName, protocolName)
    }

    fun makeImmutable(varName : String, protocolName : String) {
        engine.makeImmutable(varName, protocolName)
    }

    fun updateCooldown(varName : String, cooldown : String) {
        engine.updateCooldown(varName, cooldown)
    }

    fun getProtocolNames() : Set<String> {
        return engine.getProtocolNames()
    }

    // Function to create the lines for the model popup
    fun getFormattedModel() : List<String> {
        val simulator = currentSimulator
        val useCaseName = currentUseCase
        val formattedList = mutableListOf<String>()

        if (simulator == null) {
            Log.addToLog("[Model] - Could not show model. No simulator has been loaded. Please try again.", LogType.ERROR)
            formattedList.add("Unknown Model")
            return formattedList
        }

        if (useCaseName == null) {
            Log.addToLog("[Model] - Could not show model. The use-case is unknown. Please try again.", LogType.ERROR)
            formattedList.add("Unknown Use-case")
            return formattedList
        }

        val useCase = engine.getUsecase(useCaseName)

        if (useCase == null) {
            // The function to obtain the use-case already adds errors to the log.
            formattedList.add("Unknown UseCase")
            return formattedList
        }

        return formatModel(useCase)
    }


}