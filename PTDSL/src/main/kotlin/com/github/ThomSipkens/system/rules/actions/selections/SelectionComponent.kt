package com.github.ThomSipkens.system.rules.actions.selections

import com.github.ThomSipkens.system.rules.actions.Action

data class SelectionComponent(val range : IntRange, val seed : Long?, val options : List<Action>)