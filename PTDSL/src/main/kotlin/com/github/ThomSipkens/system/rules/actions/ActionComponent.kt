package com.github.ThomSipkens.system.rules.actions

import com.github.ThomSipkens.system.rules.actions.selections.SelectionComponent
import kotlinx.serialization.Serializable

@Serializable
data class ActionComponent(val actions : List<Action>, val selections : List<SelectionComponent>)