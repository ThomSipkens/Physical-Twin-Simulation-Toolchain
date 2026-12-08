package com.github.ThomSipkens.engine.Update

import com.github.ThomSipkens.engine.log.Log
import com.github.ThomSipkens.engine.log.LogType
import com.github.ThomSipkens.settings.Feedback
import com.github.ThomSipkens.engine.util.ENDCOLOR
import com.github.ThomSipkens.engine.util.MAX_DOUBLE_PRECISION
import com.github.ThomSipkens.engine.util.MAX_FLOAT_PRECISION
import com.github.ThomSipkens.engine.util.ORANGE
import com.github.ThomSipkens.engine.util.isUnsigned
import io.ktor.websocket.ChannelOverflow
import kotlin.math.abs

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

// Return null when a mistake happens
fun computeExpression(var1 : Any, var2 : Any, operator : String, overflowSetting: Feedback) : Any? {
    // Both sides of the operator are numbers
    if (var1 is Number && var2 is Number) {
        return when {
            var1 is Double || var2 is Double -> computeDouble(var1.toDouble(), var2.toDouble(), operator, overflowSetting)
            var1 is Float || var2 is Float -> computeFloat(var1.toFloat(), var2.toFloat(), operator, overflowSetting)
            var1 is Long || var2 is Long -> computeLong(var1.toLong(), var2.toLong(), operator, overflowSetting)
            else -> computeInt(var1.toInt(), var2.toInt(), operator, overflowSetting)
        }
    }

    // Both sides of the operator are unsigned
    if (isUnsigned(var1) && isUnsigned(var2)) {
        if (var1 is ULong || var2 is ULong) {
            return computeULong(toULong(var1)!!, toULong(var2)!!, operator, overflowSetting)
        } else {
            return computeUInt(toUInt(var1)!!, toUInt(var2)!!, operator, overflowSetting)
        }
    }

    // Strings can be combined with any other supported type for operator '+'
    if ((var1 is String || var2 is String) && operator == "+") {
        return var1.toString() + var2.toString()
    }

    // All operations on chars match with what Kotlin accepts

    if (var1 is Char && operator == "-") {
        if (var2 is Char) {
            return var1 - var2
        } else if (var2 is Int) {
            return var1 - var2
        }
    }

    if (var1 is Char && operator == "+" && var2 is Int) {
        return var1 + var2
    }

    Log.addToLog("[System] - Could not compute action update expression. The operation '${var1::class.simpleName} $operator ${var2::class.simpleName}' is not supported.", LogType.ERROR)
    return null
}

// Compute two doubles
private fun computeDouble(var1 : Double, var2 : Double, operator : String, overflowSetting: Feedback) : Double? {
    val result = when (operator) {
        "+" -> var1 + var2
        "-" -> var1 - var2
        "*" -> var1 * var2
        "/" -> var1 / var2
        else -> {
            Log.addToLog("[System] - Could not compute action update expression. The operator '$operator' is unsupported for Double.", LogType.ERROR)
            return null
        }
    }

    // Infinite or Nan results are not accepted
    if (result.isInfinite() || result.isNaN()) {
        Log.addToLog("[System] - Could not compute action update expression. The operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in an overflow or invalid result. This can not be disabled as the result cannot be used anymore.", LogType.ERROR)
        return null
    }

    // Precision may be lost
    if (abs(result) > MAX_DOUBLE_PRECISION && overflowSetting != Feedback.NONE) {
        if (overflowSetting == Feedback.ERRORS) {
            Log.addToLog("[System] - Could not compute action update expression. Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in a loss of precision. The maximum precision of 2e53 was reached (DOUBLE). This can be avoided by disabling overflow errors, or making the value fit.", LogType.ERROR)
            return null
        } else {
            Log.addToLog("[System] - Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in a loss of precision. The maximum precision of 2e53 was reached (DOUBLE). New operations on these values may not be represented correctly.", LogType.WARNING)
        }
    }

    return result
}

