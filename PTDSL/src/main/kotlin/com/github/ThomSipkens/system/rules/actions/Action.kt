package com.github.ThomSipkens.system.rules.actions

import com.github.ThomSipkens.system.rules.conditions.Condition

sealed interface Action {
    val varName : String
    val update : Any
    val preserveType : Boolean
    val weight : Double
}

data class ExpressionAction(override val varName : String, override val update : Expression, override val preserveType : Boolean, override val weight : Double = 1.0) : Action

data class ConditionAction(override val varName : String, override val update : Condition, override val preserveType: Boolean, override val weight : Double = 1.0) : Action