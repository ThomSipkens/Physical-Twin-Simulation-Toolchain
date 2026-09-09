package com.github.ThomSipkens.properties

import kotlinx.serialization.Serializable

@Serializable
data class PropertiesComponent(val observables : List<ObserveProperty>, val actuators: List<ActuateProperty>)