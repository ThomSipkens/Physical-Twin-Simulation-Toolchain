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
import com.github.ThomSipkens.system.rules.conditions.NotVariableCondition
import com.github.ThomSipkens.system.rules.conditions.VariableBasicCondition
import com.github.ThomSipkens.system.rules.conditions.VariableExpressionCondition
import com.github.ThomSipkens.system.rules.conditions.VariableVariableCondition

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

// Compute an expression
fun compute(expression : Expression, state : State) : Any? {
    return try {
        computeRecursive(expression, state)
    } catch (_ : PTException) {
        null
    }
}

// Go through the expression tree. Inverted expressions are inverted here
private fun computeRecursive(expression : Expression, state : State) : Any {
    return when (expression) {
        is DefaultExpression -> expression.v
        is VariableExpression -> state.getValue(expression.v.name, expression.subsystemName) ?: throw PTException()
        is VariableBasicExpression -> {
            if (!expression.inverted) {
                computeExpression(
                    state.getValue(expression.varName, expression.subsystemName) ?: throw PTException(),
                    expression.value,
                    expression.operator,
                    state.getOverflowSetting()
                ) ?: throw PTException()

            } else {
                computeExpression(
                    expression.value,
                    state.getValue(expression.varName, expression.subsystemName) ?: throw PTException(),
                    expression.operator,
                    state.getOverflowSetting()
                ) ?: throw PTException()
            }

        }
        is ExpressionBasicExpression -> {
            if (!expression.inverted) {
                computeExpression(
                    computeRecursive(expression.expression, state),
                    expression.value,
                    expression.operator,
                    state.getOverflowSetting()
                ) ?: throw PTException()
            } else {
                computeExpression(
                    expression.value,
                    computeRecursive(expression.expression, state),
                    expression.operator,
                    state.getOverflowSetting()
                ) ?: throw PTException()
            }
        }
        is VariableVariableExpression -> {
            if (!expression.inverted) {
                computeExpression(
                    state.getValue(expression.varName1, expression.subsystemName) ?: throw PTException(),
                    state.getValue(expression.varName2, expression.subsystemName) ?: throw PTException(),
                    expression.operator,
                    state.getOverflowSetting()
                ) ?: throw PTException()
            } else {
                computeExpression(
                    state.getValue(expression.varName2, expression.subsystemName) ?: throw PTException(),
                    state.getValue(expression.varName1, expression.subsystemName) ?: throw PTException(),
                    expression.operator,
                    state.getOverflowSetting()
                ) ?: throw PTException()
            }
        }
        is VariableExpressionExpression -> {
            if (!expression.inverted) {
                computeExpression(
                    state.getValue(expression.varName, expression.subsystemName) ?: throw PTException(),
                    computeRecursive(expression.expression, state),
                    expression.operator,
                    state.getOverflowSetting()
                ) ?: throw PTException()
            } else {
                computeExpression(
                    computeRecursive(expression.expression, state),
                    state.getValue(expression.varName, expression.subsystemName) ?: throw PTException(),
                    expression.operator,
                    state.getOverflowSetting()
                ) ?: throw PTException()
            }
        }
        is ExpressionExpressionExpression -> {
            if (!expression.inverted) {
                computeExpression(
                    computeRecursive(expression.expr1, state),
                    computeRecursive(expression.expr2, state),
                    expression.operator,
                    state.getOverflowSetting()
                ) ?: throw PTException()
            } else {
                computeExpression(
                    computeRecursive(expression.expr2, state),
                    computeRecursive(expression.expr1, state),
                    expression.operator,
                    state.getOverflowSetting()
                ) ?: throw PTException()
            }
        }
        is ConditionStringExpression -> {
            if (!expression.inverted) {
                computeExpression(
                    computeRecursive(expression.condition, state, expression.condition.typeSensitive),
                    expression.value,
                    expression.operator,
                    state.getOverflowSetting()
                ) ?: throw PTException()
            } else {
                computeExpression(
                    expression.value,
                    computeRecursive(expression.condition, state, expression.condition.typeSensitive),
                    expression.operator,
                    state.getOverflowSetting()
                ) ?: throw PTException()
            }
        }
        is ConditionVariableExpression -> {
            if (!expression.inverted) {
                computeExpression(
                    computeRecursive(expression.condition, state, expression.condition.typeSensitive),
                    state.getValue(expression.varName, expression.subSystemName) ?: throw PTException(),
                    expression.operator,
                    state.getOverflowSetting()
                ) ?: throw PTException()
            } else {
                computeExpression(
                    state.getValue(expression.varName, expression.subSystemName) ?: throw PTException(),
                    computeRecursive(expression.condition, state, expression.condition.typeSensitive),
                    expression.operator,
                    state.getOverflowSetting()
                ) ?: throw PTException()
            }
        }
        is ConditionExpressionExpression -> {
            if (!expression.inverted) {
                computeExpression(
                    computeRecursive(expression.condition, state, expression.condition.typeSensitive),
                    computeRecursive(expression.expression, state),
                    expression.operator,
                    state.getOverflowSetting()
                ) ?: throw PTException()
            } else {
                computeExpression(
                    computeRecursive(expression.expression, state),
                    computeRecursive(expression.condition, state, expression.condition.typeSensitive),
                    expression.operator,
                    state.getOverflowSetting()
                ) ?: throw PTException()
            }
        }
    }
}

