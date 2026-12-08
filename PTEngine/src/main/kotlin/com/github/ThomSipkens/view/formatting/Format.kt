package com.github.ThomSipkens.view.formatting

import com.github.ThomSipkens.simulator.usecase.UseCaseComponent
import com.github.ThomSipkens.protocols.MQTTComponent
import com.github.ThomSipkens.protocols.OPCUAComponent
import com.github.ThomSipkens.protocols.SocketIOComponent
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
import com.github.ThomSipkens.system.rules.conditions.NotVariableCondition
import com.github.ThomSipkens.system.rules.conditions.VariableBasicCondition
import com.github.ThomSipkens.system.rules.conditions.VariableExpressionCondition
import com.github.ThomSipkens.system.rules.conditions.VariableVariableCondition

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

// Function to create a string out of the use case component to pop up as a model view

fun formatModel(useCase : UseCaseComponent) : List<String>{
    val formattedList = mutableListOf<String>()

    // Protocols
    if (useCase.protocols.isEmpty()) {
        formattedList.add("Protocols Disabled")
        formattedList.add(" ")
    } else {
        useCase.protocols.forEach {
            when (it) {
                is MQTTComponent -> {
                    formattedList.add("MQTT Protocol '${it.name}':")
                    formattedList.add("   - host:  ${it.host}")
                    formattedList.add("   - port:  ${it.port}")
                    formattedList.add("   - topic:  ${it.topic}")
                    formattedList.add(" ")
                }
                is WebSocketComponent -> {
                    formattedList.add("WebSocket Protocol '${it.name}':")
                    formattedList.add("   - type:  ${it.type}")
                    formattedList.add("   - url:  ${it.url}")
                    formattedList.add("   - start delay:  ${it.startDelay}")
                    formattedList.add("   - JSON cooldown:  ${it.jsonCooldown}")
                    formattedList.add(" ")
                }
                is SocketIOComponent -> {
                    formattedList.add("SocketIO Protocol '${it.name}':")
                    formattedList.add("   - url:  ${it.url}")
                    formattedList.add("   - input event:  ${it.inputEvent}")
                    formattedList.add("   - output event:  ${it.outputEvent}")
                    formattedList.add(" ")
                }
                is OPCUAComponent -> {
                    formattedList.add("OPC-UA Protocol '${it.name}':")
                    formattedList.add("   - url:  ${it.url}")
                    formattedList.add("   - input node:  ${it.inputNode}")
                    formattedList.add("   - output node:  ${it.outputNode}")
                    formattedList.add(" ")
                }
            }
        }
    }

    // System Variables
    formattedList.add("System Variables:")
    useCase.system.systemVariables.forEach {
        formattedList.add("   - ${it.name}:  ${it.value}   [${it.value::class.simpleName}] (${it.cooldown} ms)")
    }
    if (useCase.system.systemVariables.isEmpty()) { formattedList.add("   - None") }
    formattedList.add(" ")

    // Subsystems
    useCase.system.subSystems.forEach {
        formattedList.add("Subsystem ${it.name}:")

        // Subsystem Variables
        formattedList.add("   Subsystem ${it.name} Variables:")
        it.subsystemVariables.forEach { ivar ->
            formattedList.add("      - ${ivar.name}:  ${ivar.value}   [${ivar.value::class.simpleName}] (${ivar.cooldown} ms)")
        }
        if (it.subsystemVariables.isEmpty()) { formattedList.add("      - None") }
        formattedList.add(" ")

        // Subsystem Rules
        formattedList.add("   Subsystem ${it.name} Rules:")
        var i = 1
        it.rules.rules.forEach { rule ->
            formattedList.add("      - Rule ${it.name}($i) (${rule.cooldown} ms): ")
            formattedList.add("       if:")
            formattedList.add("         ${formatCondition(rule.condition.condition)}")
            if (rule.action.actions.isNotEmpty()) {
                formattedList.add("       then update:")
                rule.action.actions.forEach { action ->
                    when (action) {
                        is ConditionAction -> {
                            formattedList.add("         ${action.varName} -> ${formatCondition(action.update)}")
                        }
                        is ExpressionAction -> {
                            formattedList.add("         ${action.varName} -> ${formatExpression(action.update)}")
                        }
                    }
                }
            }

            if (rule.action.selections.isNotEmpty()) {
                rule.action.selections.forEach { selection ->
                    formattedList.add("       then select ${formatRange(selection.range)} from:")
                    selection.options.forEach { option ->
                        when (option) {
                            is ConditionAction -> {
                                formattedList.add("         ${option.varName} -> ${formatCondition(option.update)}   [weight: ${option.weight}]")
                            }
                            is ExpressionAction -> {
                                formattedList.add("         ${option.varName} -> ${formatExpression(option.update)}   [weight: ${option.weight}]")
                            }
                        }
                    }
                }
            }

            if (rule.action.actions.isEmpty() && rule.action.selections.isEmpty()) {
                formattedList.add("       No state updates")
            }

            i++
            formattedList.add(" ")
        }
        if (it.rules.rules.isEmpty()) {
            formattedList.add("      - None")
            formattedList.add(" ")
        }
    }

    // Settings
    formattedList.add("Overflow Feedback Settings:  ${useCase.settings.overflowSettings.toString().lowercase().replaceFirstChar { first -> first.uppercase() }}")

    return formattedList.toList()
}

