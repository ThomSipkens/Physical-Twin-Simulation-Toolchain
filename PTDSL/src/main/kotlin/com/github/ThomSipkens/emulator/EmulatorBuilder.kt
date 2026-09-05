package com.github.ThomSipkens.emulator

import com.github.ThomSipkens.DSLTag
import com.github.ThomSipkens.emulator.usecase.UseCase
import com.github.ThomSipkens.emulator.usecase.UseCaseBuilder
import com.github.ThomSipkens.emulator.usecase.UseCaseComponent
import com.github.ThomSipkens.properties.Properties
import com.github.ThomSipkens.properties.PropertiesBuilder
import com.github.ThomSipkens.protocols.ProtocolBuilder
import com.github.ThomSipkens.protocols.Protocols
import com.github.ThomSipkens.settings.Settings
import com.github.ThomSipkens.settings.SettingsBuilder
import com.github.ThomSipkens.system.SubsystemBuilder
import com.github.ThomSipkens.system.SubsystemComponent
import com.github.ThomSipkens.system.SystemBuilder
import com.github.ThomSipkens.system.System
import com.github.ThomSipkens.system.SystemComponent
import java.lang.Exception

@DSLTag
sealed interface Emulator {
    fun case(name : String, init : UseCase.() -> Unit)
}


internal class EmulatorBuilder() : Emulator {
    private val useCaseBuilders = mutableListOf<UseCaseBuilder>()

    override fun case(name: String, init: UseCase.() -> Unit) {
        val useCaseBuilder = UseCaseBuilder(name)
        useCaseBuilder.init()
        useCaseBuilders.add(useCaseBuilder)
    }

    fun build() : EmulatorComponent {
        val foundNames = mutableListOf<String>()
        for (caseBuilder in useCaseBuilders) {
            if (foundNames.contains(caseBuilder.name)) {
                throw Exception("[system] - Error - Could not register usecase ${caseBuilder.name}. A duplicate usecase name was detected.")
            }
            foundNames.add(caseBuilder.name)
        }

        val useCases : List<UseCaseComponent> = useCaseBuilders.map { it.build() }
        return EmulatorComponent(useCases)
    }


}