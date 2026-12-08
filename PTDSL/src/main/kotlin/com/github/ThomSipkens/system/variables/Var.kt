package com.github.ThomSipkens.system.variables

import kotlinx.serialization.Serializable

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

// Custom var class to declare operations for type safety

@Serializable
data class Var(val name : String)