private fun formatCondition(condition : Condition) : String {
    when (condition) {
        is DefaultCondition -> {
            if (condition.result) {
                return "true"
            }
            return "false"
        }
        is NotVariableCondition -> {
            return "${condition.varName} is false"
        }
        is NotConditionCondition -> {
            return "${formatCondition(condition.condition)} is false"
        }
        is VariableBasicCondition -> {
            return "${condition.varName} ${formatOperator(condition.operator)} ${condition.targetValue}"
        }
        is VariableVariableCondition -> {
            return "${condition.varName1} ${formatOperator(condition.operator)} ${condition.varName2}"
        }
        is VariableExpressionCondition -> {
            return "${condition.varName} ${formatOperator(condition.operator)} ${formatExpression(condition.expression)}"
        }
        is ExpressionExpressionCondition -> {
            return "${formatExpression(condition.expression1)} ${formatOperator(condition.operator)} ${formatExpression(condition.expression2)}"
        }
        is ExpressionBasicCondition -> {
            return "${formatExpression(condition.expression)} ${formatOperator(condition.operator)} ${condition.targetValue}"
        }
        is ConditionBoolCondition -> {
            return "${formatCondition(condition.condition)} ${formatOperator(condition.operator)} ${condition.targetValue}"
        }
        is ConditionVariableCondition -> {
            return "${condition.varName} ${formatOperator(condition.operator)} ${formatCondition(condition.condition)}"
        }
        is ConditionExpressionCondition -> {
            return "${formatCondition(condition.condition)} ${formatOperator(condition.operator)} ${formatExpression(condition.expression)}"
        }
        is ConditionConditionCondition -> {
            return "${formatCondition(condition.condition1)} ${formatOperator(condition.operator)} ${formatCondition(condition.condition2)}"
        }
    }
}

private fun formatExpression(expression : Expression) : String {
    when (expression) {
        is DefaultExpression -> {
            return "${expression.v}"
        }
        is VariableExpression -> {
            return expression.v.name
        }
        is VariableBasicExpression -> {
            return "${expression.varName} ${expression.operator} ${expression.value}"
        }
        is ExpressionBasicExpression -> {
            return "${formatExpression(expression.expression)} ${expression.operator} ${expression.value}"
        }
        is VariableVariableExpression -> {
            return "${expression.varName1} ${expression.operator} ${expression.varName2}"
        }
        is VariableExpressionExpression -> {
            return "${expression.varName} ${expression.operator} ${formatExpression(expression.expression)}"
        }
        is ExpressionExpressionExpression -> {
            return "${formatExpression(expression.expr1)} ${expression.operator} ${formatExpression(expression.expr2)}"
        }
        is ConditionStringExpression -> {
            return "${formatCondition(expression.condition)} ${expression.operator} ${expression.value}"
        }
        is ConditionVariableExpression -> {
            return "${formatCondition(expression.condition)} ${expression.operator} ${expression.varName}"
        }
        is ConditionExpressionExpression -> {
            return "${formatCondition(expression.condition)} ${expression.operator} ${formatExpression(expression.expression)}"
        }
    }
}

private fun formatOperator(operator : String) : String {
    return when (operator) {
        "eq" -> "is"
        "neq" -> "is not"
        "geq" -> ">="
        "leq" -> "<="
        "gt" -> ">"
        "lt" -> "<"
        "and" -> "and"
        "or" -> "or"
        else -> operator
    }
}

private fun formatRange(range : IntRange) : String {
    if (range.first == range.last) {
        return range.first.toString()
    }
    return "${range.first} to ${range.last}"
}