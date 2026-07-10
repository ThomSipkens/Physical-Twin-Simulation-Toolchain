package com.github.thomSipkens.system.rules

import com.github.thomSipkens.system.rules.actions.ActionsBuilder
import com.github.thomSipkens.system.rules.conditions.ConditionBuilder
import com.github.thomSipkens.system.rules.conditions.DefaultRuleCondition
import com.github.thomSipkens.system.rules.conditions.ExpressionExpressionRuleCondition
import com.github.thomSipkens.system.rules.conditions.ExpressionRuleCondition
import com.github.thomSipkens.system.rules.conditions.NotConditionRuleCondition
import com.github.thomSipkens.system.rules.conditions.NotExpressionRuleCondition
import com.github.thomSipkens.system.rules.conditions.NotVarRuleCondition
import com.github.thomSipkens.system.rules.conditions.RuleCondition
import com.github.thomSipkens.system.rules.conditions.RuleConditionBoolRuleCondition
import com.github.thomSipkens.system.rules.conditions.RuleConditionRuleCondition
import com.github.thomSipkens.system.rules.conditions.RuleConditionRuleExpressionRuleCondition
import com.github.thomSipkens.system.rules.conditions.RuleConditionVarRuleCondition
import com.github.thomSipkens.system.rules.conditions.VarExpressionRuleCondition
import com.github.thomSipkens.system.rules.conditions.VarRuleCondition
import com.github.thomSipkens.system.rules.conditions.VarVarRuleCondition
import com.github.thomSipkens.system.rules.actions.RuleConditionBasicRuleExpression
import com.github.thomSipkens.system.rules.actions.RuleConditionRuleExpressionRuleExpression
import com.github.thomSipkens.system.rules.actions.RuleConditionVarRuleExpression
import com.github.thomSipkens.system.rules.actions.RuleExpression
import com.github.thomSipkens.system.rules.actions.RuleExpressionBasicRuleExpression
import com.github.thomSipkens.system.rules.actions.RuleExpressionRuleExpression
import com.github.thomSipkens.system.rules.actions.VariableBasicRuleExpression
import com.github.thomSipkens.system.rules.actions.VariableRuleExpressionRuleExpression
import com.github.thomSipkens.system.rules.actions.VariableVariableRuleExpression

class RuleBuilder(val subsystemName : String) {
    private val actionsBuilder = ActionsBuilder(subsystemName)
    private val conditionBuilder = ConditionBuilder(subsystemName)

    fun condition(init: ConditionBuilder.() -> Unit) {
        conditionBuilder.init()
    }

    fun action(init: ActionsBuilder.() -> Unit) {
        actionsBuilder.init()
    }

    fun v(v : String) : Variable {
        return Variable(v)
    }

    //TODO: Check out generics

