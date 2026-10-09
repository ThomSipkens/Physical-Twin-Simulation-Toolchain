package com.github.ThomSipkens.system.rules.actions

import com.github.ThomSipkens.util.DSLTag
import com.github.ThomSipkens.system.rules.Variable
import com.github.ThomSipkens.system.rules.actions.selections.Selection
import com.github.ThomSipkens.system.rules.actions.selections.SelectionBuilder
import com.github.ThomSipkens.system.rules.conditions.Condition
import com.github.ThomSipkens.system.rules.conditions.DefaultCondition

@DSLTag
sealed interface RuleAction {
    fun update(varName : String, value : Expression, preserveType: Boolean = true)
    fun update(varName : String, value : Variable, preserveType: Boolean = true)
    fun update(varName : String, value : Number, preserveType: Boolean = true)
    fun update(varName : String, value : UByte, preserveType: Boolean = true)
    fun update(varName : String, value : UShort, preserveType: Boolean = true)
    fun update(varName : String, value : UInt, preserveType: Boolean = true)
    fun update(varName : String, value : ULong, preserveType: Boolean = true)
    fun update(varName : String, value : String, preserveType: Boolean = true)
    fun update(varName : String, value : Char, preserveType: Boolean = true)
    fun update(varName : String, value : Boolean, preserveType: Boolean = true)
    fun select(range : IntRange = 1..1, seed : Long? = null, init : Selection.() -> Unit)
    fun select(amount : Int, seed : Long? = null, init : Selection.() -> Unit)
}

internal class ActionBuilder(val subsystemName : String) : RuleAction {
    private val actionList = mutableListOf<Action>()
    private val selectionBuilders = mutableListOf<SelectionBuilder>()

    override fun update(varName : String, value : Expression, preserveType : Boolean) {
        actionList.add(ExpressionAction(varName, value, preserveType))
    }

    fun update(varName : String, value : Condition, preserveType : Boolean = true) {
        actionList.add(ConditionAction(varName, value, preserveType))
    }

    override fun update(varName : String, value : Variable, preserveType : Boolean) {
        update(varName, VariableExpression(value, subsystemName), preserveType)
    }

    override fun update(varName : String, value : Number, preserveType : Boolean) {
        update(varName, DefaultExpression(value), preserveType)
    }

    override fun update(varName : String, value : UByte, preserveType : Boolean) {
        update(varName, DefaultExpression(value), preserveType)
    }

    override fun update(varName : String, value : UShort, preserveType : Boolean) {
        update(varName, DefaultExpression(value), preserveType)
    }

    override fun update(varName : String, value : UInt, preserveType : Boolean) {
        update(varName, DefaultExpression(value), preserveType)
    }

    override fun update(varName : String, value : ULong, preserveType : Boolean) {
        update(varName, DefaultExpression(value), preserveType)
    }

    override fun update(varName : String, value : String, preserveType : Boolean) {
        update(varName, DefaultExpression(value), preserveType)
    }

    override fun update(varName : String, value : Char, preserveType : Boolean) {
        update(varName, DefaultExpression(value), preserveType)
    }

    // Here we pick Condition, because Expressions cannot be a boolean.
    override fun update(varName : String, value : Boolean, preserveType : Boolean) {
        update(varName, DefaultCondition(value), preserveType)
    }

    override fun select(range : IntRange, seed : Long?, init : Selection.() -> Unit) {
        if (range.first <= 0) {
            throw Exception("[Selection] - Error - Could not register selection because the range starts at less than or equal to 0.")
        }
        val selectBuilder = SelectionBuilder(range, seed, subsystemName)
        selectBuilder.init()
        selectionBuilders.add(selectBuilder)
    }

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