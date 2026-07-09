package com.github.thomSipkens.protocols.mqtt

import com.github.thomSipkens.PayloadType

data class Payload(val type : PayloadType, val cooldown : Long)