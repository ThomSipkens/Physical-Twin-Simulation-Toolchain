package com.github.ThomSipkens.protocols.mqtt

import com.github.ThomSipkens.util.DSLTag

@DSLTag
sealed interface Broker {
    fun local()
    fun custom(host : String, port : Int)
}

internal class BrokerBuilder : Broker {
    private var host : String = "broker.hivemq.com"
    private var port : Int = 1883

    override fun local() {
        host = "broker.hivemq.com"
        port = 1883
    }

    override fun custom(host: String, port: Int) {
        this.host = host
        this.port = port
    }

    fun build() : BrokerComponent = BrokerComponent(host, port)
}