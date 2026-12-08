package com.github.ThomSipkens.simulator.usecase

import com.github.ThomSipkens.protocols.ProtocolBuilder
import com.github.ThomSipkens.protocols.Protocols
import com.github.ThomSipkens.settings.Settings
import com.github.ThomSipkens.settings.SettingsBuilder
import com.github.ThomSipkens.system.System
import com.github.ThomSipkens.system.SystemBuilder
import com.github.ThomSipkens.util.DSLTag
import com.github.ThomSipkens.util.RED

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

@DSLTag
sealed interface UseCase {
    fun protocols(init : Protocols.() -> Unit)
    fun system(init : System.() -> Unit)
    fun settings(init : Settings.() -> Unit)
}

// Build a Usecase component
internal class UseCaseBuilder(val name : String) : UseCase {
    private val protocolBuilder = ProtocolBuilder()
    private val systemBuilder = SystemBuilder()
    private val settingsBuilder = SettingsBuilder()

    // Create a list of Protocol components
    override fun protocols(init : Protocols.() -> Unit) {
        protocolBuilder.init()
    }

    // Create a System component
    override fun system(init : System.() -> Unit) {
        systemBuilder.init()
    }

    // Create a Settings component
    override fun settings(init : Settings.() -> Unit) {
        settingsBuilder.init()
    }

    // Build and check if the use case has a name
    fun build() : UseCaseComponent {
        require(name.isNotEmpty()) {
            "$RED[UseCase] - Error - Use-case name should not be empty. Please provide a name."
        }
        return UseCaseComponent(name, protocolBuilder.build(), systemBuilder.build(), settingsBuilder.build())
    }
}