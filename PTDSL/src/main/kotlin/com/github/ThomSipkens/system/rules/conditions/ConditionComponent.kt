package com.github.ThomSipkens.system.rules.conditions

import kotlinx.serialization.Serializable

@Serializable
data class ConditionComponent(val condition : Condition, val typeSensitive : Boolean)