// Compute a condition
fun compute(condition : Condition, state : State, typeSensitive : Boolean = false) : Boolean? {
    return try {
        computeRecursive(condition, state, typeSensitive)
    } catch (_ : PTException) {
        null
    }
}

// Go through the expression tree. Inverted conditions are inverted here
private fun computeRecursive(condition : Condition, state :State, typeSensitive: Boolean) : Boolean {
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
        is NotConditionCondition -> !computeRecursive(condition.condition, state, typeSensitive)
        is VariableBasicCondition -> {
            if (!condition.inverted) {
                evaluateCondition(
                    state.getValue(condition.varName, condition.subsystemName) ?: throw PTException(),
                    condition.targetValue,
                    typeSensitive,
                    condition.operator
                ) ?: throw PTException()
            } else {
                evaluateCondition(
                    condition.targetValue,
                    state.getValue(condition.varName, condition.subsystemName) ?: throw PTException(),
                    typeSensitive,
                    condition.operator
                ) ?: throw PTException()
            }
        }
        is VariableVariableCondition -> {
            if (!condition.inverted) {
                evaluateCondition(
                    state.getValue(condition.varName1, condition.subsystemName) ?: throw PTException(),
                    state.getValue(condition.varName2, condition.subsystemName) ?: throw PTException(),
                    typeSensitive,
                    condition.operator
                ) ?: throw PTException()
            } else {
                evaluateCondition(
                    state.getValue(condition.varName2, condition.subsystemName) ?: throw PTException(),
                    state.getValue(condition.varName1, condition.subsystemName) ?: throw PTException(),
                    typeSensitive,
                    condition.operator
                ) ?: throw PTException()
            }
        }
        is VariableExpressionCondition -> {
            if (!condition.inverted) {
                evaluateCondition(
                    state.getValue(condition.varName, condition.subsystemName) ?: throw PTException(),
                    computeRecursive(condition.expression, state),
                    typeSensitive,
                    condition.operator
                ) ?: throw PTException()
            } else {
                evaluateCondition(
                    computeRecursive(condition.expression, state),
                    state.getValue(condition.varName, condition.subsystemName) ?: throw PTException(),
                    typeSensitive,
                    condition.operator
                ) ?: throw PTException()
            }
        }
        is ExpressionExpressionCondition -> {
            if (!condition.inverted) {
                evaluateCondition(
                    computeRecursive(condition.expression1, state),
                    computeRecursive(condition.expression2, state),
                    typeSensitive,
                    condition.operator
                ) ?: throw PTException()
            } else {
                evaluateCondition(
                    computeRecursive(condition.expression2, state),
                    computeRecursive(condition.expression1, state),
                    typeSensitive,
                    condition.operator
                ) ?: throw PTException()
            }
        }
        is ExpressionBasicCondition -> {
            if (!condition.inverted) {
                evaluateCondition(
                    computeRecursive(condition.expression, state),
                    condition.targetValue,
                    typeSensitive,
                    condition.operator
                ) ?: throw PTException()
            } else {
                evaluateCondition(
                    condition.targetValue,
                    computeRecursive(condition.expression, state),
                    typeSensitive,
                    condition.operator
                ) ?: throw PTException()
            }
        }
        is ConditionBoolCondition -> {
            if (!condition.inverted) {
                evaluateCondition(
                    computeRecursive(condition.condition, state, typeSensitive),
                    condition.targetValue,
                    typeSensitive,
                    condition.operator
                ) ?: throw PTException()
            } else {
                evaluateCondition(
                    condition.targetValue,
                    computeRecursive(condition.condition, state, typeSensitive),
                    typeSensitive,
                    condition.operator
                ) ?: throw PTException()
            }
        }
        is ConditionVariableCondition -> {
            if (!condition.inverted) {
                evaluateCondition(
                    computeRecursive(condition.condition, state, typeSensitive),
                    state.getValue(condition.varName, condition.subsystemName) ?: throw PTException(),
                    typeSensitive,
                    condition.operator
                ) ?: throw PTException()
            } else {
                evaluateCondition(
                    state.getValue(condition.varName, condition.subsystemName) ?: throw PTException(),
                    computeRecursive(condition.condition, state, typeSensitive),
                    typeSensitive,
                    condition.operator
                ) ?: throw PTException()
            }
        }
        is ConditionExpressionCondition -> {
            if (!condition.inverted) {
                evaluateCondition(
                    computeRecursive(condition.condition, state, typeSensitive),
                    computeRecursive(condition.expression, state),
                    typeSensitive,
                    condition.operator
                ) ?: throw PTException()
            } else {
                evaluateCondition(
                    computeRecursive(condition.expression, state),
                    computeRecursive(condition.condition, state, typeSensitive),
                    typeSensitive,
                    condition.operator
                ) ?: throw PTException()
            }
        }
        is ConditionConditionCondition -> {
            if (!condition.inverted) {
                evaluateCondition(
                    computeRecursive(condition.condition1, state, typeSensitive),
                    computeRecursive(condition.condition2, state, typeSensitive),
                    typeSensitive,
                    condition.operator
                ) ?: throw PTException()
            } else {
                evaluateCondition(
                    computeRecursive(condition.condition2, state, typeSensitive),
                    computeRecursive(condition.condition1, state, typeSensitive),
                    typeSensitive,
                    condition.operator
                ) ?: throw PTException()
            }
        }
    }
}