package com.github.ThomSipkens.properties

import com.github.ThomSipkens.util.DSLTag
import com.github.ThomSipkens.properties.actuators.Actuators
import com.github.ThomSipkens.properties.actuators.ActuatorsBuilder
import com.github.ThomSipkens.properties.observables.Observables
import com.github.ThomSipkens.properties.observables.ObservablesBuilder

@DSLTag
sealed interface Properties {
    fun observe(init : Observables.() -> Unit)
    fun actuate(init : Actuators.() -> Unit)
}

internal class PropertiesBuilder() : Properties {
    private val observablesBuilder = ObservablesBuilder()
    private val actuatorsBuilder = ActuatorsBuilder()

    override fun observe(init : Observables.() -> Unit){
        observablesBuilder.init()
    }

    override fun actuate(init : Actuators.() -> Unit) {
        actuatorsBuilder.init()
    }

    fun build() : PropertiesComponent {
        return PropertiesComponent(observablesBuilder.build(), actuatorsBuilder.build())
    }
}