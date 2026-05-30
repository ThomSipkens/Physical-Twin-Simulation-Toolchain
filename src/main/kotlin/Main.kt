package com.github.thomSipkens

/*
fun main() {
    val emulator = buildEmulator {
        protocol {
            broker = "default"
            topic = "sipkens/thesis/topics/test"
            payload = true
        }
    }
    emulator.run()
}
*/

fun main() {
    emulator {
        properties {
            observe {
                observeVar("sensor1", 0.5)
                observeVar("sensor2", true)
            }

            actuate {
                actuateVar("actuator1", 0)
                actuateVar("actuator2", false)
            }
        }

        protocol {
            MQTT {
                broker {
                    host = "broker.hivemq.com"
                    port = 1883
                    custom("test", 1000)
                    default()
                }
                payload {
                    // how is data shared: plain defaults to single topic per var, JSON can be single or combined topic
                    plaintext()
                    // Shared cooldown for all observables
                    cooldown = 3000
                }
            }
        }

        system {

        }
    }.start()
}