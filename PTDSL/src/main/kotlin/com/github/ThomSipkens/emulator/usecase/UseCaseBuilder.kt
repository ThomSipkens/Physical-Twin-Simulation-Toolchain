package com.github.ThomSipkens.emulator.usecase

import com.github.ThomSipkens.Util.DSLTag
import com.github.ThomSipkens.properties.Properties
import com.github.ThomSipkens.properties.PropertiesBuilder
import com.github.ThomSipkens.protocols.ProtocolBuilder
import com.github.ThomSipkens.protocols.Protocols
import com.github.ThomSipkens.settings.Settings
import com.github.ThomSipkens.settings.SettingsBuilder
import com.github.ThomSipkens.system.System
import com.github.ThomSipkens.system.SystemBuilder

@DSLTag
sealed interface UseCase {
    fun properties(init : Properties.() -> Unit)
    fun protocols(init : Protocols.() -> Unit)
    fun system(init : com.github.ThomSipkens.system.System.() -> Unit)
    fun settings(init : Settings.() -> Unit)
}


internal class UseCaseBuilder(val name : String) : UseCase {
    private val propertiesBuilder = PropertiesBuilder()
    private val protocolBuilder = ProtocolBuilder()
    private val systemBuilder = SystemBuilder()
    private val settingsBuilder = SettingsBuilder()

    override fun properties(init : Properties.() -> Unit)  {
        propertiesBuilder.init()
    }

    override fun protocols(init : Protocols.() -> Unit) {
        protocolBuilder.init()
    }

    override fun system(init : System.() -> Unit) {
        systemBuilder.init()
    }

    override fun settings(init : Settings.() -> Unit) {
        settingsBuilder.init()
    }

    fun build() : UseCaseComponent {
        return UseCaseComponent(propertiesBuilder.build(), protocolBuilder.build(), systemBuilder.build(), settingsBuilder.build())
    }
}