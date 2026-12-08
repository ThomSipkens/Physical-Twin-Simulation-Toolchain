package com.github.ThomSipkens.system.rules

import kotlinx.serialization.Serializable

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

@Serializable
data class RulesComponent(val rules : List<RuleComponent>) {
}