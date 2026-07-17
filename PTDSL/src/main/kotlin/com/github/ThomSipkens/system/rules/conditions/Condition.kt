package com.github.ThomSipkens.system.rules.conditions

import com.github.ThomSipkens.system.rules.actions.Expression

sealed interface Condition {
    var typeSensitive : Boolean
}

data class DefaultCondition(val result : Boolean, override var typeSensitive: Boolean = false) : Condition

data class NotVariableCondition(val varName : String, val subsystemName: String, override var typeSensitive: Boolean = false) : Condition

data class NotExpressionCondition(val expression : Expression, override var typeSensitive: Boolean = false) : Condition

data class NotConditionCondition(val condition : Condition, override var typeSensitive: Boolean = false) : Condition

data class VariableBasicCondition(val varName : String, val targetValue : Any, val subsystemName: String, val operator : String, override var typeSensitive: Boolean = false) : Condition

data class VariableVariableCondition(val varName1 : String, val varName2 : String, val subsystemName : String, val operator : String, override var typeSensitive: Boolean = false) : Condition

data class VariableExpressionCondition(val varName : String, val expression : Expression, val subsystemName : String, val operator : String, override var typeSensitive: Boolean = false) : Condition

data class ExpressionExpressionCondition(val expression1 : Expression, val expression2 : Expression, val operator : String, override var typeSensitive: Boolean = false) : Condition

data class ExpressionBasicCondition(val expression : Expression, val targetValue : Any, val operator : String, override var typeSensitive: Boolean = false) : Condition

data class ConditionBoolCondition(val condition : Condition, val targetValue : Boolean, val operator : String, override var typeSensitive: Boolean = false) : Condition

data class ConditionVariableCondition(val condition : Condition, val varName : String, val operator : String, val subsystemName : String, override var typeSensitive: Boolean = false) : Condition

data class ConditionExpressionCondition(val condition : Condition, val expression : Expression, val operator: String, override var typeSensitive: Boolean = false) : Condition

data class ConditionConditionCondition(val condition1 : Condition, val condition2 : Condition, val operator: String, override var typeSensitive: Boolean = false) : Condition