// Compare two floats
private fun computeFloat(var1 : Float, var2: Float, operator : String, overflowSetting: Feedback) : Float? {
    val result = when (operator) {
        "+" -> var1 + var2
        "-" -> var1 - var2
        "*" -> var1 * var2
        "/" -> var1 / var2
        else -> {
            Log.addToLog("[System] - Could not compute action update expression. The operator '$operator' is unsupported for Float.", LogType.ERROR)
            return null
        }
    }

    // Infinite or Nan results are not accepted
    if (result.isInfinite() || result.isNaN()) {
        Log.addToLog("[System] - Could not compute action update expression. The operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in an overflow or invalid result. This can not be disabled as the result cannot be used anymore.", LogType.ERROR)
        return null
    }

    // Precision may be lost
    if (abs(result) > MAX_FLOAT_PRECISION && overflowSetting != Feedback.NONE) {
        if (overflowSetting == Feedback.ERRORS) {
            Log.addToLog("[System] - Could not compute action update expression. Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in a loss of precision. The maximum precision of 2e24 was reached (FLOAT). This can be avoided by disabling overflow errors, or making the value fit.", LogType.ERROR)
            return null
        } else {
            Log.addToLog("[System] - Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in a loss of precision. The maximum precision of 2e24 was reached (FLOAT). New operations on these values may not be represented correctly.", LogType.WARNING)
        }
    }

    return result
}

// Compare two longs
private fun computeLong(var1 : Long, var2 : Long, operator : String, overflowSetting: Feedback) : Long? {
    when (operator) {
        "+" -> {
            try {
                return Math.addExact(var1, var2)
            } catch (_ : ArithmeticException) {
                return computeOverflow(var1, var2, operator, overflowSetting, var1 + var2)
            }
        }
        "-" -> {
            try {
                return Math.subtractExact(var1, var2)
            } catch (_ : ArithmeticException) {
                return computeOverflow(var1, var2, operator, overflowSetting, var1 - var2)
            }
        }
        "*" -> {
            try {
                return Math.multiplyExact(var1, var2)
            } catch (_ : ArithmeticException) {
                return computeOverflow(var1, var2, operator, overflowSetting, var1 * var2)
            }
        }
        "/" -> {
            if (var1 == Long.MIN_VALUE && var2 == -1L) {
                return computeOverflow(var1, var2, operator, overflowSetting, var1 / var2)
            }

            if (var2 == 0L){
                Log.addToLog("[System] - Could not compute action update expression. Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' contains a division by 0.", LogType.ERROR)
                return null
            }

            return var1 / var2
        }
        else -> {
            Log.addToLog("[System] - Could not compute action update expression. The operator '$operator' is unsupported for Long.", LogType.ERROR)
            return null
        }
    }
}

// Compute two ints
private fun computeInt(var1 : Int, var2 : Int, operator : String, overflowSetting: Feedback) : Int? {
    when (operator) {
        "+" -> {
            try {
                return Math.addExact(var1, var2)
            } catch (_ : ArithmeticException) {
                return computeOverflow(var1, var2, operator, overflowSetting, var1 + var2)
            }
        }
        "-" -> {
            try {
                return Math.subtractExact(var1, var2)
            } catch (_ : ArithmeticException) {
                return computeOverflow(var1, var2, operator, overflowSetting, var1 - var2)
            }
        }
        "*" -> {
            try {
                return Math.multiplyExact(var1, var2)
            } catch (_ : ArithmeticException) {
                return computeOverflow(var1, var2, operator, overflowSetting, var1 * var2)
            }
        }
        "/" -> {
            if (var1 == Int.MIN_VALUE && var2 == -1) {
                return computeOverflow(var1, var2, operator, overflowSetting, var1 / var2)
            }

            if (var2 == 0){
                Log.addToLog("[System] - Could not compute action update expression. Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' contains a division by 0.", LogType.ERROR)
                return null
            }

            return var1 / var2
        }
        else -> {
            Log.addToLog("[System] - Could not compute action update expression. The operator '$operator' is unsupported for Int.", LogType.ERROR)
            return null
        }
    }
}

