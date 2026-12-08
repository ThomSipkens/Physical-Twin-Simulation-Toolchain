package com.github.ThomSipkens.simulator

import com.github.ThomSipkens.util.DSLTag
import com.github.ThomSipkens.simulator.usecase.UseCase
import com.github.ThomSipkens.simulator.usecase.UseCaseBuilder
import com.github.ThomSipkens.simulator.usecase.UseCaseComponent
import java.lang.Exception

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

@DSLTag
sealed interface Simulator {
    fun case(name : String, init : UseCase.() -> Unit)
}

// Build a Simulator Component
internal class SimulatorBuilder() : Simulator {
    private val useCaseBuilders = mutableListOf<UseCaseBuilder>()

    override fun case(name: String, init: UseCase.() -> Unit) {
        val useCaseBuilder = UseCaseBuilder(name)
        useCaseBuilder.init()
        useCaseBuilders.add(useCaseBuilder)
    }

    fun build() : SimulatorComponent {
        val foundNames = mutableListOf<String>()

        if (useCaseBuilders.isEmpty()) {
            throw Exception("[system] - Error - Could not build Simulator. No use cases are detected.")
        }

        for (caseBuilder in useCaseBuilders) {
            if (foundNames.contains(caseBuilder.name)) {
                throw Exception("[system] - Error - Could not register usecase ${caseBuilder.name}. A duplicate usecase name was detected.")
            }
            foundNames.add(caseBuilder.name)
        }

        val useCases : List<UseCaseComponent> = useCaseBuilders.map { it.build() }
        return SimulatorComponent(useCases)
    }
}