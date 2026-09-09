package com.github.ThomSipkens.protocols.mqtt

import kotlinx.serialization.Serializable

@Serializable
data class PayloadComponent(val type : PayloadType, val cooldown : Long)