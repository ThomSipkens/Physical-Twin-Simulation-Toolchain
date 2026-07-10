package com.github.thomSipkens.system.rules.actions.selections

import com.github.thomSipkens.system.rules.UpdateAction
import com.github.thomSipkens.system.rules.UpdateConditionAction
import com.github.thomSipkens.system.rules.UpdateExpressionAction
import com.github.thomSipkens.system.rules.Variable
import com.github.thomSipkens.system.rules.actions.BasicRuleExpression
import com.github.thomSipkens.system.rules.actions.RuleExpression
import com.github.thomSipkens.system.rules.actions.VariableRuleExpression
import com.github.thomSipkens.system.rules.conditions.DefaultRuleCondition
import com.github.thomSipkens.system.rules.conditions.RuleCondition

class SelectBuilder(val range : IntRange, val seed : Long?, val subsystemName: String) {
    private val options = mutableListOf<UpdateAction>()

    fun update(varName : String, value : RuleExpression, weight : Double, preserveType : Boolean = true) {
        options.add(UpdateExpressionAction(varName, value, preserveType, weight))
    }

    fun update(varName : String, value : RuleCondition, weight : Double, preserveType : Boolean = true) {
        options.add(UpdateConditionAction(varName, value, preserveType, weight))
    }

    fun update(varName : String, value : Variable, weight : Double, preserveType : Boolean = true) {
        update(varName, VariableRuleExpression(value, subsystemName), weight, preserveType)
    }

    fun update(varName : String, value : Number, weight : Double, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), weight, preserveType)
    }

    fun update(varName : String, value : UByte, weight : Double, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), weight, preserveType)
    }

    fun update(varName : String, value : UShort, weight : Double, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), weight, preserveType)
    }

    fun update(varName : String, value : UInt, weight : Double, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), weight, preserveType)
    }

    fun update(varName : String, value : ULong, weight : Double, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), weight, preserveType)
    }

    fun update(varName : String, value : String, weight : Double, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), weight, preserveType)
    }

    fun update(varName : String, value : Char, weight : Double, preserveType : Boolean = true) {
        update(varName, BasicRuleExpression(value), weight, preserveType)
    }

    // Here we pick Condition, because Expressions cannot be a boolean.
    fun update(varName : String, value : Boolean, weight : Double, preserveType : Boolean = true) {
        update(varName, DefaultRuleCondition(value), weight, preserveType)
    }

    fun build() : Selection{
        return Selection(range, seed, options)
    }
}