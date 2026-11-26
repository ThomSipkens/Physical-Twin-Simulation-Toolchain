package com.github.ThomSipkens.system.rules.conditions

import com.github.ThomSipkens.util.DSLTag
import com.github.ThomSipkens.system.rules.RuleOperations

@DSLTag
sealed interface RuleCondition : RuleOperations{
    fun evaluate()
    fun evaluate(condition : Boolean)
    fun evaluate(condition : Condition, typeSensitive: Boolean = false)
}

internal class ConditionBuilder(override val subsystemName: String) : RuleCondition {
    private var condition : Condition = DefaultCondition(true)
    private var typeSensitive : Boolean = false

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