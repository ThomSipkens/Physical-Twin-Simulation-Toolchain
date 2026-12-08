package com.github.ThomSipkens.system.rules.actions

import com.github.ThomSipkens.system.rules.conditions.Condition
import kotlinx.serialization.Serializable

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

@Serializable
sealed interface Action {
    val varName : String
    val update : Any
    val weight : Double
}

@Serializable
data class ExpressionAction(override val varName : String, override val update : Expression, override val weight : Double = 1.0) : Action

@Serializable
data class ConditionAction(override val varName : String, override val update : Condition, override val weight : Double = 1.0) : Action