package com.github.ThomSipkens.simulator.usecase

import com.github.ThomSipkens.protocols.ProtocolComponent
import com.github.ThomSipkens.settings.SettingsComponent
import com.github.ThomSipkens.system.SystemComponent
import kotlinx.serialization.Serializable

@Serializable
data class UseCaseComponent(val name : String, val protocols : List<ProtocolComponent>, val system : SystemComponent, val settings : SettingsComponent)