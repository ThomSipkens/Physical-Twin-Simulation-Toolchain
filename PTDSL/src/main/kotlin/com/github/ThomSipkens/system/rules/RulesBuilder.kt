package com.github.ThomSipkens.system.rules

import com.github.ThomSipkens.util.DSLTag

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

@DSLTag
sealed interface Rules {
    fun rule(cooldown : Long, init : Rule.() -> Unit)
}

// Build a Rules component, which contains a list of Rule components
internal class RulesBuilder(val subsystemName : String) : Rules {
    private val rulesList = mutableListOf<RuleBuilder>()

    // Create a Rule component
    override fun rule(cooldown : Long, init : Rule.() -> Unit) {
        val ruleBuilder = RuleBuilder(subsystemName, cooldown)
        ruleBuilder.init()
        rulesList.add(ruleBuilder)
    }

    fun build() : RulesComponent = RulesComponent(rulesList.map { it.build() }.toList())
}