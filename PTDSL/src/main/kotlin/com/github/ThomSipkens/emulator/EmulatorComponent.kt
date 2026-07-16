package com.github.ThomSipkens.emulator

import com.github.ThomSipkens.properties.PropertiesComponent
import com.github.ThomSipkens.protocols.ProtocolComponent
import com.github.ThomSipkens.settings.SettingsComponent
import com.github.ThomSipkens.system.SystemComponent
import java.io.File

data class EmulatorComponent(val properties : PropertiesComponent, val protocols : List<ProtocolComponent>, val system : SystemComponent, val settings : SettingsComponent)

// Convert the component into a serialized file that can be used as input for the engine.
fun EmulatorComponent.save(fileName : File) {

}

// Create an emulator block to define an EmulatorComponent.
fun emulator(init : Emulator.() -> Unit) : EmulatorComponent {
    val emulatorBuilder = EmulatorBuilder()
    emulatorBuilder.init()
    return emulatorBuilder.build()
}