package com.github.ThomSipkens.properties.observables

import com.github.ThomSipkens.Util.DSLTag
import com.github.ThomSipkens.properties.ObserveProperty

@DSLTag
sealed interface Observables {
    fun observeVar(name : String, value : Any)
    fun observeByteVar(name : String, value : Byte)
    fun observeShortVar(name : String, value : Short)
    fun observeIntVar(name : String, value : Int)
    fun observeLongVar(name : String, value : Long)
    fun observeFloatVar(name : String, value : Float)
    fun observeDoubleVar(name : String, value : Double)
    fun observeUByteVar(name : String, value : UByte)
    fun observeUShortVar(name : String, value : UShort)
    fun observeUIntVar(name : String, value : UInt)
    fun observeULongVar(name : String, value : ULong)
    fun observeStringVar(name : String, value : String)
    fun observeCharVar(name : String, value : Char)
    fun observeBoolVar(name : String, value : Boolean)
}

internal class ObservablesBuilder : Observables {
    private val observableList = mutableListOf<ObserveProperty>()

    override fun observeVar(name: String, value: Any) {
        observableList.add(ObserveProperty(name, value))
    }

    override fun observeByteVar(name: String, value: Byte) {
        observeVar(name, value)
    }

    override fun observeShortVar(name: String, value: Short) {
        observeVar(name, value)
    }

    override fun observeIntVar(name: String, value: Int) {
        observeVar(name, value)
    }

    override fun observeLongVar(name: String, value: Long) {
        observeVar(name, value)
    }

    override fun observeFloatVar(name: String, value: Float) {
        observeVar(name, value)
    }

    override fun observeDoubleVar(name: String, value: Double) {
        observeVar(name, value)
    }

    override fun observeUByteVar(name: String, value: UByte) {
        observeVar(name, value)
    }

    override fun observeUShortVar(name: String, value: UShort) {
        observeVar(name, value)
    }

    override fun observeUIntVar(name: String, value: UInt) {
        observeVar(name, value)
    }

    override fun observeULongVar(name: String, value: ULong) {
        observeVar(name, value)
    }

    override fun observeStringVar(name: String, value: String) {
        observeVar(name, value)
    }

    override fun observeCharVar(name: String, value: Char) {
        observeVar(name, value)
    }

    override fun observeBoolVar(name: String, value: Boolean) {
        observeVar(name, value)
    }

    fun build() : List<ObserveProperty> = observableList.toList()
}