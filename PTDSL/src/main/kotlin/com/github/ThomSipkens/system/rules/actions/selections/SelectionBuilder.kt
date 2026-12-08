package com.github.ThomSipkens.system.rules.actions.selections

import com.github.ThomSipkens.util.DSLTag
import com.github.ThomSipkens.system.rules.RuleOperations
import com.github.ThomSipkens.system.variables.Var
import com.github.ThomSipkens.system.rules.actions.Action
import com.github.ThomSipkens.system.rules.actions.ConditionAction
import com.github.ThomSipkens.system.rules.actions.DefaultExpression
import com.github.ThomSipkens.system.rules.actions.Expression
import com.github.ThomSipkens.system.rules.actions.ExpressionAction
import com.github.ThomSipkens.system.rules.actions.VariableExpression
import com.github.ThomSipkens.system.rules.conditions.Condition
import com.github.ThomSipkens.system.rules.conditions.DefaultCondition

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

@DSLTag
sealed interface Selection : RuleOperations {
    fun update(varName : String, value : Expression, weight: Double)
    fun update(varName : String, value : Condition, weight: Double)
    fun update(varName : String, value : Var, weight: Double)
    fun update(varName : String, value : Number, weight: Double)
    fun update(varName : String, value : UByte, weight: Double)
    fun update(varName : String, value : UShort, weight: Double)
    fun update(varName : String, value : UInt, weight: Double)
    fun update(varName : String, value : ULong, weight: Double)
    fun update(varName : String, value : String, weight: Double)
    fun update(varName : String, value : Char, weight: Double)
    fun update(varName : String, value : Boolean, weight: Double)
}

// Build a Selection Component
internal class SelectionBuilder(val range : IntRange, val seed : Long?, override val subsystemName: String) : Selection {
    private val options = mutableListOf<Action>()

    // Add updates into the selection

    override fun update(varName : String, value : Expression, weight : Double) {
        options.add(ExpressionAction(varName, value, weight))
    }

    override fun update(varName : String, value : Condition, weight : Double) {
        options.add(ConditionAction(varName, value, weight))
    }

    override fun update(varName : String, value : Var, weight : Double) {
        update(varName, VariableExpression(value, subsystemName), weight)
    }

    override fun update(varName : String, value : Number, weight : Double) {
        update(varName, DefaultExpression(value), weight)
    }

    override fun update(varName : String, value : UByte, weight : Double) {
        update(varName, DefaultExpression(value), weight)
    }

    override fun update(varName : String, value : UShort, weight : Double) {
        update(varName, DefaultExpression(value), weight)
    }

    override fun update(varName : String, value : UInt, weight : Double) {
        update(varName, DefaultExpression(value), weight)
    }

    override fun update(varName : String, value : ULong, weight : Double) {
        update(varName, DefaultExpression(value), weight)
    }

    override fun update(varName : String, value : String, weight : Double) {
        update(varName, DefaultExpression(value), weight)
    }

    override fun update(varName : String, value : Char, weight : Double) {
        update(varName, DefaultExpression(value), weight)
    }

    // Here we pick Condition, because Expressions cannot be a boolean.
    override fun update(varName : String, value : Boolean, weight : Double) {
        update(varName, DefaultCondition(value), weight)
    }

    // Build and check if the range matches with the list of updates
    fun build() : SelectionComponent {
        if (options.size < range.last) {
            throw Exception("[Selection] - Error - Could not construct SelectionComponent because the range/amount exceeds the amount of options.")
        }
        return SelectionComponent(range, seed, options.toList())
    }
}