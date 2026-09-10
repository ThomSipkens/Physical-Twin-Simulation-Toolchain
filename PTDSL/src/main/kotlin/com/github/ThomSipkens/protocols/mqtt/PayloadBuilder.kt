package com.github.ThomSipkens.protocols.mqtt

import com.github.ThomSipkens.util.DSLTag

@DSLTag
sealed interface Payload {
    fun plainText()
    fun singleJSON()
    fun sharedJSON()
    fun cooldown(cooldown : Long)
}

internal class PayloadBuilder : Payload {
    private var type : PayloadType = PayloadType.PLAINTEXT
    private var cooldown : Long = 5000

    override fun plainText() {
        this.type = PayloadType.PLAINTEXT
    }

    override fun singleJSON() {
        this.type = PayloadType.SINGLEJSON
    }

    override fun sharedJSON() {
        this.type = PayloadType.SHAREDJSON
    }

    override fun cooldown(cooldown: Long) {
        this.cooldown = cooldown
    }

    fun build() : PayloadComponent = PayloadComponent(type, cooldown)
}