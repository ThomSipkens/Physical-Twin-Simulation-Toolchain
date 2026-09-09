package com.github.ThomSipkens.system.rules

import com.github.ThomSipkens.Util.DSLTag

@DSLTag
sealed interface Rules {
    fun rule(init : Rule.() -> Unit)
}

internal class RulesBuilder(val subsystemName : String) : Rules {
    private val rulesList = mutableListOf<RuleBuilder>()

    override fun rule(init : Rule.() -> Unit) {
        val ruleBuilder = RuleBuilder(subsystemName)
        ruleBuilder.init()
        rulesList.add(ruleBuilder)
    }

    fun build() : RulesComponent = RulesComponent(rulesList.map { it.build() }.toList())
}