package com.github.ThomSipkens.system.rules

import com.github.ThomSipkens.util.DSLTag

@DSLTag
sealed interface Rules {
    fun rule(cooldown : Long, init : Rule.() -> Unit)
}

internal class RulesBuilder(val subsystemName : String) : Rules {
    private val rulesList = mutableListOf<RuleBuilder>()

    override fun rule(cooldown : Long, init : Rule.() -> Unit) {
        val ruleBuilder = RuleBuilder(subsystemName, cooldown)
        ruleBuilder.init()
        rulesList.add(ruleBuilder)
    }

    fun build() : RulesComponent = RulesComponent(rulesList.map { it.build() }.toList())
}