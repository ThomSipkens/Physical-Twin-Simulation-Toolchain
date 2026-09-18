package com.github.ThomSipkens.engine.state

import com.github.ThomSipkens.settings.Feedback
import com.github.ThomSipkens.engine.util.ENDCOLOR
import com.github.ThomSipkens.engine.util.MAX_DOUBLE_PRECISION
import com.github.ThomSipkens.engine.util.MAX_FLOAT_PRECISION
import com.github.ThomSipkens.engine.util.ORANGE
import com.github.ThomSipkens.engine.util.isAcceptableType
import com.github.ThomSipkens.engine.util.isUnsigned
import kotlin.math.abs

// Check if type of var2 is compatible with var1 and returns a compatible value to match the type.
fun getTypeCompatibleValue(var1 : Any, var2 : Any, overflowSetting : Feedback) : Any {
    if (isAcceptableType(var2)) {
        if (var1::class == var2::class) {
            println("$ORANGE[State] - Warning - A type compatibility check was performed when it was not required. This is likely a backend error.$ENDCOLOR")
            return var2
        }

        if ((var1 is Number || isUnsigned(var1)) && (var2 is Number || isUnsigned(var2))) {
            if (overflowSetting != Feedback.NONE) {
                val sizeVar1 = getNumberTypeSize(var1)
                val sizeVar2 = getNumberTypeSize(var2)

                // The type can be converted because the target type is wider than the update type
                if (sizeVar1 > sizeVar2) {
                    return convertNumberTypes(var1, var2, true, overflowSetting)
                } else {
                    // The type of the update is smaller than the target, BUT it may still currently have a value that fits
                    // This includes UInt to Int. The Max value of UInt is larger than the Max value of Int.
                    return convertNumberTypes(var1, var2, false, overflowSetting)
                }
            } else {
                // No need to warn for overflows. We just translate the types and whatever happens is accepted.
                // Therefore, we say we checked when in fact, we didn't.
                return convertNumberTypes(var1, var2, true, overflowSetting)
            }
        }

        if (var1 is String) { return var2.toString() }

        throw Exception("[State] - Error - Could not update variable. The $var1 cannot be updated with the $var2 due to a type mismatch.")

    } else {
        throw Exception("[State] - Error - Could not update variable. An invalid type was passed (${var2::class})")
    }
}

