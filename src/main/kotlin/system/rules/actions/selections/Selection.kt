package com.github.thomSipkens.system.rules.actions.selections

import com.github.thomSipkens.system.rules.UpdateAction
import kotlin.random.Random

class Selection(val range : IntRange, val seed : Long?, val options : MutableList<UpdateAction>) {
    private val random : Random =
        if (seed == null) {
            Random.Default
        } else {
            Random(seed)
        }

    init {

        require(range.last <= options.size) {
            "[System] - Error - Could not parse selection. The range/amount given ($range) exceeds the amount of given updates."
        }

        require(range.first >= 0) {
            "[System] - Error - Could not parse selection. The range/amount given was less than 0."
        }
    }

    fun select() : MutableList<UpdateAction> {
        val actions = mutableListOf<UpdateAction>()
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