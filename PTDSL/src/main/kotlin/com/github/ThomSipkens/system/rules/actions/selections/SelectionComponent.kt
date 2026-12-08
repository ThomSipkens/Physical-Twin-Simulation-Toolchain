package com.github.ThomSipkens.system.rules.actions.selections

import com.github.ThomSipkens.system.rules.actions.Action
import com.github.ThomSipkens.util.serializer.IntRangeSerializer
import kotlinx.serialization.Serializable

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

@Serializable
data class SelectionComponent(@Serializable(IntRangeSerializer::class) val range : IntRange, val seed : Long?, val options : List<Action>)