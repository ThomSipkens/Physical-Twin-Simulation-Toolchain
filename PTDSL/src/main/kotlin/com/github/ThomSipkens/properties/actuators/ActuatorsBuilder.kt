package com.github.ThomSipkens.properties.actuators

import com.github.ThomSipkens.Util.DSLTag
import com.github.ThomSipkens.properties.ActuateProperty

@DSLTag
sealed interface Actuators {
    fun actuateVar(name: String, value: Any)
    fun actuateByteVar(name: String, value: Byte)
    fun actuateShortVar(name: String, value: Short)
    fun actuateIntVar(name: String, value: Int)
    fun actuateLongVar(name: String, value: Long)
    fun actuateFloatVar(name: String, value: Float)
    fun actuateDoubleVar(name: String, value: Double)
    fun actuateUByteVar(name: String, value: UByte)
    fun actuateUShortVar(name: String, value: UShort)
    fun actuateUIntVar(name: String, value: UInt)
    fun actuateULongVar(name: String, value: ULong)
    fun actuateStringVar(name: String, value: String)
    fun actuateCharVar(name: String, value: Char)
    fun actuateBoolVar(name: String, value: Boolean)
}

internal class ActuatorsBuilder : Actuators {
    private val actuatorList = mutableListOf<ActuateProperty>()

    /**
     * Defines a system variable that can be observed and mutated by external connections.
     * The type is inferred: use type-specific functions if this may cause issues.
     */
    override fun actuateVar(name : String, value : Any) {
        actuatorList.add(ActuateProperty(name, value))
    }

    override fun actuateByteVar(name: String, value: Byte) {
        actuateVar(name, value)
    }

    override fun actuateShortVar(name: String, value: Short) {
        actuateVar(name, value)
    }

    override fun actuateIntVar(name: String, value: Int) {
        actuateVar(name, value)
    }

    override fun actuateLongVar(name: String, value: Long) {
        actuateVar(name, value)
    }

    override fun actuateFloatVar(name: String, value: Float) {
        actuateVar(name, value)
    }

    override fun actuateDoubleVar(name: String, value: Double) {
        actuateVar(name, value)
    }

    override fun actuateUByteVar(name: String, value: UByte) {
        actuateVar(name, value)
    }

    override fun actuateUShortVar(name: String, value: UShort) {
        actuateVar(name, value)
    }

    override fun actuateUIntVar(name: String, value: UInt) {
        actuateVar(name, value)
    }

    override fun actuateULongVar(name: String, value: ULong) {
        actuateVar(name, value)
    }

    override fun actuateStringVar(name: String, value: String) {
        actuateVar(name, value)
    }

    override fun actuateCharVar(name: String, value: Char) {
        actuateVar(name, value)
    }

    override fun actuateBoolVar(name: String, value: Boolean) {
        actuateVar(name, value)
    }

    fun build() : List<ActuateProperty> = actuatorList.toList()
}