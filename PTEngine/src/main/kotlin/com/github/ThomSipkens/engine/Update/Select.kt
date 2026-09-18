package com.github.ThomSipkens.engine.Update

import com.github.ThomSipkens.system.rules.actions.Action
import com.github.ThomSipkens.system.rules.actions.selections.SelectionComponent
import kotlin.random.Random

fun select(selection : SelectionComponent) : MutableList<Action> {
    with(selection) {
        val random : Random =
            if (seed == null) {
                Random.Default
            } else {
                Random(seed!!)
            }

        require(range.last <= options.size) {
            "[System] - Error - Could not parse selection. The range/amount given (${range}) exceeds the amount of given updates."
        }

        require(range.first >= 0) {
            "[System] - Error - Could not parse selection. The range/amount given was less than 0."
        }

        val actions = mutableListOf<Action>()
        val amount = range.random(random)
        val remainingOptions = options.toMutableList()

        repeat(amount) {
            val weights = mutableListOf<Double>()
            val totalWeight : Double
            var currentWeight = 0.0

            for (option in remainingOptions) {
                currentWeight += option.weight
                weights.add(currentWeight)
            }
            totalWeight = currentWeight

            val chosenWeight = random.nextDouble() * totalWeight
            val chosenIndex = weights.binarySearch(chosenWeight)
            val actualIndex : Int

            // Transform according to Kotlins negative return
            if (chosenIndex < 0) {
                actualIndex = -(chosenIndex + 1)
            } else {
                actualIndex = chosenIndex
            }

            actions.add(remainingOptions[actualIndex])
            remainingOptions.remove(remainingOptions[actualIndex])

            weights.clear()
        }
        return actions
    }
}