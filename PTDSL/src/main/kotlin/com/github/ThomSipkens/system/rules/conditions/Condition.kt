package com.github.ThomSipkens.system.rules.conditions

import com.github.ThomSipkens.util.serializer.AnySupportedTypeSerializer
import com.github.ThomSipkens.system.rules.actions.Expression
import kotlinx.serialization.Serializable

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

// All conditions that are allowed. An inverted parameter is added to indicate the order (a - b , b - a)
// The names indicate what is in the operation.

@Serializable
sealed interface Condition {
    var typeSensitive : Boolean
}

@Serializable
data class DefaultCondition(val result : Boolean, override var typeSensitive: Boolean = false) : Condition

@Serializable
data class NotVariableCondition(val varName : String, val subsystemName: String, override var typeSensitive: Boolean = false) : Condition

@Serializable
data class NotConditionCondition(val condition : Condition, override var typeSensitive: Boolean = false) : Condition

@Serializable
data class VariableBasicCondition(val varName : String, @Serializable(AnySupportedTypeSerializer::class) val targetValue : Any, val subsystemName: String, val operator : String, override var typeSensitive: Boolean = false, val inverted : Boolean = false) : Condition

@Serializable
data class VariableVariableCondition(val varName1 : String, val varName2 : String, val subsystemName : String, val operator : String, override var typeSensitive: Boolean = false, val inverted : Boolean = false) : Condition

@Serializable
data class VariableExpressionCondition(val varName : String, val expression : Expression, val subsystemName : String, val operator : String, override var typeSensitive: Boolean = false, val inverted : Boolean = false) : Condition

@Serializable
data class ExpressionExpressionCondition(val expression1 : Expression, val expression2 : Expression, val operator : String, override var typeSensitive: Boolean = false, val inverted : Boolean = false) : Condition

@Serializable
data class ExpressionBasicCondition(val expression : Expression, @Serializable(AnySupportedTypeSerializer::class) val targetValue : Any, val operator : String, override var typeSensitive: Boolean = false, val inverted : Boolean = false) : Condition

@Serializable
data class ConditionBoolCondition(val condition : Condition, val targetValue : Boolean, val operator : String, override var typeSensitive: Boolean = false, val inverted : Boolean = false) : Condition

@Serializable
data class ConditionVariableCondition(val condition : Condition, val varName : String, val operator : String, val subsystemName : String, override var typeSensitive: Boolean = false, val inverted : Boolean = false) : Condition

@Serializable
data class ConditionExpressionCondition(val condition : Condition, val expression : Expression, val operator: String, override var typeSensitive: Boolean = false, val inverted : Boolean = false) : Condition

@Serializable
data class ConditionConditionCondition(val condition1 : Condition, val condition2 : Condition, val operator: String, override var typeSensitive: Boolean = false, val inverted : Boolean = false) : Condition