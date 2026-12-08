package com.github.ThomSipkens.engine.Update

import com.github.ThomSipkens.engine.log.Log
import com.github.ThomSipkens.engine.log.LogType
import com.github.ThomSipkens.system.rules.actions.Action
import com.github.ThomSipkens.system.rules.actions.selections.SelectionComponent
import kotlin.random.Random

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

fun select(selection : SelectionComponent) : MutableList<Action> {
    with(selection) {
        // Use seed if required
        val random : Random =
            if (seed == null) {
                Random.Default
            } else {
                Random(seed!!)
            }

        // Should not happen if the proper DSL is used. A check is still performed for robustness.
        if (range.last > options.size) {
            Log.addToLog("[System] - Could not parse selection. The range/amount given (${range}) exceeds the amount of given updates (${options.size}).", LogType.ERROR)
            return mutableListOf()
        }

        // Should not happen if the proper DSL is used. A check is still performed for robustness.
        if (range.first < 0) {
            Log.addToLog("[System] - Could not parse selection. The range given was less than 0 (${range.first}).", LogType.ERROR)
            return mutableListOf()
        }

        val actions = mutableListOf<Action>()
        val amount = range.random(random)
        val remainingOptions = options.toMutableList()

        // Select how many we need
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