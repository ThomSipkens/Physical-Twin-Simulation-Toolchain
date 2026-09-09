package com.github.ThomSipkens.system.rules

import kotlinx.serialization.Serializable

@Serializable
data class RulesComponent(val rules : List<RuleComponent>) {
}