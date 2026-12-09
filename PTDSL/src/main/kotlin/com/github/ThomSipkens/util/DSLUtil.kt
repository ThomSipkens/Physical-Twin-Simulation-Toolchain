package com.github.ThomSipkens.util

import java.io.File

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

// Util constants and functions

@DslMarker
annotation class DSLTag

const val ORANGE = "\u001b[38;2;255;165;0m"
const val RED = "\u001B[31m"
const val ENDCOLOR = "\u001b[0m"
val JSON_OUTPUT_DIRECTORY = File("Simulators")
const val MIN_COOLDOWN = 50L

//TODO keep up to date with accepted types
fun isAcceptableType(var2 : Any) : Boolean {
    return (var2 is Number || var2 is Boolean || var2 is UInt || var2 is ULong || var2 is UByte || var2 is UShort || var2 is String || var2 is Char)
}