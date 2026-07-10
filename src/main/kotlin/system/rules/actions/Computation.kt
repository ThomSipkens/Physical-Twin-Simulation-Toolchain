package com.github.thomSipkens.system.rules.expressions

import com.github.thomSipkens.settings.Feedback
import com.github.thomSipkens.system.rules.toInt
import com.github.thomSipkens.system.rules.toLong
import com.github.thomSipkens.util.ENDCOLOR
import com.github.thomSipkens.util.MAX_DOUBLE_PRECISION
import com.github.thomSipkens.util.MAX_FLOAT_PRECISION
import com.github.thomSipkens.util.ORANGE
import com.github.thomSipkens.util.isUnsigned
import kotlin.math.abs

// Smart casting is both our enemy and friend in this method. We have to use it properly otherwise the computations
// won't work. But, once it works, you never have to check again for type because its implied everywhere below it.
// We attempt to check in an order of most commonly used expressions to reduce the average number of checks as much
// as possible.
fun computeExpression(var1 : Any, var2 : Any, operator : String, overflowSetting: Feedback) : Any {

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
                        throw Exception("[System] - Error - Could not compute action update expression. The operator '$operator' is unsupported for Double.")
                    }
                }
                if (result.isInfinite() || result.isNaN()) {
                    throw Exception("[System] - Error - Could not compute action update expression. The operation 'Double $operator Double' resulted in an overflow or invalid result. " +
                            "This can not be disabled as the result cannot be used anymore.")
                }
                if (abs(result) > MAX_DOUBLE_PRECISION && overflowSetting != Feedback.NONE) {
                    if (overflowSetting == Feedback.ERRORS) {
                        throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in a loss of precision. " +
                                "The maximum precision of 2e53 was reached (DOUBLE). " +
                                "This can be avoided by disabling overflow errors, or making the value fit.")
                    } else {
                        println("$ORANGE[System] - Warning - Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in a loss of precision. " +
                                "The maximum precision of 2e53 was reached (DOUBLE). New operations on these values may not be represented correctly.$ENDCOLOR")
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
                        throw Exception("[System] - Error - Could not compute action update expression. The operator '$operator' is unsupported for Float.")
                    }
                }
                if (result.isInfinite() || result.isNaN()) {
                    throw Exception("[System] - Error - Could not compute action update expression. The operation 'Float $operator Float' resulted in an overflow or invalid result. " +
                            "This can not be disabled as the result cannot be used anymore.")
                }
                if (abs(result) > MAX_FLOAT_PRECISION && overflowSetting != Feedback.NONE) {
                    if (overflowSetting == Feedback.ERRORS) {
                        throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in a loss of precision. " +
                                "The maximum precision of 2e24 was reached (FLOAT). " +
                                "This can be avoided by disabling overflow errors, or making the value fit.")
                    } else {
                        println("$ORANGE[System] - Warning - Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in a loss of precision. " +
                                "The maximum precision of 2e24 was reached (FLOAT). New operations on these values may not be represented correctly.$ENDCOLOR")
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
            val v1 = toLong(var1, overflowSetting)
            val v2 = toLong(var2, overflowSetting)
            // The safe function allows us to assume that the transfer back to ULong is possible.
            val result = safeComputeLong(v1, v2, operator, true, overflowSetting)
            return result.toULong()
        } else {
            val v1 = toInt(var1, overflowSetting)
            val v2 = toInt(var2, overflowSetting)
            // The safe function allows us to assume that the transfer back to UInt is possible.
            val result = safeComputeInt(v1, v2, operator, true, overflowSetting)
            return result.toUInt()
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

    throw Exception("[System] - Error - Could not compute action update expression. The operation '${var1::class} $operator ${var2::class}' is not supported.'")
}

