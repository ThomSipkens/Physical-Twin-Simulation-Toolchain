package com.github.ThomSipkens.system.rules

import com.github.ThomSipkens.system.rules.actions.ActionComponent
import com.github.ThomSipkens.system.rules.conditions.ConditionComponent
import kotlinx.serialization.Serializable

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

@Serializable
data class RuleComponent(val condition : ConditionComponent, val action : ActionComponent, val cooldown : Long) {
}