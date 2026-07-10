package com.github.thomSipkens.system.rules.conditions

class ConditionBuilder(val subsystemName : String) {
    private var ruleCondition : RuleCondition = DefaultRuleCondition(true)

    fun evaluate() {
        this.ruleCondition = DefaultRuleCondition(true)
    }

    fun evaluate(condition : Boolean) {
        this.ruleCondition = DefaultRuleCondition(condition)
    }

    fun evaluate(condition: RuleCondition, typeSensitive : Boolean = false) {
        condition.typeSensitive = typeSensitive
        this.ruleCondition = condition
    }

    fun build() : RuleCondition {
        return ruleCondition
    }
}