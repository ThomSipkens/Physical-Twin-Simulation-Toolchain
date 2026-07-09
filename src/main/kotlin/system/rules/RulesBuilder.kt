package com.github.thomSipkens.system.rules

import com.github.thomSipkens.RuleBuilder
import com.github.thomSipkens.SystemRule

class RulesBuilder(val subsystemName : String) {
    private val rules = mutableListOf<SystemRule>()

    fun rule(init: RuleBuilder.() -> Unit) {
        val ruleBuilder = RuleBuilder(subsystemName)
        ruleBuilder.init()
        rules.add(ruleBuilder.build())
    }

    fun build() : List<SystemRule> {
        return rules.toList()
    }
}