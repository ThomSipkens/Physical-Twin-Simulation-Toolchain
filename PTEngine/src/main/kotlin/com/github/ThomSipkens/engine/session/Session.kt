package com.github.ThomSipkens.engine.session

import com.github.ThomSipkens.emulator.EmulatorComponent
import com.github.ThomSipkens.emulator.usecase.UseCaseComponent
import kotlinx.coroutines.Job
import com.github.ThomSipkens.engine.state.State

data class Session(val emulator : EmulatorComponent, val usecase : UseCaseComponent, val state : State, val job : Job)