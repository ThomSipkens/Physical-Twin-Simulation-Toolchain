package com.github.ThomSipkens.system.rules

import com.github.ThomSipkens.system.rules.actions.ActionComponent
import com.github.ThomSipkens.system.rules.conditions.ConditionComponent
import kotlinx.serialization.Serializable

@Serializable
data class RuleComponent(val condition : ConditionComponent, val action : ActionComponent, val cooldown : Long) {
}