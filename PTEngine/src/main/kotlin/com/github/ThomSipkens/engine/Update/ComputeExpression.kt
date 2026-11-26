package com.github.ThomSipkens.engine.Update

import com.github.ThomSipkens.engine.log.Log
import com.github.ThomSipkens.engine.log.LogType
import com.github.ThomSipkens.settings.Feedback
import com.github.ThomSipkens.engine.util.ENDCOLOR
import com.github.ThomSipkens.engine.util.MAX_DOUBLE_PRECISION
import com.github.ThomSipkens.engine.util.MAX_FLOAT_PRECISION
import com.github.ThomSipkens.engine.util.ORANGE
import com.github.ThomSipkens.engine.util.isUnsigned
import kotlin.math.abs

fun computeExpression(var1 : Any, var2 : Any, operator : String, overflowSetting: Feedback) : Any? {

    // We have to make use of smart casting, otherwise the operations won't work as the compiler isn't sure which method to pick
    // We use the same widening of types as Kotlin uses to significantly reduce the number of checks.
    if (var1 is Number && var2 is Number) {
        when {
            // The overflow setting will be ignored here for Doubles. They can turn into infinite or NaN,
            // which does not allow us to continue computing.
            var1 is Double || var2 is Double -> {
                val result = when (operator) {
                    "+" -> var1.toDouble() + var2.toDouble()
                    "-" -> var1.toDouble() - var2.toDouble()
                    "*" -> var1.toDouble() * var2.toDouble()
                    "/" -> var1.toDouble() / var2.toDouble()
                    else -> {
                        Log.addToLog("[System] - Could not compute action update expression. The operator '$operator' is unsupported for Double.", LogType.ERROR)
                        return null
                    }
                }
                if (result.isInfinite() || result.isNaN()) {
                    Log.addToLog("[System] - Could not compute action update expression. The operation 'Double $operator Double' resulted in an overflow or invalid result. This can not be disabled as the result cannot be used anymore.", LogType.ERROR)
                    return null
                }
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
            var1 is Float || var2 is Float -> {
                val result = when (operator) {
                    "+" -> var1.toFloat() + var2.toFloat()
                    "-" -> var1.toFloat() - var2.toFloat()
                    "*" -> var1.toFloat() * var2.toFloat()
                    "/" -> var1.toFloat() / var2.toFloat()
                    else -> {
                        Log.addToLog("[System] - Could not compute action update expression. The operator '$operator' is unsupported for Float.", LogType.ERROR)
                        return null
                    }
                }
                if (result.isInfinite() || result.isNaN()) {
                    Log.addToLog("[System] - Could not compute action update expression. The operation 'Float $operator Float' resulted in an overflow or invalid result. This can not be disabled as the result cannot be used anymore.", LogType.ERROR)
                    return null
                }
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
            var1 is Long || var2 is Long -> {
                return safeComputeLong(var1.toLong(), var2.toLong(), operator, false, overflowSetting)
            }
            else -> {
                return safeComputeInt(var1.toInt(), var2.toInt(), operator, false, overflowSetting)
            }
        }
    }

    // Smart casting works differently with unsigned numbers. We turn everything into signed numbers, check overflow
    // and turn it back. This follows the types that normal artihmatic in Kotlin would do. (UByte + UByte = UInt)
    if (isUnsigned(var1) && isUnsigned(var2)) {
        if (var1 is ULong || var2 is ULong) {
            val v1 = toLong(var1, overflowSetting) ?: return null
            val v2 = toLong(var2, overflowSetting) ?: return null
            // The safe function allows us to assume that the transfer back to ULong is possible.
            val result = safeComputeLong(v1, v2, operator, true, overflowSetting)
            if (result != null) {
                return result.toULong()
            }
            return result
        } else {
            val v1 = toInt(var1, overflowSetting) ?: return null
            val v2 = toInt(var2, overflowSetting) ?: return null
            // The safe function allows us to assume that the transfer back to UInt is possible.
            val result = safeComputeInt(v1, v2, operator, true, overflowSetting)
            if (result != null) {
                return result.toUInt()
            }
            return result
        }
    }

    // Strings can be combined with any other supported type for operator '+'
    if ((var1 is String || var2 is String) && operator == "+") {
        return var1.toString() + var2.toString()
    }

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

// Checks for overflows in Signed and Unsigned Long operations and performs them.
private fun safeComputeLong(var1 : Long, var2 : Long, operator : String, isUnsigned : Boolean, overflowSetting: Feedback) : Long? {
    if (overflowSetting != Feedback.NONE) {
        when (operator) {
            "+" -> try {
                return Math.addExact(var1, var2)
            } catch (e : ArithmeticException) {
                if (overflowSetting == Feedback.ERRORS) {
                    Log.addToLog("[System] - Could not compute action update expression. Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in an overflow. This can be avoided by disabling overflow errors, or making the value fit.", LogType.ERROR)
                    return null
                } else {
                    Log.addToLog("[System] - Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in an overflow. The value likely lost accuracy or wrapped around.", LogType.WARNING)
                    return var1 + var2
                }
            }
            // Minus is the only operator that could mess with the transfer back to ULong
            "-" -> try {
                val result = Math.subtractExact(var1, var2)
                if (isUnsigned && result < 0L) {
                    if (overflowSetting == Feedback.ERRORS) {
                        Log.addToLog("[System] - Could not compute action update expression. Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in an overflow because the result has to be converted to an Unsigned Number. This can be avoided by disabling overflow errors, or making the value fit.", LogType.ERROR)
                        return null
                    } else {
                        Log.addToLog("[System] - Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in an overflow because the result has to be converted to an Unsigned Number. The value likely lost accuracy or wrapped around.", LogType.WARNING)
                        return result
                    }
                }
                return result
            } catch (e : ArithmeticException) {
                if (overflowSetting == Feedback.ERRORS) {
                    Log.addToLog("[System] - Could not compute action update expression. Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in an overflow. This can be avoided by disabling overflow errors, or making the value fit.", LogType.ERROR)
                    return null
                } else {
                    Log.addToLog("[System] - Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in an overflow. The value likely lost accuracy or wrapped around.", LogType.WARNING)
                    return var1 - var2
                }
            }
            "*" -> try {
                return Math.multiplyExact(var1, var2)
            } catch (e : ArithmeticException) {
                if (overflowSetting == Feedback.ERRORS) {
                    Log.addToLog("[System] - Could not compute action update expression. Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in an overflow. This can be avoided by disabling overflow errors, or making the value fit.", LogType.ERROR)
                    return null
                } else {
                    Log.addToLog("[System] - Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in an overflow. The value likely lost accuracy or wrapped around.", LogType.WARNING)
                    return var1 * var2
                }
            }
            "/" -> {
                if (var1 == Long.MIN_VALUE && var2 == -1L) {
                    if (overflowSetting == Feedback.ERRORS) {
                        Log.addToLog("[System] - Could not compute action update expression. Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in an overflow. This can be avoided by disabling overflow errors, or making the value fit.", LogType.ERROR)
                        return null
                    } else {
                        Log.addToLog("[System] - Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in an overflow. The value likely lost accuracy or wrapped around.", LogType.WARNING)
                        return var1 / var2
                    }
                } else if (var2 == 0L){
                    Log.addToLog("[System] - Could not compute action update expression. Operation '$var1 (${var1::class.simpleName}) $operator (${var2::class.simpleName})' contains a division by 0.", LogType.ERROR)
                    return null
                } else {
                    return var1 / var2
                }
            }
            else -> {
                Log.addToLog("[System] - Could not compute action update expression. Operation '$var1 (${var1::class.simpleName}) $operator (${var2::class.simpleName})' is not supported.", LogType.ERROR)
                return null
            }
        }
    } else {
        // We do not want warnings for overflows.
        return when (operator) {
            "+" -> var1 + var2
            "-" -> var1 - var2
            "*" -> var1 * var2
            "/" -> {
                if (var2 == 0L) {
                    Log.addToLog("[System] - Could not compute action update expression. Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' is not supported.", LogType.ERROR)
                    null
                } else {
                    var1 / var2
                }
            }
            else -> {
                Log.addToLog("[System] - Could not compute action update expression. Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' is not supported.", LogType.ERROR)
                null
            }
        }
    }
}

// Checks for overflows in Signed and Unsigned Integer operations and performs them.
fun safeComputeInt(var1 : Int, var2 : Int, operator : String, isUnsigned : Boolean, overflowSetting: Feedback) : Int? {
    if (overflowSetting != Feedback.NONE) {
        when (operator) {
            "+" -> try {
                return Math.addExact(var1, var2)
            } catch (e : ArithmeticException) {
                if (overflowSetting == Feedback.ERRORS) {
                    Log.addToLog("[System] - Could not compute action update expression. Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in an overflow. This can be avoided by disabling overflow errors, or making the value fit.", LogType.ERROR)
                    return null
                } else {
                    Log.addToLog("[System] - Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in an overflow. The value likely lost accuracy or wrapped around.", LogType.WARNING)
                    return var1 + var2
                }
            }
            // Minus is the only operator that could mess with the transfer back to UInt
            "-" -> try {
                val result = Math.subtractExact(var1, var2)
                if (isUnsigned && result < 0) {
                    if (overflowSetting == Feedback.ERRORS) {
                        Log.addToLog("[System] - Could not compute action update expression. Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in an overflow because the result has to be converted to an Unsigned Number. This can be avoided by disabling overflow errors, or making the value fit.", LogType.ERROR)
                        return null
                    } else {
                        Log.addToLog("[System] - Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in an overflow because the result has to be converted to an Unsigned Number. The value likely lost accuracy or wrapped around.", LogType.WARNING)
                        return result
                    }
                }
                return result
            } catch (e : ArithmeticException) {
                if (overflowSetting == Feedback.ERRORS) {
                    Log.addToLog("[System] - Could not compute action update expression. Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in an overflow. This can be avoided by disabling overflow errors, or making the value fit.", LogType.ERROR)
                    return null
                } else {
                    Log.addToLog("[System] - Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in an overflow. The value likely lost accuracy or wrapped around.", LogType.WARNING)
                    return var1 - var2
                }
            }
            "*" -> try {
                return Math.multiplyExact(var1, var2)
            } catch (e : ArithmeticException) {
                if (overflowSetting == Feedback.ERRORS) {
                    Log.addToLog("[System] - Could not compute action update expression. Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in an overflow. This can be avoided by disabling overflow errors, or making the value fit.", LogType.ERROR)
                    return null
                } else {
                    Log.addToLog("[System] - Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in an overflow. The value likely lost accuracy or wrapped around.", LogType.WARNING)
                    return var1 * var2
                }
            }
            "/" -> {
                if (var1 == Int.MIN_VALUE && var2 == -1) {
                    if (overflowSetting == Feedback.ERRORS) {
                        Log.addToLog("[System] - Could not compute action update expression. Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in an overflow. This can be avoided by disabling overflow errors, or making the value fit.", LogType.ERROR)
                        return null
                    } else {
                        Log.addToLog("[System] - Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' resulted in an overflow. The value likely lost accuracy or wrapped around.", LogType.WARNING)
                        return var1 / var2
                    }
                } else if (var2 == 0){
                    Log.addToLog("[System] - Could not compute action update expression. Operation '$var1 (${var1::class.simpleName}) $operator (${var2::class.simpleName})' contains a division by 0.", LogType.ERROR)
                    return null
                } else {
                    return var1 / var2
                }
            }
            else -> {
                Log.addToLog("[System] - Could not compute action update expression. Operation '$var1 (${var1::class.simpleName}) $operator (${var2::class.simpleName})' is not supported.", LogType.ERROR)
                return null
            }
        }
    } else {
        return when (operator) {
            "+" -> var1 + var2
            "-" -> var1 - var2
            "*" -> var1 * var2
            "/" -> {
                if (var2 == 0) {
                    Log.addToLog("[System] - Could not compute action update expression. Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' is not supported.", LogType.ERROR)
                    null
                } else {
                    var1 / var2
                }
            }
            else -> {
                Log.addToLog("[System] - Could not compute action update expression. Operation '$var1 (${var1::class.simpleName}) $operator $var2 (${var2::class.simpleName})' is not supported.", LogType.ERROR)
                null
            }
        }
    }
}

