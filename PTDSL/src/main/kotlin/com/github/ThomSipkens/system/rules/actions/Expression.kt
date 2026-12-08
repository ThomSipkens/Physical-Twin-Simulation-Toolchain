package com.github.ThomSipkens.system.rules.actions

import com.github.ThomSipkens.util.serializer.AnySupportedTypeSerializer
import com.github.ThomSipkens.system.variables.Var
import com.github.ThomSipkens.system.rules.conditions.Condition
import kotlinx.serialization.Serializable

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

// All expressions that are allowed. An inverted parameter is added to indicate the order (a or b , b or a)
// The names indicate what is in the operation.

@Serializable
sealed interface Expression

// Think carefully about using this with the incorrect types. It is any for ease of use
@Serializable
data class DefaultExpression(@Serializable(AnySupportedTypeSerializer::class) val v : Any) : Expression

@Serializable
data class VariableExpression(val v : Var, val subsystemName: String) : Expression

@Serializable
data class VariableBasicExpression(val varName : String, @Serializable(AnySupportedTypeSerializer::class) val value : Any, val operator : String, val subsystemName: String, val inverted : Boolean = false) : Expression

@Serializable
data class ExpressionBasicExpression(val expression : Expression, @Serializable(AnySupportedTypeSerializer::class) val value : Any, val operator : String, val inverted : Boolean = false) : Expression

@Serializable
data class VariableVariableExpression(val varName1 : String, val varName2 : String, val operator : String, val subsystemName: String, val inverted : Boolean = false) : Expression

@Serializable
data class VariableExpressionExpression(val varName : String, val expression : Expression, val operator : String, val subsystemName: String, val inverted : Boolean = false) : Expression

@Serializable
data class ExpressionExpressionExpression(val expr1 : Expression, val expr2 : Expression, val operator : String, val inverted : Boolean = false) : Expression

@Serializable
data class ConditionStringExpression(val condition : Condition, val value : String, val operator : String, val inverted : Boolean = false) : Expression

@Serializable
data class ConditionVariableExpression(val condition : Condition, val varName : String, val operator: String, val subSystemName: String, val inverted : Boolean = false) : Expression

@Serializable
data class ConditionExpressionExpression(val condition : Condition, val expression : Expression, val operator : String, val inverted : Boolean = false) : Expression