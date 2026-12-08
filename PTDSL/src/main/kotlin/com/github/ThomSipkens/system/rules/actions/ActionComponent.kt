package com.github.ThomSipkens.system.rules.actions

import com.github.ThomSipkens.system.rules.actions.selections.SelectionComponent
import kotlinx.serialization.Serializable

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

@Serializable
data class ActionComponent(val actions : List<Action>, val selections : List<SelectionComponent>)