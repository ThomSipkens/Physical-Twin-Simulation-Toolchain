package com.github.ThomSipkens.emulator.usecase

import com.github.ThomSipkens.properties.PropertiesComponent
import com.github.ThomSipkens.protocols.ProtocolComponent
import com.github.ThomSipkens.settings.SettingsComponent
import com.github.ThomSipkens.system.SystemComponent
import kotlinx.serialization.Serializable

@Serializable
data class UseCaseComponent(val name : String, val properties : PropertiesComponent, val protocols : List<ProtocolComponent>, val system : SystemComponent, val settings : SettingsComponent)