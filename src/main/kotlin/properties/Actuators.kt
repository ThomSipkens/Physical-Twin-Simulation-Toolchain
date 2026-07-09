package com.github.thomSipkens.properties

import com.github.thomSipkens.GeneralProperty

//TODO ensure that you cannot define types that are not accepted
class Actuators() {
    internal val actuatorList = mutableListOf<GeneralProperty>()

    /**
     * Defines a system variable that can be observed and mutated by external connections.
     * The type is inferred: use type-specific functions if this may cause issues.
     */
    fun actuateVar(name : String, value : Any) {
        actuatorList.add(GeneralProperty(name, value, false))
    }

    fun byteVar(name : String, value : Byte) {
        actuateVar(name, value)
    }

    fun shortVar(name : String, value : Short) {
        actuateVar(name, value)
    }

    fun intVar(name : String, value : Int) {
        actuateVar(name, value)
    }

    fun longVar(name : String, value : Long) {
        actuateVar(name, value)
    }

    fun floatVar(name : String, value : Float) {
        actuateVar(name, value)
    }

    fun doubleVar(name : String, value : Double) {
        actuateVar(name, value)
    }

    fun uByteVar(name : String, value : UByte) {
        actuateVar(name, value)
    }

    fun uShortVar(name : String, value : UShort) {
        actuateVar(name, value)
    }

    fun uIntVar(name: String, value: UInt) {
        actuateVar(name, value)
    }

    fun uLongVar(name : String, value : ULong) {
        actuateVar(name, value)
    }

    fun boolVar(name : String, value : Boolean) {
        actuateVar(name, value)
    }

    fun charVar(name : String, value : Char) {
        actuateVar(name, value)
    }

    fun stringVar(name : String, value : String) {
        actuateVar(name, value)
    }
}