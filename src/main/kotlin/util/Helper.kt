package com.github.thomSipkens.util

// The order can help with efficiency. UInt is put at the front because it's expected to appear most often.
fun isUnsigned(var1 : Any) : Boolean {
    return (var1 is UInt || var1 is ULong || var1 is UByte || var1 is UShort)
}

//TODO keep up to date with accepted types
fun isAcceptableType(var2 : Any) : Boolean {
    return (var2 is Number || var2 is Boolean || var2 is UInt || var2 is ULong || var2 is UByte || var2 is UShort || var2 is String || var2 is Char)
}