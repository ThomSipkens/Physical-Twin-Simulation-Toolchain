package com.github.ThomSipkens.system.rules

import com.github.ThomSipkens.DSLTag

@DSLTag
sealed interface Rule {
    fun condition(init : Condition.() -> Unit)
    fun action(init : Action.() -> Unit)
}

internal class RuleBuilder(val subsystemName : String) : Rule {
    private val actionBuilder = ActionBuilder(subsystemName)
    private val conditionBuilder = ConditionBuilder(subsystemName)

    override fun condition(init: Condition.() -> Unit) {
        conditionBuilder.init()
    }

    override fun action(init: Action.() -> Unit) {
        actionBuilder.init()
    }

    fun build() : RuleComponent = RuleComponent(actionBuilder.build(), conditionBuilder.build())
}