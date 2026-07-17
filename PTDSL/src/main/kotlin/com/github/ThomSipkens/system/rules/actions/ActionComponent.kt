package com.github.ThomSipkens.system.rules.actions

import com.github.ThomSipkens.system.rules.actions.selections.SelectionComponent

data class ActionComponent(val actions : List<Action>, val selections : List<SelectionComponent>)