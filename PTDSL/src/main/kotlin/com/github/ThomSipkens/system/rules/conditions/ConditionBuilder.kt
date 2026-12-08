package com.github.ThomSipkens.system.rules.conditions

import com.github.ThomSipkens.util.DSLTag
import com.github.ThomSipkens.system.rules.RuleOperations

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

@DSLTag
sealed interface RuleCondition : RuleOperations{
    fun evaluate()
    fun evaluate(condition : Boolean)
    fun evaluate(condition : Condition, typeSensitive: Boolean = false)
}

// Build a Condition component
internal class ConditionBuilder(override val subsystemName: String) : RuleCondition {
    private var condition : Condition = DefaultCondition(true)
    private var typeSensitive : Boolean = false

    // Add different kinds of evaluations. Defaults to always true

    override fun evaluate() {
        this.condition = DefaultCondition(true)
    }

    override fun evaluate(condition : Boolean) {
        this.condition = DefaultCondition(condition)
    }

    override fun evaluate(condition : Condition, typeSensitive : Boolean) {
        condition.typeSensitive = typeSensitive
        this.condition = condition
    }

    fun build() : ConditionComponent {
        return ConditionComponent(condition, typeSensitive)
    }
}