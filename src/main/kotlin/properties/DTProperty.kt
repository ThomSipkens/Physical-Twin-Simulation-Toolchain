package com.github.thomSipkens.properties

import com.github.thomSipkens.BrokerBuilder
import com.github.thomSipkens.MQTTProtocol
import com.github.thomSipkens.PayloadBuilder

sealed interface DTProperty {
    fun getName() : String
    fun getValue() : Any
    fun setValue(value : Any)
}

class GeneralProperty(name : String, value : Any, val observable : Boolean) : DTProperty {
    private val propertyName = name
    private var propertyValue = value

    override fun getName(): String {
        return propertyName
    }

    override fun getValue(): Any {
        return propertyValue
    }

    // This allows the value to be set to anything, which must be allowed. The state will ensure nothing will be applied
    // that does not fit the property.
    override fun setValue(value: Any) {
        this.propertyValue = value
    }

    fun isObservable() : Boolean {
        return observable
    }
}

class SystemProperty(name : String, value : Any) : DTProperty {
    private val propertyName = name
    private var propertyValue = value

    override fun getName(): String {
        return propertyName
    }

    override fun getValue(): Any {
        return propertyValue
    }

    // This allows the value to be set to anything, which must be allowed. The state will ensure nothing will be applied
    // that does not fit the property.
    override fun setValue(value: Any) {
        this.propertyValue = value
    }
}

class SubsystemProperty(name : String, value : Any, systemName : String) : DTProperty {
    private val propertyName = name
    private var propertyValue = value
    private val propertySystemName = systemName

    override fun getName(): String {
        return propertyName;
    }

    override fun getValue(): Any {
        return propertyValue
    }

    // This allows the value to be set to anything, which must be allowed. The state will ensure nothing will be applied
    // that does not fit the property.
    override fun setValue(value: Any) {
        this.propertyValue = value
    }

    fun getSystemName() : String {
        return propertySystemName;
    }
}

class MQTTBuilder() {
    private val brokerBuilder = BrokerBuilder()
    private val payloadBuilder = PayloadBuilder()

    fun broker(init : BrokerBuilder.() -> Unit) {
        brokerBuilder.init()
    }

    fun payload(init: PayloadBuilder.() -> Unit) {
        payloadBuilder.init()
    }

    fun build() : MQTTProtocol {
        return MQTTProtocol(brokerBuilder.build(), payloadBuilder.build())
    }
}