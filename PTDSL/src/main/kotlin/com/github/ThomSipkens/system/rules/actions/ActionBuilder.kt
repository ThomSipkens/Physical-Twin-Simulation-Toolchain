package com.github.ThomSipkens.system.rules.actions

import com.github.ThomSipkens.system.rules.RuleOperations
import com.github.ThomSipkens.system.rules.actions.selections.Selection
import com.github.ThomSipkens.system.rules.actions.selections.SelectionBuilder
import com.github.ThomSipkens.system.rules.conditions.Condition
import com.github.ThomSipkens.system.rules.conditions.DefaultCondition
import com.github.ThomSipkens.system.variables.Var
import com.github.ThomSipkens.util.DSLTag

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

@DSLTag
sealed interface RuleAction : RuleOperations {
    fun update(varName : String, value : Expression)
    fun update(varName : String, value : Condition)
    fun update(varName : String, value : Var)
    fun update(varName : String, value : Number)
    fun update(varName : String, value : UByte)
    fun update(varName : String, value : UShort)
    fun update(varName : String, value : UInt)
    fun update(varName : String, value : ULong)
    fun update(varName : String, value : String)
    fun update(varName : String, value : Char)
    fun update(varName : String, value : Boolean)
    fun select(range : IntRange = 1..1, seed : Long? = null, init : Selection.() -> Unit)
    fun select(amount : Int, seed : Long? = null, init : Selection.() -> Unit)
}

// Build an Action component
internal class ActionBuilder(override val subsystemName : String) : RuleAction {
    private val actionList = mutableListOf<Action>()
    private val selectionBuilders = mutableListOf<SelectionBuilder>()

    // Create updates for the Action component

    override fun update(varName : String, value : Expression) {
        actionList.add(ExpressionAction(varName, value))
    }

    override fun update(varName : String, value : Condition) {
        actionList.add(ConditionAction(varName, value))
    }

    override fun update(varName : String, value : Var) {
        update(varName, VariableExpression(value, subsystemName))
    }

    override fun update(varName : String, value : Number) {
        update(varName, DefaultExpression(value))
    }

    override fun update(varName : String, value : UByte) {
        update(varName, DefaultExpression(value))
    }

    override fun update(varName : String, value : UShort) {
        update(varName, DefaultExpression(value))
    }

    override fun update(varName : String, value : UInt) {
        update(varName, DefaultExpression(value))
    }

    override fun update(varName : String, value : ULong) {
        update(varName, DefaultExpression(value))
    }

    override fun update(varName : String, value : String) {
        update(varName, DefaultExpression(value))
    }

    override fun update(varName : String, value : Char) {
        update(varName, DefaultExpression(value))
    }

    // Here we pick Condition, because Expressions cannot be a boolean.
    override fun update(varName : String, value : Boolean) {
        update(varName, DefaultCondition(value))
    }

    // Create a range selection for the Action component
    override fun select(range : IntRange, seed : Long?, init : Selection.() -> Unit) {
        if (range.first < 0) {
            throw Exception("[Selection] - Error - Could not register selection because the range starts at less than or equal to 0.")
        }
        val selectBuilder = SelectionBuilder(range, seed, subsystemName)
        selectBuilder.init()
        selectionBuilders.add(selectBuilder)
    }

    // Create an int selection for the Action component
    override fun select(amount : Int, seed : Long?, init : Selection.() -> Unit) {
        if (amount <= 0) {
            throw Exception("[Selection] - Error - Could not register selection because the amount is less than or equal to 0.")
        }
        val selectBuilder = SelectionBuilder(amount..amount, seed, subsystemName)
        selectBuilder.init()
        selectionBuilders.add(selectBuilder)
    }

    fun build() : ActionComponent {
        return ActionComponent(actionList.toList(),selectionBuilders.map { it.build() })
    }
}