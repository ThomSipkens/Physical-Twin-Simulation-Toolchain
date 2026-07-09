package com.github.thomSipkens.protocols.mqtt

import com.github.thomSipkens.Broker

class BrokerBuilder {
    var host : String = "broker.hivemq.com"
    var port : Int = 1883

    fun local() {
        host = "broker.hivemq.com"
        port = 1883
    }

    fun custom(host : String, port : Int) = apply { this.host = host; this.port = port }

    fun build() : Broker {
        return Broker(host, port)
    }
}