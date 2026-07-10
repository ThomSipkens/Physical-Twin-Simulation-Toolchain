package com.github.thomSipkens.system.rules

import com.github.thomSipkens.system.rules.conditions.RuleCondition
import com.github.thomSipkens.system.rules.actions.RuleExpression

sealed interface UpdateAction {
    val varName : String
    val update : Any
    val preserveType : Boolean
    val weight : Double
}

data class UpdateExpressionAction(override val varName : String, override val update : RuleExpression, override val preserveType : Boolean, override val weight : Double = 1.0) : UpdateAction

data class UpdateConditionAction(override val varName : String, override val update : RuleCondition, override val preserveType: Boolean, override val weight : Double = 1.0) : UpdateAction