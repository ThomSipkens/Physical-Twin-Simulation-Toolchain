package com.github.ThomSipkens.emulator

import com.github.ThomSipkens.emulator.usecase.UseCaseComponent
import com.github.ThomSipkens.properties.PropertiesComponent
import com.github.ThomSipkens.protocols.ProtocolComponent
import com.github.ThomSipkens.settings.SettingsComponent
import com.github.ThomSipkens.system.SystemComponent
import java.io.File

data class EmulatorComponent(val useCases : List<UseCaseComponent>)

// Convert the component into a serialized file that can be used as input for the engine.
fun EmulatorComponent.save(fileName : String) {

}

// Create an emulator block to define an EmulatorComponent.
fun emulator(init : Emulator.() -> Unit) : EmulatorComponent {
    val emulatorBuilder = EmulatorBuilder()
    emulatorBuilder.init()
    return emulatorBuilder.build()
}