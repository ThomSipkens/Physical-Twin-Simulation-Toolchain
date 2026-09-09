package com.github.ThomSipkens.protocols.mqtt

import kotlinx.serialization.Serializable

@Serializable
data class BrokerComponent(val host : String, val port : Int)