fun convertNumberTypes(var1 : Any, var2 : Any, checkedFit : Boolean, overflowSettings: Feedback) : Any {

    if (var2 is Number) {

        if (!checkedFit) {
            val var2Double = var2.toDouble()
            val doesFit = when (var1) {
                is Int -> var2Double <= Int.MAX_VALUE.toDouble() && var2Double >= Int.MIN_VALUE.toDouble()
                is Long -> var2Double <= Long.MAX_VALUE.toDouble() && var2Double >= Long.MIN_VALUE.toDouble()
                is Byte -> var2Double <= Byte.MAX_VALUE.toDouble() && var2Double >= Byte.MIN_VALUE.toDouble()
                is Short -> var2Double <= Short.MAX_VALUE.toDouble() && var2Double >= Short.MIN_VALUE.toDouble()
                is Float -> var2Double <= Float.MAX_VALUE.toDouble() && var2Double >= -Float.MAX_VALUE.toDouble()
                is UInt -> var2Double <= UInt.MAX_VALUE.toDouble() && var2Double >= UInt.MIN_VALUE.toDouble()
                is ULong -> var2Double <= ULong.MAX_VALUE.toDouble() && var2Double >= ULong.MIN_VALUE.toDouble()
                is UByte -> var2Double <= UByte.MAX_VALUE.toDouble() && var2Double >= UByte.MIN_VALUE.toDouble()
                is UShort -> var2Double <= UShort.MAX_VALUE.toDouble() && var2Double >= UShort.MIN_VALUE.toDouble()
                is Double -> true
                else -> throw Exception("[State] - Error - Could not convert type of variable to preserve types (signed fit check). This is likely a backend issue.")
            }

            if (!doesFit) {
                if (overflowSettings == Feedback.ERRORS) {
                    throw Exception("[State] - Error - Could not perform action update ($var1 = $var2). The update value did not fit. " +
                            "This can be avoided by disabling preserveType, disabling overflow errors, or making the value fit.")
                } else {
                    println("$ORANGE[State] - Warning - The update ($var1 = $var2) caused an overflow when converting the type " +
                            "of $var1 (${var1::class}) to the type of $var2 (${var2::class}). " +
                            "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                }
            }
        }

        when (var1) {
            is Int -> return var2.toInt()
            is Long -> return var2.toLong()
            is Double -> {
                if (overflowSettings != Feedback.NONE && abs(var2.toDouble()) > MAX_DOUBLE_PRECISION) {
                    if (overflowSettings == Feedback.ERRORS) {
                        throw Exception("[System] - Error - Could not update variable '$var1 (${var1::class}) with $var2 (${var2::class})'. The type conversion resulted in a loss of precision. " +
                                "The maximum precision of 2e53 was reached (DOUBLE). " +
                                "This can be avoided by disabling preserveType, disabling overflow errors, or making the value fit.")
                    } else {
                        println("$ORANGE[System] - Warning - The update '$var1 (${var1::class}) with $var2 (${var2::class})' resulted in a loss of precision. " +
                                "The maximum precision of 2e53 was reached (DOUBLE). New operations on these values may not be represented correctly. This can be avoided by disabling preserveType.$ENDCOLOR")
                    }
                }
                return var2.toDouble()
            }
            is Float -> {
                if (overflowSettings != Feedback.NONE && abs(var2.toFloat()) > MAX_FLOAT_PRECISION) {
                    if (overflowSettings == Feedback.ERRORS) {
                        throw Exception("[System] - Error - Could not update variable '$var1 (${var1::class}) with $var2 (${var2::class})'. The type conversion resulted in a loss of precision. " +
                                "The maximum precision of 2e24 was reached (FLOAT). " +
                                "This can be avoided by disabling preserveType, disabling overflow errors, or making the value fit.")
                    } else {
                        println("$ORANGE[System] - Warning - The update '$var1 (${var1::class}) with $var2 (${var2::class})' resulted in a loss of precision. " +
                                "The maximum precision of 2e24 was reached (FLOAT). New operations on these values may not be represented correctly. This can be avoided by disabling preserveType.$ENDCOLOR")
                    }
                }
                return var2.toFloat()
            }
            is Byte -> return var2.toByte()
            is Short -> return var2.toShort()
            is UInt -> {
                return when (var2) {
                    is Double -> var2.toUInt()
                    is Float -> var2.toUInt()
                    else -> var2.toLong().toUInt()
                }
            }
            is ULong -> {
                return when (var2) {
                    is Double -> var2.toULong()
                    is Float -> var2.toULong()
                    else -> var2.toLong().toULong()
                }
            }
            is UByte -> {
                return when (var2) {
                    is Double -> var2.toUInt().toUByte()
                    is Float -> var2.toUInt().toUByte()
                    else -> var2.toLong().toUByte()
                }
            }
            is UShort -> {
                return when (var2) {
                    is Double -> var2.toUInt().toUShort()
                    is Float -> var2.toUInt().toUShort()
                    else -> var2.toLong().toUShort()
                }
            }
            else -> throw Exception("[State] - Error - Could not convert type of variable to preserve types (signed translation). This is likely a backend issue.")
        }
    }
    if (isUnsigned(var2)) {
        val var2ULong = when (var2) {
            is UInt -> var2.toULong()
            is ULong -> var2
            is UByte -> var2.toULong()
            is UShort -> var2.toULong()
            else -> throw Exception("[State] - Error - Could not convert type of variable to preserve types (unsigned long conversion). This is likely a backend issue.")
        }

        if (!checkedFit) {
            // It is not needed to check Float and Double, as they will not trigger a fit check.
            val doesFit = when (var1) {
                is UInt -> var2ULong <= UInt.MAX_VALUE
                is UByte -> var2ULong <= UByte.MAX_VALUE
                is UShort -> var2ULong <= UShort.MAX_VALUE
                is Int -> var2ULong <= Int.MAX_VALUE.toULong()
                is Long -> var2ULong <= Long.MAX_VALUE.toULong()
                is Byte -> var2ULong <= Byte.MAX_VALUE.toULong()
                is Short -> var2ULong <= Short.MAX_VALUE.toULong()
                is ULong -> true
                else -> throw Exception("[State] - Error - Could not convert type of variable to preserve types (unsigned fit check). This is likely a backend issue.")
            }
            if (!doesFit) {
                if (overflowSettings == Feedback.ERRORS) {
                    throw Exception("[State] - Error - Could not perform action update ($var1 = $var2). The update value did not fit. " +
                            "This can be avoided by disabling preserveType, disabling overflow errors, or making the value fit.")
                } else {
                    println("$ORANGE[State] - Warning - The update ($var1 = $var2) caused an overflow when converting the type " +
                            "of $var1 (${var1::class}) to the type of $var2 (${var2::class}). " +
                            "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                }
            }
        }

        when (var1) {
            is UInt -> return var2ULong.toUInt()
            is ULong -> return var2ULong
            is UByte -> return var2ULong.toUByte()
            is UShort -> return var2ULong.toUShort()
            is Int -> return var2ULong.toInt()
            is Double -> {
                if (overflowSettings != Feedback.NONE && abs(var2ULong.toDouble()) > MAX_DOUBLE_PRECISION) {
                    if (overflowSettings == Feedback.ERRORS) {
                        throw Exception("[System] - Error - Could not update variable '$var1 (${var1::class}) with $var2 (${var2::class})'. The type conversion resulted in a loss of precision. " +
                                "The maximum precision of 2e53 was reached (DOUBLE). " +
                                "This can be avoided by disabling preserveType, disabling overflow errors, or making the value fit.")
                    } else {
                        println("$ORANGE[System] - Warning - The update '$var1 (${var1::class}) with $var2 (${var2::class})' resulted in a loss of precision. " +
                                "The maximum precision of 2e53 was reached (DOUBLE). New operations on these values may not be represented correctly. This can be avoided by disabling preserveType.$ENDCOLOR")
                    }
                }
                return var2ULong.toDouble()
            }
            is Float -> {
                if (overflowSettings != Feedback.NONE && abs(var2ULong.toFloat()) > MAX_FLOAT_PRECISION) {
                    if (overflowSettings == Feedback.ERRORS) {
                        throw Exception("[System] - Error - Could not update variable '$var1 (${var1::class}) with $var2 (${var2::class})'. The type conversion resulted in a loss of precision. " +
                                "The maximum precision of 2e24 was reached (FLOAT). " +
                                "This can be avoided by disabling preserveType, disabling overflow errors, or making the value fit.")
                    } else {
                        println("$ORANGE[System] - Warning - The update '$var1 (${var1::class}) with $var2 (${var2::class})' resulted in a loss of precision. " +
                                "The maximum precision of 2e24 was reached (FLOAT). New operations on these values may not be represented correctly. This can be avoided by disabling preserveType.$ENDCOLOR")
                    }
                }
                return var2ULong.toFloat()
            }
            is Long -> return var2ULong.toLong()
            is Byte -> return var2ULong.toByte()
            is Short -> return var2ULong.toShort()
        }
    }

    throw Exception("[State] - Error - Could not convert type of variable to preserve types. An invalid types was used. This is likely a backend issue.")
}

// Going from smallest to largest. The order is mixed up intentionally to put (expected) most common ones on top
fun getNumberTypeSize(var1 : Any) : Int {
    return when (var1) {
        is Int, UInt -> 3
        is Double -> 6
        is Float -> 5
        is Long, ULong -> 4
        is Byte, UByte -> 1
        is Short, UShort -> 2
        else -> throw Exception("[State] - Error - Could not check the size of a number type for type preservation. " +
                "The given type was not a number. This is likely a backend error.")
    }
}