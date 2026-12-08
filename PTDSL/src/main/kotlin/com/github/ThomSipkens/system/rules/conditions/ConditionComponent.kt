package com.github.ThomSipkens.system.rules.conditions

import kotlinx.serialization.Serializable

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

@Serializable
data class ConditionComponent(val condition : Condition, val typeSensitive : Boolean)