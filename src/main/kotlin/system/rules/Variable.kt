package com.github.thomSipkens.system.rules

// TODO check if this can be used for all variables to make it more efficient.
// We do not store the value because this is only to have a class for our infix and operator functions
data class Variable(val name : String)