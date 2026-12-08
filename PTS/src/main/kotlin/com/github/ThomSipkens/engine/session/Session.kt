package com.github.ThomSipkens.engine.session

import androidx.compose.runtime.snapshots.SnapshotStateMap
import com.github.ThomSipkens.engine.state.State
import com.github.ThomSipkens.simulator.SimulatorComponent
import com.github.ThomSipkens.simulator.usecase.UseCaseComponent
import com.github.ThomSipkens.system.variables.Variable
import kotlinx.coroutines.Job

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

data class Session(val fileName : String, val simulator : SimulatorComponent, val usecase : UseCaseComponent, val state : State, val job : Job, val currentState : SnapshotStateMap<String, Variable>)