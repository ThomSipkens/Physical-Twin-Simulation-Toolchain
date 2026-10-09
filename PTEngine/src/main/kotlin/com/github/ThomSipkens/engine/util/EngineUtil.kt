package com.github.ThomSipkens.engine.util

const val MAX_DOUBLE_PRECISION = 2e53
const val MAX_FLOAT_PRECISION = 2e24
const val ORANGE = "\u001b[38;2;255;165;0m"
const val RED = "\u001B[31m"
const val BLUE = "\u001B[38;2;139;172;204m"
const val GREEN = "\u001B[38;2;96;196;102m"
const val PURPLE = "\u001B[38;2;160;68;199m"
const val ENDCOLOR = "\u001b[0m"

// The order can help with efficiency. UInt is put at the front because it's expected to appear most often.
fun isUnsigned(var1 : Any) : Boolean {
    return (var1 is UInt || var1 is ULong || var1 is UByte || var1 is UShort)
}

//TODO keep up to date with accepted types
fun isAcceptableType(var2 : Any) : Boolean {
    return (var2 is Number || var2 is Boolean || var2 is UInt || var2 is ULong || var2 is UByte || var2 is UShort || var2 is String || var2 is Char)
}

// To let a receiving function know it could not be performed. This is used when the return value must be preserved.
object ErrorObject