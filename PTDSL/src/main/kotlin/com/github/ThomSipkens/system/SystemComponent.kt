package com.github.ThomSipkens.system

import com.github.ThomSipkens.system.variables.SystemVariable
import kotlinx.serialization.Serializable

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

@Serializable
data class SystemComponent(val systemVariables : List<SystemVariable>, val subSystems : List<SubsystemComponent>)