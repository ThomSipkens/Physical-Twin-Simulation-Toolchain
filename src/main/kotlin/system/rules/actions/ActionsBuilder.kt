package com.github.thomSipkens.system.rules.actions

import com.github.thomSipkens.system.rules.UpdateAction
import com.github.thomSipkens.system.rules.UpdateConditionAction
import com.github.thomSipkens.system.rules.UpdateExpressionAction
import com.github.thomSipkens.system.rules.Variable
import com.github.thomSipkens.system.rules.actions.selections.SelectBuilder
import com.github.thomSipkens.system.rules.actions.selections.Selection
import com.github.thomSipkens.system.rules.conditions.DefaultRuleCondition
import com.github.thomSipkens.system.rules.conditions.RuleCondition

class ActionsBuilder(val subsystemName: String) {
    private val actions = mutableListOf<UpdateAction>()
    private val selectionBuilders = mutableListOf<SelectBuilder>()

    fun update(varName : String, value : RuleExpression, preserveType : Boolean = true) {
        actions.add(UpdateExpressionAction(varName, value, preserveType))
    }

    fun update(varName : String, value : RuleCondition, preserveType : Boolean = true) {
        actions.add(UpdateConditionAction(varName, value, preserveType))
    }

    fun update(varName : String, value : Variable, preserveType : Boolean = true) {
        update(varName, VariableRuleExpression(value, subsystemName), preserveType)
    }

    fun update(varName : String, value : Number, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), preserveType)
    }

    fun update(varName : String, value : UByte, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), preserveType)
    }

    fun update(varName : String, value : UShort, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), preserveType)
    }

    fun update(varName : String, value : UInt, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), preserveType)
    }

    fun update(varName : String, value : ULong, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), preserveType)
    }

    fun update(varName : String, value : String, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), preserveType)
    }

    fun update(varName : String, value : Char, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), preserveType)
    }

    // Here we pick Condition, because Expressions cannot be a boolean.
    fun update(varName : String, value : Boolean, preserveType : Boolean = true) {
        update(varName, DefaultRuleCondition(value), preserveType)
    }

    fun select(range : IntRange = 1..1, seed : Long? = null, init : SelectBuilder.() -> Unit) {
        val selectBuilder = SelectBuilder(range, seed, subsystemName)
        selectBuilder.init()
        selectionBuilders.add(selectBuilder)
    }

    fun select(amount : Int, seed : Long? = null, init : SelectBuilder.() -> Unit) {
        val selectBuilder = SelectBuilder(amount..amount, seed, subsystemName)
        selectBuilder.init()
        selectionBuilders.add(selectBuilder)
    }

    fun build(): Actions {
        val selections : List<Selection> = selectionBuilders.map { it.build() }
        return Actions(actions, selections)
    }
}