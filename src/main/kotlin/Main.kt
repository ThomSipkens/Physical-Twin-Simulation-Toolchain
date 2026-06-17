package com.github.thomSipkens

fun main() {
    emulator {
        properties {
            observe {
                // When inference is good enough
                observeVar("sensor1", 0.5)  // Double
                observeVar("sensor2", true) // Boolean

                // observeVar("sensor3", 0.8f) // Float

                // // When inference may get it wrong OR for documentation clarity
                // longVar("sensor4", 200)     // Long
                // uIntVar("sensor5", 10u)     // Unsigned Int
            }

            actuate {
                actuateVar("actuator1", 0)
                actuateVar("actuator2", false)
            }
        }

        protocol {
            MQTT {
                broker {
                    // You don't have to define the broker, but can do for clarity

                    // Default
                    local()

                    // Custom with variables
                    host = "broker.hivemq.com"
                    port = 1883



                    // Custom with function
                    custom("broker.hivemq.com", 1883)


                }
                payload {
                    // how is data shared: plain defaults to single topic per var, JSON can be single or combined topic
                    plaintext()
                    // Shared cooldown for all observables
                    cooldown = 5000
                    cooldown(5000)
                }
            }

            /*
            websocket {
                local("test", 8080)
                custom("ws://localhost:8080/test", 8080)
                cooldown(5000)

            }*/
        }

        system {
            // Have access to properties here

            module {
            }
        }
    }.start()
}