package com.github.ThomSipkens.engine.util

import com.github.ThomSipkens.engine.log.Log
import com.github.ThomSipkens.engine.log.LogType
import kotlin.reflect.KClass

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

// Util constants and functions

const val MAX_DOUBLE_PRECISION = 2e53
const val MAX_FLOAT_PRECISION = 2e24
const val ORANGE = "\u001b[38;2;255;165;0m"
const val RED = "\u001B[31m"
const val BLUE = "\u001B[38;2;139;172;204m"
const val GREEN = "\u001B[38;2;96;196;102m"
const val PURPLE = "\u001B[38;2;160;68;199m"
const val ENDCOLOR = "\u001b[0m"

// To let a receiving function know it could not be performed. This is used when the return value must be preserved.
object ErrorObject

// The order can help with efficiency. UInt is put at the front because it's expected to appear most often.
fun isUnsigned(var1 : Any) : Boolean {
    return (var1 is UInt || var1 is ULong || var1 is UByte || var1 is UShort)
}

//TODO keep up to date with accepted types
fun isAcceptableType(var1 : Any) : Boolean {
    return (var1 is Number || var1 is Boolean || var1 is UInt || var1 is ULong || var1 is UByte || var1 is UShort || var1 is String || var1 is Char)
}

// Create an expected type of the received string if possible
fun stringToAcceptableType(var1 : String, expectedType : KClass<*>? = null) : Any {
    if (expectedType != null) {
        when (expectedType) {
            Byte::class -> var1.toByteOrNull()?.run { return this }
            Short::class -> var1.toShortOrNull()?.run { return this }
            Int::class -> var1.toIntOrNull()?.run { return this }
            Long::class -> var1.toLongOrNull()?.run { return this }
            UByte::class -> var1.toUByteOrNull()?.run { return this }
            UShort::class -> var1.toUShortOrNull()?.run { return this }
            UInt::class -> var1.toUIntOrNull()?.run { return this }
            ULong::class -> var1.toULongOrNull()?.run { return this }
            Float::class -> var1.toFloatOrNull()?.run { return this }
            Double::class -> var1.toDoubleOrNull()?.run { return this }
            Boolean::class -> {
                if (var1.equals("true", ignoreCase = true)) return true
                if (var1.equals("false", ignoreCase = true)) return false
                if (var1.equals("1", ignoreCase = true)) return true
                if (var1.equals("0", ignoreCase = true)) return false
                if (var1.equals("1.0", ignoreCase = true)) return true
                if (var1.equals("0.0", ignoreCase = true)) return false
            }
            Char::class -> if (var1.length == 1) return var1.first()
            String::class -> return var1
        }
    }

    if (var1.equals("true", ignoreCase = true)) return true
    if (var1.equals("false", ignoreCase = true)) return false

    // We try the smallest size number first and move up.
    // Unsigned will have to be forced through preserveType.
    var1.toByteOrNull()?.run { return this }
    var1.toShortOrNull()?.run { return this }
    var1.toIntOrNull()?.run { return this }
    var1.toLongOrNull()?.run { return this }
    var1.toULongOrNull()?.run { return this }

    var1.toFloatOrNull()?.run { return this }
    var1.toDoubleOrNull()?.run { return this }

    if (var1.length == 1) {
        return var1.first()
    }

    return var1
}

