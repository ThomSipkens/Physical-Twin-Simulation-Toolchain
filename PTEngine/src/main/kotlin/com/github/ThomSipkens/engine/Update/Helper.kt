package com.github.ThomSipkens.engine.Update

import com.github.ThomSipkens.settings.Feedback
import com.github.ThomSipkens.engine.util.ENDCOLOR
import com.github.ThomSipkens.engine.util.ORANGE

fun toDouble(var1 : Any) : Double {
    return when (var1) {
        is Number -> var1.toDouble()
        is UInt -> var1.toDouble()
        is ULong -> var1.toDouble()
        is UByte -> var1.toDouble()
        is UShort -> var1.toDouble()
        else -> throw Exception("[System] - Error - Could not transform type ${var1::class} to double. This is likely a backend issue.")
    }
}

fun toLong(var1 : Any, overflowSetting: Feedback) : Long {
    return when (var1) {
        is UInt -> var1.toLong()
        is ULong -> {
            if (var1 > Long.MAX_VALUE.toULong() && overflowSetting != Feedback.NONE) {
                if (overflowSetting == Feedback.ERRORS) {
                    throw Exception("[System] - Error - Could not convert type ULong to Long. The value would overflow. " +
                            "This can be avoided by disabling preserveType, disabling overflow errors, or making the value fit.")
                } else {
                    println("$ORANGE[State] - Warning - The computation with $var1 caused an overflow when converting the type " +
                            "of $var1 (${var1::class}) to the type of ${Long::class}. " +
                            "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                }
            }
            var1.toLong()
        }
        is UByte -> var1.toLong()
        is UShort -> var1.toLong()
        else -> throw Exception("[System] - Error - Could not convert type ${var1::class} to Long. " +
                "This function is meant for unsigned numbers only. This is a backend error.")
    }
}

fun toInt(var1 : Any, overflowSetting: Feedback) : Int {
    return when (var1) {
        is UInt -> {
            if (var1 > Int.MAX_VALUE.toUInt() && overflowSetting != Feedback.NONE) {
                if (overflowSetting == Feedback.ERRORS) {
                    throw Exception("[System] - Error - Could not convert type UInt to Int. The value would overflow. " +
                            "This can be avoided by disabling preserveType, disabling overflow errors, or making the value fit.")
                } else {
                    println("$ORANGE[State] - Warning - The computation with $var1 caused an overflow when converting the type " +
                            "of $var1 (${var1::class}) to the type of ${Int::class}. " +
                            "The value likely lost accuracy or wrapped around.$ENDCOLOR")
                }
            }
            var1.toInt()

        }
        is UByte -> var1.toInt()
        is UShort -> var1.toInt()
        else -> throw Exception("[System] - Error - Could not convert type ${var1::class} to Int. " +
                "This function is meant for UByte, UShort, or UInt. This is a backend error.")
    }
}