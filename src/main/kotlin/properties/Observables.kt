package com.github.thomSipkens.properties

import com.github.thomSipkens.GeneralProperty

//TODO ensure that you cannot define types that are not accepted
class Observables() {
    internal val observablesList = mutableListOf<GeneralProperty>()

    /**
     * Defines a system variable that can only be observed by external connections.
     * The type is inferred: use type-specific functions if this may cause issues.
     */
    fun observeVar(name : String, value : Any) {
        observablesList.add(GeneralProperty(name, value, true))
    }

    fun byteVar(name : String, value : Byte) {
        observeVar(name, value)
    }

    fun shortVar(name : String, value : Short) {
        observeVar(name, value)
    }

    fun intVar(name : String, value : Int) {
        observeVar(name, value)
    }

    fun longVar(name : String, value : Long) {
        observeVar(name, value)
    }

    fun floatVar(name : String, value : Float) {
        observeVar(name, value)
    }

    fun doubleVar(name : String, value : Double) {
        observeVar(name, value)
    }

    fun uByteVar(name : String, value : UByte) {
        observeVar(name, value)
    }

    fun uShortVar(name : String, value : UShort) {
        observeVar(name, value)
    }

    fun uIntVar(name: String, value: UInt) {
        observeVar(name, value)
    }

    fun uLongVar(name : String, value : ULong) {
        observeVar(name, value)
    }

    fun boolVar(name : String, value : Boolean) {
        observeVar(name, value)
    }

    fun charVar(name : String, value : Char) {
        observeVar(name, value)
    }

    fun stringVar(name : String, value : String) {
        observeVar(name, value)
    }
}