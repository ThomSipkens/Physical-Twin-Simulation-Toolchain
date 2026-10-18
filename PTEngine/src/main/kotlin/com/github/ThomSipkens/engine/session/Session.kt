package com.github.ThomSipkens.engine.session

import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.snapshots.SnapshotStateMap
import com.github.ThomSipkens.emulator.EmulatorComponent
import com.github.ThomSipkens.emulator.usecase.UseCaseComponent
import kotlinx.coroutines.Job
import com.github.ThomSipkens.engine.state.State
import com.github.ThomSipkens.system.variables.Variable

data class Session(val fileName : String, val emulator : EmulatorComponent, val usecase : UseCaseComponent, val state : State, val job : Job, val currentState : SnapshotStateMap<String, Variable>)