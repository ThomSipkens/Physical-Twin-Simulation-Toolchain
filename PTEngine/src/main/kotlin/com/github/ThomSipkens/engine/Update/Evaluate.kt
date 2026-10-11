package com.github.ThomSipkens.engine.Update

import com.github.ThomSipkens.engine.log.Log
import com.github.ThomSipkens.engine.log.LogType
import com.github.ThomSipkens.engine.state.State
import com.github.ThomSipkens.engine.util.PTException
import com.github.ThomSipkens.system.rules.actions.ConditionExpressionExpression
import com.github.ThomSipkens.system.rules.actions.ConditionStringExpression
import com.github.ThomSipkens.system.rules.actions.ConditionVariableExpression
import com.github.ThomSipkens.system.rules.actions.DefaultExpression
import com.github.ThomSipkens.system.rules.actions.Expression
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

fun compute(expression : Expression, state : State) : Any? {
    return try {
        computeRecursive(expression, state)
    } catch (_ : PTException) {
        null
    }
}

private fun computeRecursive(expression : Expression, state : State) : Any {
    return when (expression) {
        is DefaultExpression -> expression.v
        is VariableExpression -> state.getValue(expression.v.name, expression.subsystemName) ?: throw PTException()
        is VariableBasicExpression -> computeExpression(state.getValue(expression.varName, expression.subsystemName) ?: throw PTException(), expression.value, expression.operator, state.getOverflowSetting()) ?: throw PTException()
        is ExpressionBasicExpression -> computeExpression(computeRecursive(expression.expression, state), expression.value, expression.operator, state.getOverflowSetting()) ?: throw PTException()
        is VariableVariableExpression -> computeExpression(state.getValue(expression.varName1, expression.subsystemName) ?: throw PTException(), state.getValue(expression.varName2, expression.subsystemName) ?: throw PTException(), expression.operator, state.getOverflowSetting()) ?: throw PTException()
        is VariableExpressionExpression -> computeExpression(state.getValue(expression.varName, expression.subsystemName) ?: throw PTException(), computeRecursive(expression.expression, state), expression.operator, state.getOverflowSetting()) ?: throw PTException()
        is ExpressionExpressionExpression -> computeExpression(computeRecursive(expression.expr1, state), computeRecursive(expression.expr2, state), expression.operator, state.getOverflowSetting()) ?: throw PTException()
        is ConditionStringExpression -> computeExpression(computeRecursive(expression.condition, state), expression.value, expression.operator, state.getOverflowSetting()) ?: throw PTException()
        is ConditionVariableExpression -> computeExpression(computeRecursive(expression.condition, state), state.getValue(expression.varName, expression.subSystemName) ?: throw PTException(), expression.operator, state.getOverflowSetting()) ?: throw PTException()
        is ConditionExpressionExpression -> computeExpression(computeRecursive(expression.condition, state), computeRecursive(expression.expression, state), expression.operator, state.getOverflowSetting()) ?: throw PTException()
    }
}

fun compute(condition : Condition, state : State) : Boolean? {
    return try {
        computeRecursive(condition, state)
    } catch (_ : PTException) {
        null
    }
}

private fun computeRecursive(condition : Condition, state :State) : Boolean {
    return when (condition) {
        is DefaultCondition -> condition.result
        is NotVariableCondition -> {
            val value = state.getValue(condition.varName, condition.subsystemName) ?: throw PTException()
            if (value is Boolean) {
                !value
            } else {
                Log.addToLog("[System] - Could not evaluate 'NOT(Variable)'. The input variable of the function was not a Boolean.", LogType.ERROR)
                throw PTException()
            }

        }
        is NotExpressionCondition -> {
            val value = compute(condition.expression, state)
            if (value is Boolean) {
                !value
            } else {
                Log.addToLog("[System] - Could not evaluate 'NOT(Expression)'. The input expression did not result in a Boolean.", LogType.ERROR)
                throw PTException()
            }

        }
        is NotConditionCondition -> !computeRecursive(condition.condition, state)
        is VariableBasicCondition -> evaluateCondition(state.getValue(condition.varName, condition.subsystemName) ?: throw PTException(), condition.targetValue, condition.typeSensitive, condition.operator) ?: throw PTException()
        is VariableVariableCondition -> evaluateCondition(state.getValue(condition.varName1, condition.subsystemName) ?: throw PTException(), state.getValue(condition.varName2,condition.subsystemName) ?: throw PTException(), condition.typeSensitive, condition.operator) ?: throw PTException()
        is VariableExpressionCondition -> evaluateCondition(state.getValue(condition.varName, condition.subsystemName) ?: throw PTException(), computeRecursive(condition.expression, state), condition.typeSensitive, condition.operator) ?: throw PTException()
        is ExpressionExpressionCondition -> evaluateCondition(computeRecursive(condition.expression1, state), computeRecursive(condition.expression2, state), condition.typeSensitive, condition.operator) ?: throw PTException()
        is ExpressionBasicCondition -> evaluateCondition(computeRecursive(condition.expression, state), condition.targetValue, condition.typeSensitive, condition.operator) ?: throw PTException()
        is ConditionBoolCondition -> evaluateCondition(computeRecursive(condition.condition, state), condition.targetValue, condition.typeSensitive, condition.operator) ?: throw PTException()
        is ConditionVariableCondition -> evaluateCondition(computeRecursive(condition.condition, state), state.getValue(condition.varName, condition.subsystemName) ?: throw PTException(), condition.typeSensitive, condition.operator) ?: throw PTException()
        is ConditionExpressionCondition -> evaluateCondition(computeRecursive(condition.condition, state), computeRecursive(condition.expression, state), condition.typeSensitive, condition.operator) ?: throw PTException()
        is ConditionConditionCondition -> evaluateCondition(computeRecursive(condition.condition1, state), computeRecursive(condition.condition2, state), condition.typeSensitive, condition.operator) ?: throw PTException()
    }
}