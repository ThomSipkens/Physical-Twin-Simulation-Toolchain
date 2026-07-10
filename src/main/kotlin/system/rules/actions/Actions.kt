package com.github.thomSipkens.system.rules.actions

import com.github.thomSipkens.system.rules.UpdateAction
import com.github.thomSipkens.system.rules.actions.selections.Selection

data class Actions(val actions : List<UpdateAction>, val selections : List<Selection>)