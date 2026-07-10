package com.github.thomSipkens.system.rules.actions

import com.github.thomSipkens.system.rules.Variable
import com.github.thomSipkens.system.rules.conditions.RuleCondition
import com.github.thomSipkens.emulator.state.State
import com.github.thomSipkens.system.rules.expressions.computeExpression

sealed interface RuleExpression {
    // The compute function does not only compute the value of the expression, it also performs multiple checks to ensure that the variable
    // can take the result. After running this, you can safely apply the result to the intended variable without extra checks.
    // You might still want to change the result to preserve the type.
    fun compute(state : State) : Any
}

// Think carefully about using this with the incorrect types. It is any for ease of use.
class BasicRuleExpression(val v : Any) : RuleExpression {
    override fun compute(state : State) : Any {
        return v
    }
}

class VariableRuleExpression(val v : Variable, val subsystemName: String) : RuleExpression {
    override fun compute(state : State) : Any {
        return state.getValue(v.name, subsystemName)
    }
}

class VariableBasicRuleExpression(val varName : String, val value : Any, val operator : String, val subsystemName: String) : RuleExpression {
    override fun compute(state : State) : Any {
        return computeExpression(state.getValue(varName, subsystemName), value, operator, state.getOverflowSetting())
    }
}

class RuleExpressionBasicRuleExpression(val expression : RuleExpression, val value : Any, val operator : String) : RuleExpression {
    override fun compute(state : State) : Any {
        return computeExpression(expression.compute(state), value, operator, state.getOverflowSetting())
    }
}

class VariableVariableRuleExpression(val v1 : String, val v2 : String, val operator : String, val subsystemName: String) : RuleExpression {
    override fun compute(state : State) : Any {
        return computeExpression(
            state.getValue(v1, subsystemName),
            state.getValue(v2, subsystemName),
            operator,
            state.getOverflowSetting()
        )
    }
}

class VariableRuleExpressionRuleExpression(val varName : String, val expression : RuleExpression, val operator : String, val subsystemName: String) : RuleExpression {
    override fun compute(state : State) : Any {
        return computeExpression(
            state.getValue(varName, subsystemName),
            expression.compute(state),
            operator,
            state.getOverflowSetting()
        )
    }
}

class RuleExpressionRuleExpression(val expr1 : RuleExpression, val expr2 : RuleExpression, val operator : String) : RuleExpression {
    override fun compute(state : State) : Any {
        return computeExpression(expr1.compute(state), expr2.compute(state), operator, state.getOverflowSetting())
    }
}

class RuleConditionBasicRuleExpression(val condition : RuleCondition, val value : String, val operator : String) : RuleExpression {
    override fun compute(state: State): Any {
        return computeExpression(condition.evaluate(state), value, operator, state.getOverflowSetting())
    }
}

class RuleConditionVarRuleExpression(val condition : RuleCondition, val varName : String, val operator: String, val subSystemName: String) : RuleExpression {
    override fun compute(state : State) : Any {
        return computeExpression(
            condition.evaluate(state),
            state.getValue(varName, subSystemName),
            operator,
            state.getOverflowSetting()
        )
    }
}

class RuleConditionRuleExpressionRuleExpression(val condition : RuleCondition, val expression : RuleExpression, val operator : String) : RuleExpression {
    override fun compute(state: State): Any {
        return computeExpression(
            condition.evaluate(state),
            expression.compute(state),
            operator,
            state.getOverflowSetting()
        )
    }
}