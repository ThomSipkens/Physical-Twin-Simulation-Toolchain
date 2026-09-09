package com.github.ThomSipkens.protocols.mqtt

import com.github.ThomSipkens.Util.DSLTag
import com.github.ThomSipkens.protocols.MQTTComponent

@DSLTag
sealed interface MQTTProtocol {
    fun broker(init: Broker.() -> Unit)
    fun payload(init: Payload.() -> Unit)
}

internal class MQTTBuilder() : MQTTProtocol {
    private val brokerBuilder = BrokerBuilder()
    private val payloadBuilder = PayloadBuilder()

    override fun broker(init: Broker.() -> Unit) {
        brokerBuilder.init()
    }

    override fun payload(init: Payload.() -> Unit) {
        payloadBuilder.init()
    }

    fun build() : MQTTComponent {
        return MQTTComponent(brokerBuilder.build(), payloadBuilder.build())
    }
}