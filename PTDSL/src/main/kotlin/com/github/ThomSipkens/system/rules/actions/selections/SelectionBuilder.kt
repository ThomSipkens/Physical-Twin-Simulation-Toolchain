package com.github.ThomSipkens.system.rules.actions.selections

import com.github.ThomSipkens.util.DSLTag
import com.github.ThomSipkens.system.rules.RuleOperations
import com.github.ThomSipkens.system.rules.Variable
import com.github.ThomSipkens.system.rules.actions.Action
import com.github.ThomSipkens.system.rules.actions.ConditionAction
import com.github.ThomSipkens.system.rules.actions.DefaultExpression
import com.github.ThomSipkens.system.rules.actions.Expression
import com.github.ThomSipkens.system.rules.actions.ExpressionAction
import com.github.ThomSipkens.system.rules.actions.VariableExpression
import com.github.ThomSipkens.system.rules.conditions.Condition
import com.github.ThomSipkens.system.rules.conditions.DefaultCondition

@DSLTag
sealed interface Selection : RuleOperations {
    fun update(varName : String, value : Expression, weight: Double, preserveType : Boolean = true)
    fun update(varName : String, value : Condition, weight: Double, preserveType : Boolean = true)
    fun update(varName : String, value : Variable, weight: Double, preserveType : Boolean = true)
    fun update(varName : String, value : Number, weight: Double, preserveType : Boolean = true)
    fun update(varName : String, value : UByte, weight: Double, preserveType : Boolean = true)
    fun update(varName : String, value : UShort, weight: Double, preserveType : Boolean = true)
    fun update(varName : String, value : UInt, weight: Double, preserveType : Boolean = true)
    fun update(varName : String, value : ULong, weight: Double, preserveType : Boolean = true)
    fun update(varName : String, value : String, weight: Double, preserveType : Boolean = true)
    fun update(varName : String, value : Char, weight: Double, preserveType : Boolean = true)
    fun update(varName : String, value : Boolean, weight: Double, preserveType : Boolean = true)
}

internal class SelectionBuilder(val range : IntRange, val seed : Long?, override val subsystemName: String) : Selection {
    private val options = mutableListOf<Action>()

    override fun update(varName : String, value : Expression, weight : Double, preserveType : Boolean) {
        options.add(ExpressionAction(varName, value, preserveType, weight))
    }

    override fun update(varName : String, value : Condition, weight : Double, preserveType : Boolean) {
        options.add(ConditionAction(varName, value, preserveType, weight))
    }

    override fun update(varName : String, value : Variable, weight : Double, preserveType : Boolean) {
        update(varName, VariableExpression(value, subsystemName), weight, preserveType)
    }

    override fun update(varName : String, value : Number, weight : Double, preserveType : Boolean) {
        update(varName, DefaultExpression(value), weight, preserveType)
    }

    override fun update(varName : String, value : UByte, weight : Double, preserveType : Boolean) {
        update(varName, DefaultExpression(value), weight, preserveType)
    }

    override fun update(varName : String, value : UShort, weight : Double, preserveType : Boolean) {
        update(varName, DefaultExpression(value), weight, preserveType)
    }

    override fun update(varName : String, value : UInt, weight : Double, preserveType : Boolean) {
        update(varName, DefaultExpression(value), weight, preserveType)
    }

    override fun update(varName : String, value : ULong, weight : Double, preserveType : Boolean) {
        update(varName, DefaultExpression(value), weight, preserveType)
    }

    override fun update(varName : String, value : String, weight : Double, preserveType : Boolean) {
        update(varName, DefaultExpression(value), weight, preserveType)
    }

    override fun update(varName : String, value : Char, weight : Double, preserveType : Boolean) {
        update(varName, DefaultExpression(value), weight, preserveType)
    }

    // Here we pick Condition, because Expressions cannot be a boolean.
    override fun update(varName : String, value : Boolean, weight : Double, preserveType : Boolean) {
        update(varName, DefaultCondition(value), weight, preserveType)
    }

    fun build() : SelectionComponent {
        if (options.size < range.last) {
            throw Exception("[Selection] - Error - Could not construct SelectionComponent because the range/amount exceeds the amount of options.")
        }
        return SelectionComponent(range, seed, options.toList())
    }
}