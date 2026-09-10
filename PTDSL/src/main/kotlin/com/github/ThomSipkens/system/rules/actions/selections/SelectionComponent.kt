package com.github.ThomSipkens.system.rules.actions.selections

import com.github.ThomSipkens.util.serializer.IntRangeSerializer
import com.github.ThomSipkens.system.rules.actions.Action
import kotlinx.serialization.Serializable

@Serializable
data class SelectionComponent(@Serializable(IntRangeSerializer::class) val range : IntRange, val seed : Long?, val options : List<Action>)