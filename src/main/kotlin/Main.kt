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
            // We will try to allow multiple protocols at the same time, if the user may want that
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
            // You don't have direct access here to the variables due to the structure, but giving the access here through
            // some backend would be too confusing. Just using strings works well and is often seen in other DSLs.

            // Shared between the subsystems, not exposed to the outside world
            sharedVar("i", 0)
            sharedStringVar("j", "ACTIVE")

            subsystem("A") {
                // Available only to the subsystem, not exposed to the outside world
                internalVar("k", 0)

                // Rules that will be evaluated and executed every step. This is based on the previous state
                // It is important to consider when state updates may take place. What if they happen during evaluation?
                // The state may have to be locked/stored when evaluation starts (perhaps receives changes happen right after
                rules {
                    rule {
                        // Could put it in here
                        condition {
                            "i" equals 0 and "k" equals 0
                        }

                        action {
                            println("This is the situation")
                            "i" increases 1
                            "j" decreases 1
                        }

                    }
                    rule() {
                        "i" increases 1
                        "i" decreases 1
                    }


                }
            }

            subsystem("B") {



            }
        }
    }.start()
}