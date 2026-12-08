package com.github.ThomSipkens.system.rules

import com.github.ThomSipkens.util.DSLTag
import com.github.ThomSipkens.system.rules.actions.ActionBuilder
import com.github.ThomSipkens.system.rules.actions.RuleAction
import com.github.ThomSipkens.system.rules.conditions.ConditionBuilder
import com.github.ThomSipkens.system.rules.conditions.RuleCondition

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

@DSLTag
sealed interface Rule {
    fun condition(init : RuleCondition.() -> Unit)
    fun action(init : RuleAction.() -> Unit)
}

// Build a Rule component
internal class RuleBuilder(val subsystemName : String, val cooldown : Long) : Rule {
    private val actionBuilder = ActionBuilder(subsystemName)
    private val conditionBuilder = ConditionBuilder(subsystemName)

    // Create a Condition component
    override fun condition(init : RuleCondition.() -> Unit) {
        conditionBuilder.init()
    }

    // Create an Action component
    override fun action(init : RuleAction.() -> Unit) {
        actionBuilder.init()
    }

    fun build() : RuleComponent = RuleComponent(conditionBuilder.build(), actionBuilder.build(), cooldown)
}