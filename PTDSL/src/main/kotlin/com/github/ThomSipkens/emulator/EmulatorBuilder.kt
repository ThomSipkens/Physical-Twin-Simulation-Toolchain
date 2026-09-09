package com.github.ThomSipkens.emulator

import com.github.ThomSipkens.Util.DSLTag
import com.github.ThomSipkens.emulator.usecase.UseCase
import com.github.ThomSipkens.emulator.usecase.UseCaseBuilder
import com.github.ThomSipkens.emulator.usecase.UseCaseComponent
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