package com.github.ThomSipkens.engine.Update

import com.github.ThomSipkens.engine.state.State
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

fun compute(expression : Expression, state : State) : Any {
    return when (expression) {
        is DefaultExpression -> expression.v
        is VariableExpression -> state.getValue(expression.v.name, expression.subsystemName)
        is VariableBasicExpression -> computeExpression(state.getValue(expression.varName, expression.subsystemName), expression.value, expression.operator, state.getOverflowSetting())
        is ExpressionBasicExpression -> computeExpression(compute(expression.expression, state), expression.value, expression.operator, state.getOverflowSetting())
        is VariableVariableExpression -> computeExpression(state.getValue(expression.varName1, expression.subsystemName), state.getValue(expression.varName2, expression.subsystemName), expression.operator, state.getOverflowSetting())
        is VariableExpressionExpression -> computeExpression(state.getValue(expression.varName, expression.subsystemName), compute(expression.expression, state), expression.operator, state.getOverflowSetting())
        is ExpressionExpressionExpression -> computeExpression(compute(expression.expr1, state), compute(expression.expr2, state), expression.operator, state.getOverflowSetting())
        is ConditionStringExpression -> computeExpression(compute(expression.condition, state), expression.value, expression.operator, state.getOverflowSetting())
        is ConditionVariableExpression -> computeExpression(compute(expression.condition, state), state.getValue(expression.varName, expression.subSystemName), expression.operator, state.getOverflowSetting())
        is ConditionExpressionExpression -> computeExpression(compute(expression.condition, state), compute(expression.expression, state), expression.operator, state.getOverflowSetting())
    }
}

fun compute(condition : Condition, state : State) : Boolean{
    return when (condition) {
        is DefaultCondition -> condition.result
        is NotVariableCondition -> {
            val value = state.getValue(condition.varName, condition.subsystemName)
            if (value is Boolean) {
                !value
            }
            throw Exception("[System] - Error - Could not evaluate 'NOT(Variable)'. The input variable of the function was not a Boolean.")
        }
        is NotExpressionCondition -> {
            val value = compute(condition.expression, state)
            if (value is Boolean) {
                !value
            }
            throw Exception("[System] - Error - Could not evaluate 'NOT(Expression)'. The input expression did not result in a Boolean.")
        }
        is NotConditionCondition -> !compute(condition.condition, state)
        is VariableBasicCondition -> evaluateCondition(state.getValue(condition.varName, condition.subsystemName), condition.targetValue, condition.typeSensitive, condition.operator)
        is VariableVariableCondition -> evaluateCondition(state.getValue(condition.varName1, condition.subsystemName), state.getValue(condition.varName2,condition.subsystemName), condition.typeSensitive, condition.operator)
        is VariableExpressionCondition -> evaluateCondition(state.getValue(condition.varName, condition.subsystemName), compute(condition.expression, state), condition.typeSensitive, condition.operator)
        is ExpressionExpressionCondition -> evaluateCondition(compute(condition.expression1, state), compute(condition.expression2, state), condition.typeSensitive, condition.operator)
        is ExpressionBasicCondition -> evaluateCondition(compute(condition.expression, state), condition.targetValue, condition.typeSensitive, condition.operator)
        is ConditionBoolCondition -> evaluateCondition(compute(condition.condition, state), condition.targetValue, condition.typeSensitive, condition.operator)
        is ConditionVariableCondition -> evaluateCondition(compute(condition.condition, state), state.getValue(condition.varName, condition.subsystemName), condition.typeSensitive, condition.operator)
        is ConditionExpressionCondition -> evaluateCondition(compute(condition.condition, state), compute(condition.expression, state), condition.typeSensitive, condition.operator)
        is ConditionConditionCondition -> evaluateCondition(compute(condition.condition1, state), compute(condition.condition2, state), condition.typeSensitive, condition.operator)
    }
}