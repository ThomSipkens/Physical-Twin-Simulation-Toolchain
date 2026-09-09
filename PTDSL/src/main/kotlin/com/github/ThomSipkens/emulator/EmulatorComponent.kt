package com.github.ThomSipkens.emulator

import com.github.ThomSipkens.emulator.usecase.UseCaseComponent
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*
import java.io.File

@Serializable
data class EmulatorComponent(val useCases : List<UseCaseComponent>)

// Convert the component into a serialized file that can be used as input for the engine.
fun EmulatorComponent.save(fileName : String) {
    val customJson = Json {
        classDiscriminator = "JsonDiscriminatorType"
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    val jsonString = customJson.encodeToString(this)
    File(fileName).writeText(jsonString)
    println("Saved the emulator configuration in Json as $fileName.")
}

// Create an emulator block to define an EmulatorComponent.
fun emulator(init : Emulator.() -> Unit) : EmulatorComponent {
    val emulatorBuilder = EmulatorBuilder()
    emulatorBuilder.init()
    return emulatorBuilder.build()
}