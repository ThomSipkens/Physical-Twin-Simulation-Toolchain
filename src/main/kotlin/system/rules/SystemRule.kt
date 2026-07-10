package com.github.thomSipkens.system.rules

import com.github.thomSipkens.system.rules.conditions.RuleCondition

data class SystemRule(val ruleCondition: RuleCondition, val ruleUpdate: RuleUpdate)