// Compute two unsigned longs
private fun computeULong(var1 : ULong, var2 : ULong, operator : String, overflowSetting: Feedback) : ULong? {
    when (operator) {
        "+" -> {
            if (var1 > ULong.MAX_VALUE - var2) {
                return computeOverflow(var1, var2, operator, overflowSetting, var1 + var2)
            } else {
                return var1 + var2
            }
        }
        "-" -> {
            if (var1 < var2) {
                return computeOverflow(var1, var2, operator, overflowSetting, var1 - var2)
            } else {
                return var1 - var2
            }
        }
        "*" -> {
            if (var2 != 0UL && var1 > (ULong.MAX_VALUE / var2)) {
                return computeOverflow(var1, var2, operator, overflowSetting, var1 * var2)
            } else {
                return var1 * var2
            }
        }
        "/" -> {
            if (var2 == 0UL) {
                Log.addToLog("[System] - Could not compute action update expression. Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' contains a division by 0.", LogType.ERROR)
                return null
            } else {
                return var1 / var2
            }
        }
        else -> {
            Log.addToLog("[System] - Could not compute action update expression. The operator '$operator' is unsupported for ULong.", LogType.ERROR)
            return null
        }
    }
}

// Compute two unsigned ints
private fun computeUInt(var1 : UInt, var2 : UInt, operator : String, overflowSetting: Feedback) : UInt? {
    when (operator) {
        "+" -> {
            if (var1 > UInt.MAX_VALUE - var2) {
                return computeOverflow(var1, var2, operator, overflowSetting, var1 + var2)
            } else {
                return var1 + var2
            }
        }
        "-" -> {
            if (var1 < var2) {
                return computeOverflow(var1, var2, operator, overflowSetting, var1 - var2)
            } else {
                return var1 - var2
            }
        }
        "*" -> {
            if (var2 != 0U && var1 > (UInt.MAX_VALUE / var2)) {
                return computeOverflow(var1, var2, operator, overflowSetting, var1 * var2)
            } else {
                return var1 * var2
            }
        }
        "/" -> {
            if (var2 == 0U) {
                Log.addToLog("[System] - Could not compute action update expression. Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' contains a division by 0.", LogType.ERROR)
                return null
            } else {
                return var1 / var2
            }
        }
        else -> {
            Log.addToLog("[System] - Could not compute action update expression. The operator '$operator' is unsupported for UInt.", LogType.ERROR)
            return null
        }
    }
}

private fun toULong(var1: Any): ULong? {
    return when (var1) {
        is UByte -> var1.toULong()
        is UShort -> var1.toULong()
        is UInt -> var1.toULong()
        is ULong -> var1
        else -> {
            Log.addToLog("[System] - Could not convert type ${var1::class.simpleName} to ULong. This function is meant for unsigned numbers only. This is a backend error.", LogType.ERROR)
            null
        }
    }
}

private fun toUInt(var1: Any): UInt? {
    return when (var1) {
        is UByte -> var1.toUInt()
        is UShort -> var1.toUInt()
        is UInt -> var1
        is ULong -> var1.toUInt()
        else -> {
            Log.addToLog("[System] - Could not convert type ${var1::class.simpleName} to UInt. This function is meant for unsigned numbers only. This is a backend error.", LogType.ERROR)
            null
        }
    }
}

// One functions to reduce replication of overflow checks
private fun <T> computeOverflow(var1 : Any, var2 : Any, operator : String, overflowSetting: Feedback, result : T) : T? {
    if (overflowSetting == Feedback.NONE) {
        return result
    }
    if (overflowSetting == Feedback.ERRORS) {
        Log.addToLog("[System] - Could not compute action update expression. Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in an overflow. This can be avoided by disabling overflow errors, or making the value fit.", LogType.ERROR)
        return null
    }
    Log.addToLog("[System] - Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in an overflow. The value likely lost accuracy or wrapped around.", LogType.WARNING)
    return result
}