// Checks for overflows in Signed and Unsigned Long operations and performs them.
private fun safeComputeLong(var1 : Long, var2 : Long, operator : String, isUnsigned : Boolean, overflowSetting: Feedback) : Long {
    if (overflowSetting != Feedback.NONE) {
        when (operator) {
            "+" -> try {
                return Math.addExact(var1, var2)
            } catch (e : ArithmeticException) {
                if (overflowSetting == Feedback.ERRORS) {
                    throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                            "This can be avoided by disabling overflow errors, or making the value fit.", e)
                } else {
                    println("$ORANGE[System] - Warning - Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                            "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                    return var1 + var2
                }
            }
            // Minus is the only operator that could mess with the transfer back to ULong
            "-" -> try {
                val result = Math.subtractExact(var1, var2)
                if (isUnsigned && result < 0L) {
                    if (overflowSetting == Feedback.ERRORS) {
                        throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow " +
                                "because the result has to be converted to an Unsigned Number. " +
                                "This can be avoided by disabling overflow errors, or making the value fit.")
                    } else {
                        println("$ORANGE[System] - Warning - Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow " +
                                "because the result has to be converted to an Unsigned Number. " +
                                "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                        return result
                    }
                }
                return result
            } catch (e : ArithmeticException) {
                if (overflowSetting == Feedback.ERRORS) {
                    throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                            "This can be avoided by disabling overflow errors, or making the value fit.", e)
                } else {
                    println("$ORANGE[System] - Warning - Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                            "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                    return var1 - var2
                }
            }
            "*" -> try {
                return Math.multiplyExact(var1, var2)
            } catch (e : ArithmeticException) {
                if (overflowSetting == Feedback.ERRORS) {
                    throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                            "This can be avoided by disabling overflow errors, or making the value fit.", e)
                } else {
                    println("$ORANGE[System] - Warning - Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                            "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                    return var1 * var2
                }
            }
            "/" -> {
                if (var1 == Long.MIN_VALUE && var2 == -1L) {
                    if (overflowSetting == Feedback.ERRORS) {
                        throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                                "This can be avoided by disabling overflow errors, or making the value fit.")
                    } else {
                        println("$ORANGE[System] - Warning - Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                                "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                        return var1 / var2
                    }
                } else if (var2 == 0L){
                    throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator (${var2::class})' contains a division by 0.")
                } else {
                    return var1 / var2
                }
            }
            else -> throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator (${var2::class})' is not supported.")
        }
    } else {
        // We do not want warnings for overflows.
        return when (operator) {
            "+" -> var1 + var2
            "-" -> var1 - var2
            "*" -> var1 * var2
            "/" -> var1 / var2
            else -> throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' is not supported.")
        }
    }
}

// Checks for overflows in Signed and Unsigned Integer operations and performs them.
fun safeComputeInt(var1 : Int, var2 : Int, operator : String, isUnsigned : Boolean, overflowSetting: Feedback) : Int {
    if (overflowSetting != Feedback.NONE) {
        when (operator) {
            "+" -> try {
                return Math.addExact(var1, var2)
            } catch (e : ArithmeticException) {
                if (overflowSetting == Feedback.ERRORS) {
                    throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                            "This can be avoided by disabling overflow errors, or making the value fit.", e)
                } else {
                    println("$ORANGE[System] - Warning - Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                            "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                    return var1 + var2
                }
            }
            // Minus is the only operator that could mess with the transfer back to UInt
            "-" -> try {
                val result = Math.subtractExact(var1, var2)
                if (isUnsigned && result < 0) {
                    if (overflowSetting == Feedback.ERRORS) {
                        throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow " +
                                "because the result has to be converted to an Unsigned Number. " +
                                "This can be avoided by disabling overflow errors, or making the value fit.")
                    } else {
                        println("$ORANGE[System] - Warning - Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow " +
                                "because the result has to be converted to an Unsigned Number. " +
                                "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                        return result
                    }
                }
                return result
            } catch (e : ArithmeticException) {
                if (overflowSetting == Feedback.ERRORS) {
                    throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                            "This can be avoided by disabling overflow errors, or making the value fit.", e)
                } else {
                    println("$ORANGE[System] - Warning - Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                            "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                    return var1 - var2
                }
            }
            "*" -> try {
                return Math.multiplyExact(var1, var2)
            } catch (e : ArithmeticException) {
                if (overflowSetting == Feedback.ERRORS) {
                    throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                            "This can be avoided by disabling overflow errors, or making the value fit.", e)
                } else {
                    println("$ORANGE[System] - Warning - Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                            "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                    return var1 * var2
                }
            }
            "/" -> {
                if (var1 == Int.MIN_VALUE && var2 == -1) {
                    if (overflowSetting == Feedback.ERRORS) {
                        throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                                "This can be avoided by disabling overflow errors, or making the value fit.")
                    } else {
                        println("$ORANGE[System] - Warning - Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' resulted in an overflow. " +
                                "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                        return var1 / var2
                    }
                } else if (var2 == 0){
                    throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator (${var2::class})' contains a division by 0.")
                } else {
                    return var1 / var2
                }
            }
            else -> throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator (${var2::class})' is not supported.")
        }
    } else {
        return when (operator) {
            "+" -> var1 + var2
            "-" -> var1 - var2
            "*" -> var1 * var2
            "/" -> var1 / var2
            else -> throw Exception("[System] - Error - Could not compute action update expression. Operation '$var1 (${var1::class}) $operator $var2 (${var2::class})' is not supported.")
        }
    }
}