package com.github.ThomSipkens.emulator

import com.github.ThomSipkens.properties.PropertiesComponent
import java.io.File

data class EmulatorComponent(val properties : PropertiesComponent, val protocols : String, val system : String, val settings : String)

// Convert the component into a serialized file that can be used as input for the engine.
fun EmulatorComponent.save(fileName : File) {

}

// Create an emulator block to define an EmulatorComponent.
fun emulator(init : Emulator.() -> Unit) : EmulatorComponent {
    val emulatorBuilder = EmulatorBuilder()
    emulatorBuilder.init()
    return emulatorBuilder.build()
}