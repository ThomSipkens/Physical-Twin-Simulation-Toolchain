package com.github.thomSipkens.system.rules.conditions

import com.github.thomSipkens.system.rules.actions.RuleExpression
import com.github.thomSipkens.emulator.state.State

sealed interface RuleCondition {
    var typeSensitive : Boolean
    // Default condition should be true
    fun evaluate(state : State) : Boolean
}

class DefaultRuleCondition(val result : Boolean, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state : State) : Boolean {
        return result
    }
}

class NotVarRuleCondition(val varName : String, val subsystemName: String, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state: State): Boolean {
        val value = state.getValue(varName, subsystemName)

        if (value is Boolean) {
            return !value
        }
        throw Exception("[System] - Error - Could not evaluate 'NOT(Variable)'. The input variable of the function was not a Boolean.")
    }
}

class NotExpressionRuleCondition(val expression : RuleExpression, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state: State): Boolean {
        val value = expression.compute(state)

        if (value is Boolean) {
            return !value
        }
        throw Exception("[System] - Error - Could not evaluate 'NOT(Expression)'. The input expression did not result in a Boolean.")
    }
}

class NotConditionRuleCondition(val condition : RuleCondition, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state: State): Boolean {
        return !condition.evaluate(state)
    }

}

class VarRuleCondition(val varName : String, val targetValue : Any, val subsystemName: String, val operator : String, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state : State) : Boolean {
        val value = state.getValue(varName, subsystemName)

        return evaluateCondition(value, targetValue, typeSensitive, operator)
    }
}

class VarVarRuleCondition(val varName1 : String, val varName2 : String, val subsystemName : String, val operator : String, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state : State) : Boolean {
        val value = state.getValue(varName1, subsystemName)
        val targetValue = state.getValue(varName2,subsystemName)

        return evaluateCondition(value, targetValue, typeSensitive, operator)
    }
}

class VarExpressionRuleCondition(val varName1 : String, val expression : RuleExpression, val subsystemName : String, val operator : String, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state : State) : Boolean {
        val value = state.getValue(varName1, subsystemName)
        val targetValue = expression.compute(state)

        return evaluateCondition(value, targetValue, typeSensitive, operator)
    }
}

class ExpressionExpressionRuleCondition(val expression1 : RuleExpression, val expression2 : RuleExpression, val operator : String, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state: State): Boolean {
        val value = expression1.compute(state)
        val targetValue = expression2.compute(state)

        return evaluateCondition(value, targetValue, typeSensitive, operator)
    }
}

class ExpressionRuleCondition(val expression : RuleExpression, val targetValue : Any, val operator : String, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state: State): Boolean {
        val value = expression.compute(state)

        return evaluateCondition(value, targetValue, typeSensitive, operator)
    }

}

class RuleConditionBoolRuleCondition(val condition : RuleCondition, val targetValue : Boolean, val operator : String, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state: State): Boolean {
        val value = condition.evaluate(state)

        return evaluateCondition(value, targetValue, typeSensitive, operator)
    }
}

class RuleConditionVarRuleCondition(val condition : RuleCondition, val varName : String, val operator : String, val subsystemName : String, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state: State): Boolean {
        val value = condition.evaluate(state)
        val targetValue = state.getValue(varName, subsystemName)

        return evaluateCondition(value, targetValue, typeSensitive, operator)
    }
}

class RuleConditionRuleExpressionRuleCondition(val condition : RuleCondition, val expression : RuleExpression, val operator: String, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state: State): Boolean {
        val value = condition.evaluate(state)
        val targetValue = expression.compute(state)

        return evaluateCondition(value, targetValue, typeSensitive, operator)
    }
}

class RuleConditionRuleCondition(val condition1 : RuleCondition, val condition2 : RuleCondition, val operator: String, override var typeSensitive: Boolean = false) : RuleCondition {
    override fun evaluate(state: State): Boolean {
        val value = condition1.evaluate(state)
        val targetValue = condition2.evaluate(state)

        return evaluateCondition(value, targetValue, typeSensitive, operator)
    }

}