    // Variables + Basic Types
    // Boolean is only relevant for String + Boolean
    operator fun Variable.plus(inc : Number) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "+", subsystemName)
    operator fun Variable.plus(inc : UByte) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "+", subsystemName)
    operator fun Variable.plus(inc : UShort) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "+", subsystemName)
    operator fun Variable.plus(inc : UInt) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "+", subsystemName)
    operator fun Variable.plus(inc : ULong) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "+", subsystemName)
    operator fun Variable.plus(inc : String) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "+", subsystemName)
    operator fun Variable.plus(inc : Char) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "+", subsystemName)
    operator fun Variable.plus(inc : Boolean) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "+", subsystemName)
    operator fun Number.plus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "+", subsystemName)
    operator fun UByte.plus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "+", subsystemName)
    operator fun UShort.plus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "+", subsystemName)
    operator fun UInt.plus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "+", subsystemName)
    operator fun ULong.plus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "+", subsystemName)
    operator fun String.plus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "+", subsystemName)
    operator fun Char.plus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "+", subsystemName)
    operator fun Boolean.plus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "+", subsystemName)

    // Variables - Basic Types
    operator fun Variable.minus(inc : Number) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "-", subsystemName)
    operator fun Variable.minus(inc : UByte) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "-", subsystemName)
    operator fun Variable.minus(inc : UShort) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "-", subsystemName)
    operator fun Variable.minus(inc : UInt) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "-", subsystemName)
    operator fun Variable.minus(inc : ULong) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "-", subsystemName)
    operator fun Variable.minus(inc : String) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "-", subsystemName)
    operator fun Variable.minus(inc : Char) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "-", subsystemName)
    operator fun Number.minus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "-", subsystemName)
    operator fun UByte.minus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "-", subsystemName)
    operator fun UShort.minus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "-", subsystemName)
    operator fun UInt.minus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "-", subsystemName)
    operator fun ULong.minus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "-", subsystemName)
    operator fun String.minus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "-", subsystemName)
    operator fun Char.minus(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "-", subsystemName)

    // Variable * Basic Types (Strings and Chars do not support this)
    operator fun Variable.times(inc : Number) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "*", subsystemName)
    operator fun Variable.times(inc : UByte) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "*", subsystemName)
    operator fun Variable.times(inc : UShort) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "*", subsystemName)
    operator fun Variable.times(inc : UInt) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "*", subsystemName)
    operator fun Variable.times(inc : ULong) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "*", subsystemName)
    operator fun Number.times(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "*", subsystemName)
    operator fun UByte.times(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "*", subsystemName)
    operator fun UShort.times(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "*", subsystemName)
    operator fun UInt.times(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "*", subsystemName)
    operator fun ULong.times(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "*", subsystemName)

    // Variable / Basic Types (Strings and Chars do not support this)
    operator fun Variable.div(inc : Number) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "/", subsystemName)
    operator fun Variable.div(inc : UByte) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "/", subsystemName)
    operator fun Variable.div(inc : UShort) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "/", subsystemName)
    operator fun Variable.div(inc : UInt) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "/", subsystemName)
    operator fun Variable.div(inc : ULong) : VariableBasicRuleExpression = VariableBasicRuleExpression(this.name, inc, "/", subsystemName)
    operator fun Number.div(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "/", subsystemName)
    operator fun UByte.div(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "/", subsystemName)
    operator fun UShort.div(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "/", subsystemName)
    operator fun UInt.div(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "/", subsystemName)
    operator fun ULong.div(v : Variable) : VariableBasicRuleExpression = VariableBasicRuleExpression(v.name, this, "/", subsystemName)

    // RuleExpression + Basic Types
    // Boolean is only relevant for String + Boolean
    operator fun RuleExpression.plus(inc : Number) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "+")
    operator fun RuleExpression.plus(inc : UByte) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "+")
    operator fun RuleExpression.plus(inc : UShort) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "+")
    operator fun RuleExpression.plus(inc : UInt) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "+")
    operator fun RuleExpression.plus(inc : ULong) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "+")
    operator fun RuleExpression.plus(inc : String) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "+")
    operator fun RuleExpression.plus(inc : Char) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "+")
    operator fun RuleExpression.plus(inc : Boolean) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "+")
    operator fun Number.plus(expr: RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "+")
    operator fun UByte.plus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "+")
    operator fun UShort.plus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "+")
    operator fun UInt.plus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "+")
    operator fun ULong.plus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "+")
    operator fun String.plus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "+")
    operator fun Char.plus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "+")
    operator fun Boolean.plus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "+")

    // RuleExpression - Basic Types
    operator fun RuleExpression.minus(inc : Number) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "-")
    operator fun RuleExpression.minus(inc : UByte) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "-")
    operator fun RuleExpression.minus(inc : UShort) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "-")
    operator fun RuleExpression.minus(inc : UInt) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "-")
    operator fun RuleExpression.minus(inc : ULong) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "-")
    operator fun RuleExpression.minus(inc : String) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "-")
    operator fun RuleExpression.minus(inc : Char) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "-")
    operator fun Number.minus(expr: RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "-")
    operator fun UByte.minus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "-")
    operator fun UShort.minus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "-")
    operator fun UInt.minus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "-")
    operator fun ULong.minus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "-")
    operator fun String.minus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "-")
    operator fun Char.minus(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "-")

    // RuleExpression * Basic Types (Strings and Chars do not support this)
    operator fun RuleExpression.times(inc : Number) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "*")
    operator fun RuleExpression.times(inc : UByte) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "*")
    operator fun RuleExpression.times(inc : UShort) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "*")
    operator fun RuleExpression.times(inc : UInt) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "*")
    operator fun RuleExpression.times(inc : ULong) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "*")
    operator fun Number.times(expr: RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "*")
    operator fun UByte.times(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "*")
    operator fun UShort.times(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "*")
    operator fun UInt.times(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "*")
    operator fun ULong.times(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "*")

    // RuleExpression / Basic Types (Strings and Chars do not support this)
    operator fun RuleExpression.div(inc : Number) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "/")
    operator fun RuleExpression.div(inc : UByte) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "/")
    operator fun RuleExpression.div(inc : UShort) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "/")
    operator fun RuleExpression.div(inc : UInt) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "/")
    operator fun RuleExpression.div(inc : ULong) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(this, inc, "/")
    operator fun Number.div(expr: RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "/")
    operator fun UByte.div(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "/")
    operator fun UShort.div(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "/")
    operator fun UInt.div(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "/")
    operator fun ULong.div(expr : RuleExpression) : RuleExpressionBasicRuleExpression = RuleExpressionBasicRuleExpression(expr, this, "/")


    // Variables + Variables
    operator fun Variable.plus(v : Variable) : VariableVariableRuleExpression = VariableVariableRuleExpression(this.name, v.name, "+", subsystemName)

    // Variables - Variables
    operator fun Variable.minus(v : Variable) : VariableVariableRuleExpression = VariableVariableRuleExpression(this.name, v.name, "-", subsystemName)

    // Variables * Variables
    operator fun Variable.times(v : Variable) : VariableVariableRuleExpression = VariableVariableRuleExpression(this.name, v.name, "*", subsystemName)

    // Variables / Variables
    operator fun Variable.div(v : Variable) : VariableVariableRuleExpression = VariableVariableRuleExpression(this.name, v.name, "/", subsystemName)

    // Variables + RuleExpression
    operator fun Variable.plus(expr : RuleExpression) : VariableRuleExpressionRuleExpression = VariableRuleExpressionRuleExpression(this.name, expr, "+", subsystemName)
    operator fun RuleExpression.plus(v : Variable) : VariableRuleExpressionRuleExpression = VariableRuleExpressionRuleExpression(v.name, this, "+", subsystemName)

    // Variables - RuleExpression
    operator fun Variable.minus(expr : RuleExpression) : VariableRuleExpressionRuleExpression = VariableRuleExpressionRuleExpression(this.name, expr, "-", subsystemName)
    operator fun RuleExpression.minus(v : Variable) : VariableRuleExpressionRuleExpression = VariableRuleExpressionRuleExpression(v.name, this, "-", subsystemName)

    // Variables * RuleExpression
    operator fun Variable.times(expr : RuleExpression) : VariableRuleExpressionRuleExpression = VariableRuleExpressionRuleExpression(this.name, expr, "*", subsystemName)
    operator fun RuleExpression.times(v : Variable) : VariableRuleExpressionRuleExpression = VariableRuleExpressionRuleExpression(v.name, this, "*", subsystemName)

    // Variables / RuleExpression
    operator fun Variable.div(expr : RuleExpression) : VariableRuleExpressionRuleExpression = VariableRuleExpressionRuleExpression(this.name, expr, "/", subsystemName)
    operator fun RuleExpression.div(v : Variable) : VariableRuleExpressionRuleExpression = VariableRuleExpressionRuleExpression(v.name, this, "/", subsystemName)

    // RuleExpression + RuleExpression
    operator fun RuleExpression.plus(expr : RuleExpression) : RuleExpressionRuleExpression = RuleExpressionRuleExpression(this, expr, "+")

    // RuleExpression - RuleExpression
    operator fun RuleExpression.minus(expr : RuleExpression) : RuleExpressionRuleExpression = RuleExpressionRuleExpression(this, expr, "-")

    // RuleExpression * RuleExpression
    operator fun RuleExpression.times(expr : RuleExpression) : RuleExpressionRuleExpression = RuleExpressionRuleExpression(this, expr, "*")

    // RuleExpression / RuleExpression
    operator fun RuleExpression.div(expr : RuleExpression) : RuleExpressionRuleExpression = RuleExpressionRuleExpression(this, expr, "/")

    // RuleCondition + String
    operator fun RuleCondition.plus(value : String) : RuleConditionBasicRuleExpression = RuleConditionBasicRuleExpression(this, value, "+")
    operator fun String.plus(value : RuleCondition) : RuleConditionBasicRuleExpression = RuleConditionBasicRuleExpression(value, this, "+")

    // RuleCondition + Variable
    operator fun RuleCondition.plus(v : Variable) : RuleConditionVarRuleExpression = RuleConditionVarRuleExpression(this, v.name, "+", subsystemName)
    operator fun Variable.plus(condition : RuleCondition) : RuleConditionVarRuleExpression = RuleConditionVarRuleExpression(condition, this.name, "+", subsystemName)

    // RuleCondition + RuleExpression
    operator fun RuleCondition.plus(expr : RuleExpression) : RuleConditionRuleExpressionRuleExpression = RuleConditionRuleExpressionRuleExpression(this, expr, "+")
    operator fun RuleExpression.plus(condition : RuleCondition) : RuleConditionRuleExpressionRuleExpression = RuleConditionRuleExpressionRuleExpression(condition, this, "+")

    // Above this line: Expressions
    //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
    // Below this line: Conditions


    // By doing it with infix, we can check for the right types compile time.
    infix fun Variable.eq(target : Number) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "eq")
    infix fun Variable.eq(target : UByte) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "eq")
    infix fun Variable.eq(target : UShort) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "eq")
    infix fun Variable.eq(target : UInt) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "eq")
    infix fun Variable.eq(target : ULong) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "eq")
    infix fun Variable.eq(target : String) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "eq")
    infix fun Variable.eq(target : Char) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "eq")
    infix fun Variable.eq(target : Boolean) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "eq")
    infix fun Number.eq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "eq")
    infix fun UByte.eq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "eq")
    infix fun UShort.eq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "eq")
    infix fun UInt.eq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "eq")
    infix fun ULong.eq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "eq")
    infix fun String.eq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "eq")
    infix fun Char.eq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "eq")
    infix fun Boolean.eq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "eq")

    // Variable neq Basic
    infix fun Variable.neq(target : Number) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "neq")
    infix fun Variable.neq(target : UByte) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "neq")
    infix fun Variable.neq(target : UShort) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "neq")
    infix fun Variable.neq(target : UInt) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "neq")
    infix fun Variable.neq(target : ULong) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "neq")
    infix fun Variable.neq(target : String) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "neq")
    infix fun Variable.neq(target : Char) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "neq")
    infix fun Variable.neq(target : Boolean) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "neq")
    infix fun Number.neq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "neq")
    infix fun UByte.neq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "neq")
    infix fun UShort.neq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "neq")
    infix fun UInt.neq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "neq")
    infix fun ULong.neq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "neq")
    infix fun String.neq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "neq")
    infix fun Char.neq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "neq")
    infix fun Boolean.neq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "neq")

    // Variable geq Basic
    // Booleans are not included
    infix fun Variable.geq(target : Number) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "geq")
    infix fun Variable.geq(target : UByte) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "geq")
    infix fun Variable.geq(target : UShort) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "geq")
    infix fun Variable.geq(target : UInt) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "geq")
    infix fun Variable.geq(target : ULong) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "geq")
    infix fun Variable.geq(target : String) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "geq")
    infix fun Variable.geq(target : Char) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "geq")
    infix fun Number.geq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "geq")
    infix fun UByte.geq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "geq")
    infix fun UShort.geq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "geq")
    infix fun UInt.geq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "geq")
    infix fun ULong.geq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "geq")
    infix fun String.geq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "geq")
    infix fun Char.geq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "geq")

    // Variable leq Basic
    // Booleans are not included
    infix fun Variable.leq(target : Number) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "leq")
    infix fun Variable.leq(target : UByte) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "leq")
    infix fun Variable.leq(target : UShort) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "leq")
    infix fun Variable.leq(target : UInt) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "leq")
    infix fun Variable.leq(target : ULong) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "leq")
    infix fun Variable.leq(target : String) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "leq")
    infix fun Variable.leq(target : Char) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "leq")
    infix fun Number.leq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "leq")
    infix fun UByte.leq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "leq")
    infix fun UShort.leq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "leq")
    infix fun UInt.leq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "leq")
    infix fun ULong.leq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "leq")
    infix fun String.leq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "leq")
    infix fun Char.leq(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "leq")

    // Variable gt Basic
    // Booleans are not included
    infix fun Variable.gt(target : Number) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "gt")
    infix fun Variable.gt(target : UByte) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "gt")
    infix fun Variable.gt(target : UShort) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "gt")
    infix fun Variable.gt(target : UInt) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "gt")
    infix fun Variable.gt(target : ULong) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "gt")
    infix fun Variable.gt(target : String) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "gt")
    infix fun Variable.gt(target : Char) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "gt")
    infix fun Number.gt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "gt")
    infix fun UByte.gt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "gt")
    infix fun UShort.gt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "gt")
    infix fun UInt.gt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "gt")
    infix fun ULong.gt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "gt")
    infix fun String.gt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "gt")
    infix fun Char.gt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "gt")

    // Variable lt Basic
    infix fun Variable.lt(target : Number) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "lt")
    infix fun Variable.lt(target : UByte) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "lt")
    infix fun Variable.lt(target : UShort) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "lt")
    infix fun Variable.lt(target : UInt) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "lt")
    infix fun Variable.lt(target : ULong) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "lt")
    infix fun Variable.lt(target : String) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "lt")
    infix fun Variable.lt(target : Char) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "lt")
    infix fun Number.lt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "lt")
    infix fun UByte.lt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "lt")
    infix fun UShort.lt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "lt")
    infix fun UInt.lt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "lt")
    infix fun ULong.lt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "lt")
    infix fun String.lt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "lt")
    infix fun Char.lt(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "lt")

    // RuleExpression eq Basic
    infix fun RuleExpression.eq(target : Number) : RuleCondition = ExpressionRuleCondition(this, target, "eq")
    infix fun RuleExpression.eq(target : UByte) : RuleCondition = ExpressionRuleCondition(this, target, "eq")
    infix fun RuleExpression.eq(target : UShort) : RuleCondition = ExpressionRuleCondition(this, target, "eq")
    infix fun RuleExpression.eq(target : UInt) : RuleCondition = ExpressionRuleCondition(this, target, "eq")
    infix fun RuleExpression.eq(target : ULong) : RuleCondition = ExpressionRuleCondition(this, target, "eq")
    infix fun RuleExpression.eq(target : String) : RuleCondition = ExpressionRuleCondition(this, target, "eq")
    infix fun RuleExpression.eq(target : Char) : RuleCondition = ExpressionRuleCondition(this, target, "eq")
    infix fun RuleExpression.eq(target : Boolean) : RuleCondition = ExpressionRuleCondition(this, target, "eq")
    infix fun Number.eq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "eq")
    infix fun UByte.eq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "eq")
    infix fun UShort.eq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "eq")
    infix fun UInt.eq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "eq")
    infix fun ULong.eq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "eq")
    infix fun String.eq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "eq")
    infix fun Char.eq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "eq")
    infix fun Boolean.eq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "eq")

    // RuleExpression neq Basic
    infix fun RuleExpression.neq(target : Number) : RuleCondition = ExpressionRuleCondition(this, target, "neq")
    infix fun RuleExpression.neq(target : UByte) : RuleCondition = ExpressionRuleCondition(this, target, "neq")
    infix fun RuleExpression.neq(target : UShort) : RuleCondition = ExpressionRuleCondition(this, target, "neq")
    infix fun RuleExpression.neq(target : UInt) : RuleCondition = ExpressionRuleCondition(this, target, "neq")
    infix fun RuleExpression.neq(target : ULong) : RuleCondition = ExpressionRuleCondition(this, target, "neq")
    infix fun RuleExpression.neq(target : String) : RuleCondition = ExpressionRuleCondition(this, target, "neq")
    infix fun RuleExpression.neq(target : Char) : RuleCondition = ExpressionRuleCondition(this, target, "neq")
    infix fun RuleExpression.neq(target : Boolean) : RuleCondition = ExpressionRuleCondition(this, target, "neq")
    infix fun Number.neq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "neq")
    infix fun UByte.neq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "neq")
    infix fun UShort.neq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "neq")
    infix fun UInt.neq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "neq")
    infix fun ULong.neq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "neq")
    infix fun String.neq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "neq")
    infix fun Char.neq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "neq")
    infix fun Boolean.neq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "neq")

    // RuleExpression geq Basic
    // Booleans are not included
    infix fun RuleExpression.geq(target : Number) : RuleCondition = ExpressionRuleCondition(this, target, "geq")
    infix fun RuleExpression.geq(target : UByte) : RuleCondition = ExpressionRuleCondition(this, target, "geq")
    infix fun RuleExpression.geq(target : UShort) : RuleCondition = ExpressionRuleCondition(this, target, "geq")
    infix fun RuleExpression.geq(target : UInt) : RuleCondition = ExpressionRuleCondition(this, target, "geq")
    infix fun RuleExpression.geq(target : ULong) : RuleCondition = ExpressionRuleCondition(this, target, "geq")
    infix fun RuleExpression.geq(target : String) : RuleCondition = ExpressionRuleCondition(this, target, "geq")
    infix fun RuleExpression.geq(target : Char) : RuleCondition = ExpressionRuleCondition(this, target, "geq")
    infix fun Number.geq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "geq")
    infix fun UByte.geq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "geq")
    infix fun UShort.geq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "geq")
    infix fun UInt.geq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "geq")
    infix fun ULong.geq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "geq")
    infix fun String.geq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "geq")
    infix fun Char.geq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "geq")

    // RuleExpression leq Basic
    // Booleans are not included
    infix fun RuleExpression.leq(target : Number) : RuleCondition = ExpressionRuleCondition(this, target, "leq")
    infix fun RuleExpression.leq(target : UByte) : RuleCondition = ExpressionRuleCondition(this, target, "leq")
    infix fun RuleExpression.leq(target : UShort) : RuleCondition = ExpressionRuleCondition(this, target, "leq")
    infix fun RuleExpression.leq(target : UInt) : RuleCondition = ExpressionRuleCondition(this, target, "leq")
    infix fun RuleExpression.leq(target : ULong) : RuleCondition = ExpressionRuleCondition(this, target, "leq")
    infix fun RuleExpression.leq(target : String) : RuleCondition = ExpressionRuleCondition(this, target, "leq")
    infix fun RuleExpression.leq(target : Char) : RuleCondition = ExpressionRuleCondition(this, target, "leq")
    infix fun Number.leq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "leq")
    infix fun UByte.leq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "leq")
    infix fun UShort.leq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "leq")
    infix fun UInt.leq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "leq")
    infix fun ULong.leq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "leq")
    infix fun String.leq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "leq")
    infix fun Char.leq(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "leq")

    // RuleExpression gt Basic
    // Booleans are not included
    infix fun RuleExpression.gt(target : Number) : RuleCondition = ExpressionRuleCondition(this, target, "gt")
    infix fun RuleExpression.gt(target : UByte) : RuleCondition = ExpressionRuleCondition(this, target, "gt")
    infix fun RuleExpression.gt(target : UShort) : RuleCondition = ExpressionRuleCondition(this, target, "gt")
    infix fun RuleExpression.gt(target : UInt) : RuleCondition = ExpressionRuleCondition(this, target, "gt")
    infix fun RuleExpression.gt(target : ULong) : RuleCondition = ExpressionRuleCondition(this, target, "gt")
    infix fun RuleExpression.gt(target : String) : RuleCondition = ExpressionRuleCondition(this, target, "gt")
    infix fun RuleExpression.gt(target : Char) : RuleCondition = ExpressionRuleCondition(this, target, "gt")
    infix fun Number.gt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "gt")
    infix fun UByte.gt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "gt")
    infix fun UShort.gt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "gt")
    infix fun UInt.gt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "gt")
    infix fun ULong.gt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "gt")
    infix fun String.gt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "gt")
    infix fun Char.gt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "gt")

    // RuleExpression lt Basic
    // Booleans are not included
    infix fun RuleExpression.lt(target : Number) : RuleCondition = ExpressionRuleCondition(this, target, "lt")
    infix fun RuleExpression.lt(target : UByte) : RuleCondition = ExpressionRuleCondition(this, target, "lt")
    infix fun RuleExpression.lt(target : UShort) : RuleCondition = ExpressionRuleCondition(this, target, "lt")
    infix fun RuleExpression.lt(target : UInt) : RuleCondition = ExpressionRuleCondition(this, target, "lt")
    infix fun RuleExpression.lt(target : ULong) : RuleCondition = ExpressionRuleCondition(this, target, "lt")
    infix fun RuleExpression.lt(target : String) : RuleCondition = ExpressionRuleCondition(this, target, "lt")
    infix fun RuleExpression.lt(target : Char) : RuleCondition = ExpressionRuleCondition(this, target, "lt")
    infix fun Number.lt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "lt")
    infix fun UByte.lt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "lt")
    infix fun UShort.lt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "lt")
    infix fun UInt.lt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "lt")
    infix fun ULong.lt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "lt")
    infix fun String.lt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "lt")
    infix fun Char.lt(target : RuleExpression) : RuleCondition = ExpressionRuleCondition(target, this, "lt")

    // Variable eq Variable
    infix fun Variable.eq(target : Variable) : RuleCondition = VarVarRuleCondition(this.name, target.name, subsystemName, "eq")

    // Variable neq Variable
    infix fun Variable.neq(target : Variable) : RuleCondition = VarVarRuleCondition(this.name, target.name, subsystemName, "neq")

    // Variable geq Variable
    infix fun Variable.geq(target : Variable) : RuleCondition = VarVarRuleCondition(this.name, target.name, subsystemName, "geq")

    // Variable leq Variable
    infix fun Variable.leq(target : Variable) : RuleCondition = VarVarRuleCondition(this.name, target.name, subsystemName, "leq")

    // Variable gt Variable
    infix fun Variable.gt(target : Variable) : RuleCondition = VarVarRuleCondition(this.name, target.name, subsystemName, "gt")

    // Variable lt Variable
    infix fun Variable.lt(target : Variable) : RuleCondition = VarVarRuleCondition(this.name, target.name, subsystemName, "lt")

    // Variable eq RuleExpression
    infix fun Variable.eq(target : RuleExpression) : RuleCondition = VarExpressionRuleCondition(this.name, target, subsystemName, "eq")
    infix fun RuleExpression.eq(target : Variable) : RuleCondition = VarExpressionRuleCondition(target.name, this, subsystemName, "eq")

    // Variable neq RuleExpression
    infix fun Variable.neq(target : RuleExpression) : RuleCondition = VarExpressionRuleCondition(this.name, target, subsystemName, "neq")
    infix fun RuleExpression.neq(target : Variable) : RuleCondition = VarExpressionRuleCondition(target.name, this, subsystemName, "neq")

    // Variable geq RuleExpression
    infix fun Variable.geq(target : RuleExpression) : RuleCondition = VarExpressionRuleCondition(this.name, target, subsystemName, "geq")
    infix fun RuleExpression.geq(target : Variable) : RuleCondition = VarExpressionRuleCondition(target.name, this, subsystemName, "geq")

    // Variable leq RuleExpression
    infix fun Variable.leq(target : RuleExpression) : RuleCondition = VarExpressionRuleCondition(this.name, target, subsystemName, "leq")
    infix fun RuleExpression.leq(target : Variable) : RuleCondition = VarExpressionRuleCondition(target.name, this, subsystemName, "leq")

    // Variable gt RuleExpression
    infix fun Variable.gt(target : RuleExpression) : RuleCondition = VarExpressionRuleCondition(this.name, target, subsystemName, "gt")
    infix fun RuleExpression.gt(target : Variable) : RuleCondition = VarExpressionRuleCondition(target.name, this, subsystemName, "gt")

    // Variable lt RuleExpression
    infix fun Variable.lt(target : RuleExpression) : RuleCondition = VarExpressionRuleCondition(this.name, target, subsystemName, "lt")
    infix fun RuleExpression.lt(target : Variable) : RuleCondition = VarExpressionRuleCondition(target.name, this, subsystemName, "lt")

    // RuleExpression eq RuleExpression
    infix fun RuleExpression.eq(target : RuleExpression) : RuleCondition = ExpressionExpressionRuleCondition(this, target, "eq")

    // RuleExpression neq RuleExpression
    infix fun RuleExpression.neq(target : RuleExpression) : RuleCondition = ExpressionExpressionRuleCondition(this, target, "neq")

    // RuleExpression geq RuleExpression
    infix fun RuleExpression.geq(target : RuleExpression) : RuleCondition = ExpressionExpressionRuleCondition(this, target, "geq")

    // RuleExpression leq RuleExpression
    infix fun RuleExpression.leq(target : RuleExpression) : RuleCondition = ExpressionExpressionRuleCondition(this, target, "leq")

    // RuleExpression gt RuleExpression
    infix fun RuleExpression.gt(target : RuleExpression) : RuleCondition = ExpressionExpressionRuleCondition(this, target, "gt")

    // RuleExpression lt RuleExpression
    infix fun RuleExpression.lt(target : RuleExpression) : RuleCondition = ExpressionExpressionRuleCondition(this, target, "lt")

    // RuleCondition eq bool
    infix fun RuleCondition.eq(target : Boolean) : RuleCondition = RuleConditionBoolRuleCondition(this, target, "eq")
    infix fun Boolean.eq(target : RuleCondition) : RuleCondition = RuleConditionBoolRuleCondition(target, this, "eq")

    // RuleCondition neq bool
    infix fun RuleCondition.neq(target : Boolean) : RuleCondition = RuleConditionBoolRuleCondition(this, target, "neq")
    infix fun Boolean.neq(target : RuleCondition) : RuleCondition = RuleConditionBoolRuleCondition(target, this, "neq")

    // RuleCondition eq Variable
    infix fun RuleCondition.eq(target : Variable) : RuleCondition = RuleConditionVarRuleCondition(this, target.name, subsystemName, "eq")
    infix fun Variable.eq(target : RuleCondition) : RuleCondition = RuleConditionVarRuleCondition(target, this.name, subsystemName, "eq")

    // RuleCondition neq Variable
    infix fun RuleCondition.neq(target : Variable) : RuleCondition = RuleConditionVarRuleCondition(this, target.name, subsystemName, "neq")
    infix fun Variable.neq(target : RuleCondition) : RuleCondition = RuleConditionVarRuleCondition(target, this.name, subsystemName, "neq")

    // RuleCondition eq RuleExpression
    infix fun RuleCondition.eq(target : RuleExpression) : RuleCondition = RuleConditionRuleExpressionRuleCondition(this, target, "eq")
    infix fun RuleExpression.eq(target : RuleCondition) : RuleCondition = RuleConditionRuleExpressionRuleCondition(target, this, "eq")

    // RuleCondition neq RuleExpression
    infix fun RuleCondition.neq(target : RuleExpression) : RuleCondition = RuleConditionRuleExpressionRuleCondition(this, target, "neq")
    infix fun RuleExpression.neq(target : RuleCondition) : RuleCondition = RuleConditionRuleExpressionRuleCondition(target, this, "neq")

    // RuleCondition eq RuleCondition
    infix fun RuleCondition.eq(target : RuleCondition) : RuleCondition = RuleConditionRuleCondition(this, target, "eq")

    // RuleCondition neq RuleCondition
    infix fun RuleCondition.neq(target : RuleCondition) : RuleCondition = RuleConditionRuleCondition(this, target, "neq")

    // Boolean only operators

    // Variable and bool
    infix fun Variable.and(target : Boolean) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "and")
    infix fun Boolean.and(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "and")

    // Variable or bool
    infix fun Variable.or(target : Boolean) : RuleCondition = VarRuleCondition(this.name, target, subsystemName, "or")
    infix fun Boolean.or(target : Variable) : RuleCondition = VarRuleCondition(target.name, this, subsystemName, "or")

    // Variable and RuleCondition
    infix fun Variable.and(target : RuleCondition) : RuleCondition = RuleConditionVarRuleCondition(target, this.name, subsystemName, "and")
    infix fun RuleCondition.and(target : Variable) : RuleCondition = RuleConditionVarRuleCondition(this, target.name, subsystemName, "and")

    // Variable or RuleCondition
    infix fun Variable.or(target : RuleCondition) : RuleCondition = RuleConditionVarRuleCondition(target, this.name, subsystemName, "or")
    infix fun RuleCondition.or(target : Variable) : RuleCondition = RuleConditionVarRuleCondition(this, target.name, subsystemName, "or")

    // Variable and Variable
    infix fun Variable.and(target : Variable) : RuleCondition = VarVarRuleCondition(this.name, target.name, subsystemName, "and")

    // Variable or Variable
    infix fun Variable.or(target : Variable) : RuleCondition = VarVarRuleCondition(this.name, target.name, subsystemName, "or")

    // RuleCondition and RuleCondition
    infix fun RuleCondition.and(target : RuleCondition) : RuleCondition = RuleConditionRuleCondition(this, target, "and")

    // RuleCondition or RuleCondition
    infix fun RuleCondition.or(target : RuleCondition) : RuleCondition = RuleConditionRuleCondition(this, target, "or")

    fun not(target : Boolean) = DefaultRuleCondition(!target)

    fun not(target : Variable) = NotVarRuleCondition(target.name, subsystemName)

    fun not(target : RuleExpression) = NotExpressionRuleCondition(target)

    fun not(target : RuleCondition) = NotConditionRuleCondition(target)

    fun build() : SystemRule {
        return SystemRule(conditionBuilder.build(), RuleUpdate(actionsBuilder.build()))
    }
}