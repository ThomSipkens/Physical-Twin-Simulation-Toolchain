package com.github.ThomSipkens.system.rules.actions

import com.github.ThomSipkens.system.rules.Variable
import com.github.ThomSipkens.system.rules.conditions.Condition

sealed interface Expression

// Think carefully about using this with the incorrect types. It is any for ease of use.
data class DefaultExpression(val v : Any) : Expression

data class VariableExpression(val v : Variable, val subsystemName: String) : Expression

data class VariableBasicExpression(val varName : String, val value : Any, val operator : String, val subsystemName: String) : Expression

data class ExpressionBasicExpression(val expression : Expression, val value : Any, val operator : String) : Expression

data class VariableVariableExpression(val varName1 : String, val varName2 : String, val operator : String, val subsystemName: String) : Expression

data class VariableExpressionExpression(val varName : String, val expression : Expression, val operator : String, val subsystemName: String) : Expression

data class ExpressionExpressionExpression(val expr1 : Expression, val expr2 : Expression, val operator : String) : Expression

data class ConditionStringExpression(val condition : Condition, val value : String, val operator : String) : Expression

class ConditionVariableExpression(val condition : Condition, val varName : String, val operator: String, val subSystemName: String) : Expression

class ConditionExpressionExpression(val condition : Condition, val expression : Expression, val operator : String) : Expression