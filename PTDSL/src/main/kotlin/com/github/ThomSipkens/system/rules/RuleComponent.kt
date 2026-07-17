package com.github.ThomSipkens.system.rules

import com.github.ThomSipkens.system.rules.actions.ActionComponent
import com.github.ThomSipkens.system.rules.conditions.ConditionComponent

data class RuleComponent(val condition : ConditionComponent, val action : ActionComponent) {
}