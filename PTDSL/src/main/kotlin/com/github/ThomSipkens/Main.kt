package com.github.ThomSipkens

import com.github.ThomSipkens.emulator.emulator
import com.github.ThomSipkens.emulator.save
import com.github.ThomSipkens.settings.Feedback

fun main() {
    emulator {
        case("1") {
            properties {
                observe {
                    // When inference is good enough
                    observeVar("sensor1", 1.5)  // Double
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

            protocols {
                // We will try to allow multiple protocols at the same time, if the user may want that
                MQTT {
                    broker {
                        // You don't have to define the broker, but can do for clarity

                        // Default
                        local()

                        // Custom with function
                        custom("broker.hivemq.com", 1883)


                    }
                    payload {
                        // how is data shared: plain defaults to single topic per var, JSON can be single or combined topic
                        plainText()
                        // Shared cooldown for all observables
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

                sharedVar("j", 0)
                sharedVar("k", 0)
                sharedVar("l", 0)

                cooldown(1000)

                subsystem("A") {

                    // Available only to the subsystem, not exposed to the outside world
                    //internalVar("l", 0)

                    // Rules that will be evaluated and executed every step. This is based on the previous state
                    // It is important to consider when state updates may take place. What if they happen during evaluation?
                    // The state may have to be locked/stored when evaluation starts (perhaps receives changes happen right after
                    rules {


                        rule {
                            // Had to put it in parentheses to force a format that works. Line by line has many ways of failing
                            // Also, the functions are defined in a way that it may throw errors if you don't use parentesis
                            // correctly within the condition.
                            condition {
                                evaluate(v("i") eq 0.0)
                            }
                            // Here we can assume AND between the lines, unlike the condition
                            // Expressions are always evaluated from left to right, unless parenthesis are introduced.
                            // We attempt to limit the options to the only viable ones, but we cannot check everything.
                            // We do a sanity check to eliminate those that can only be checked compile-time.
                            // If it somehow passes this Kotlin will throw an error when running into this at run-time.
                            action {
                                select(1) {
                                    update("j", v("j") + 1, weight = 3.0)
                                    update("k", v("k") + 1, weight = 2.0)
                                    update("l", v("l") + 1, weight = 1.0)
                                }
                            }

                        }

                        rule {
                            condition {
                                evaluate((v("l") eq 2.0))
                            }

                            action {
                                update("j", 0.0)
                                update("k", 0.0)
                                update("l", 0.0, preserveType = false)
                            }
                        }

                    }
                }

                subsystem("B") {


                }
                // Should we suppress errors/warning anywhere?
            }

            settings {
                overflowFeedback(Feedback.WARNINGS)
            }
        }
    }.save("EmulatorTest2")
}