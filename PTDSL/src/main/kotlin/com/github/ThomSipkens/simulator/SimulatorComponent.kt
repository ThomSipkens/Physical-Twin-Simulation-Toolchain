package com.github.ThomSipkens.simulator

import com.github.ThomSipkens.simulator.usecase.UseCaseComponent
import com.github.ThomSipkens.util.JSON_OUTPUT_DIRECTORY
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

@Serializable
data class SimulatorComponent(val useCases : List<UseCaseComponent>)

// Convert the component into a serialized file that can be used as input for the engine.
fun SimulatorComponent.save(fileName : String) {
    val customJson = Json {
        classDiscriminator = "JsonDiscriminatorType"
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    val jsonString = customJson.encodeToString(this)

    JSON_OUTPUT_DIRECTORY.mkdirs()

    // Use a custom extension
    File(JSON_OUTPUT_DIRECTORY, fileName + ".ptem").writeText(jsonString)
    println("Saved the simulator configuration in Json as $fileName in $JSON_OUTPUT_DIRECTORY.")
}

// Create a simulator block to define an SimulatorComponent
fun simulator(init : Simulator.() -> Unit) : SimulatorComponent {
    val simulatorBuilder = SimulatorBuilder()
    simulatorBuilder.init()
    return simulatorBuilder.build()
}