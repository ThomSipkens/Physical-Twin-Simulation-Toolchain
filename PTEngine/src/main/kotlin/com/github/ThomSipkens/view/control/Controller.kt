package com.github.ThomSipkens.view.control

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.github.ThomSipkens.engine.Engine
import com.github.ThomSipkens.engine.log.Log
import com.github.ThomSipkens.engine.log.LogType
import com.github.ThomSipkens.protocols.MQTTComponent
import com.github.ThomSipkens.protocols.WebSocketComponent
import com.github.ThomSipkens.system.rules.actions.ConditionAction
import com.github.ThomSipkens.system.rules.actions.ConditionExpressionExpression
import com.github.ThomSipkens.system.rules.actions.ConditionStringExpression
import com.github.ThomSipkens.system.rules.actions.ConditionVariableExpression
import com.github.ThomSipkens.system.rules.actions.DefaultExpression
import com.github.ThomSipkens.system.rules.actions.Expression
import com.github.ThomSipkens.system.rules.actions.ExpressionAction
import com.github.ThomSipkens.system.rules.actions.ExpressionBasicExpression
import com.github.ThomSipkens.system.rules.actions.ExpressionExpressionExpression
import com.github.ThomSipkens.system.rules.actions.VariableBasicExpression
import com.github.ThomSipkens.system.rules.actions.VariableExpression
import com.github.ThomSipkens.system.rules.actions.VariableExpressionExpression
import com.github.ThomSipkens.system.rules.actions.VariableVariableExpression
import com.github.ThomSipkens.system.rules.conditions.Condition
import com.github.ThomSipkens.system.rules.conditions.ConditionBoolCondition
import com.github.ThomSipkens.system.rules.conditions.ConditionConditionCondition
import com.github.ThomSipkens.system.rules.conditions.ConditionExpressionCondition
import com.github.ThomSipkens.system.rules.conditions.ConditionVariableCondition
import com.github.ThomSipkens.system.rules.conditions.DefaultCondition
import com.github.ThomSipkens.system.rules.conditions.ExpressionBasicCondition
import com.github.ThomSipkens.system.rules.conditions.ExpressionExpressionCondition
import com.github.ThomSipkens.system.rules.conditions.NotConditionCondition
import com.github.ThomSipkens.system.rules.conditions.NotExpressionCondition
import com.github.ThomSipkens.system.rules.conditions.NotVariableCondition
import com.github.ThomSipkens.system.rules.conditions.VariableBasicCondition
import com.github.ThomSipkens.system.rules.conditions.VariableExpressionCondition
import com.github.ThomSipkens.system.rules.conditions.VariableVariableCondition
import com.github.ThomSipkens.view.formatting.formatModel

class Controller {
    private val engine : Engine = Engine()

    val read get() = engine.read
    val currentUseCase get() = engine.currentUsecase
    val useCases get() = engine.useCases
    val currentState get() = engine.currentState
    val currentFileName get() = engine.currentFileName
    val currentEmulator get() = engine.currentEmulator
    var refresh by mutableStateOf(false)
    var refreshProtocol by mutableStateOf(false)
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

    fun getFormattedModel() : List<String> {
        val emulator = currentEmulator
        val useCaseName = currentUseCase
        val formattedList = mutableListOf<String>()

        if (emulator == null) {
            Log.addToLog("[Model] - Could not show model. No emulator has been loaded. Please try again.", LogType.ERROR)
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