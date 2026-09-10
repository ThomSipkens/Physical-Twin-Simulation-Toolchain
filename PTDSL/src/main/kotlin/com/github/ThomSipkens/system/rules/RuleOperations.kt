package com.github.ThomSipkens.system.rules

import com.github.ThomSipkens.util.DSLTag
import com.github.ThomSipkens.system.rules.actions.ConditionExpressionExpression
import com.github.ThomSipkens.system.rules.actions.ConditionStringExpression
import com.github.ThomSipkens.system.rules.actions.ConditionVariableExpression
import com.github.ThomSipkens.system.rules.actions.Expression
import com.github.ThomSipkens.system.rules.actions.ExpressionBasicExpression
import com.github.ThomSipkens.system.rules.actions.ExpressionExpressionExpression
import com.github.ThomSipkens.system.rules.actions.VariableBasicExpression
import com.github.ThomSipkens.system.rules.actions.VariableExpressionExpression
import com.github.ThomSipkens.system.rules.actions.VariableVariableExpression
import com.github.ThomSipkens.system.rules.conditions.Condition
import com.github.ThomSipkens.system.rules.conditions.ConditionBoolCondition
import com.github.ThomSipkens.system.rules.conditions.ConditionConditionCondition
import com.github.ThomSipkens.system.rules.conditions.ConditionExpressionCondition
import com.github.ThomSipkens.system.rules.conditions.ConditionVariableCondition
import com.github.ThomSipkens.system.rules.conditions.DefaultCondition
import com.github.ThomSipkens.system.rules.conditions.ExpressionBasicCondition
import com.github.ThomSipkens.system.rules.conditions.ExpressionExpressionCondition
import com.github.ThomSipkens.system.rules.conditions.NotConditionCondition
import com.github.ThomSipkens.system.rules.conditions.NotExpressionCondition
import com.github.ThomSipkens.system.rules.conditions.NotVariableCondition
import com.github.ThomSipkens.system.rules.conditions.VariableBasicCondition
import com.github.ThomSipkens.system.rules.conditions.VariableExpressionCondition
import com.github.ThomSipkens.system.rules.conditions.VariableVariableCondition

// This interface contains all operations that you may use in expressions and conditions.
// To support error correction as soon as possible, they are defined for all supported types instead of Any.
// This makes it more messy, but ultimately more useful to the user and safer for us.

// Making it sealed is impossible due to package structure and frankly it makes sense to not seal a list of operations.
@DSLTag
interface RuleOperations {

    // We have to warn the user that this variable can not be changed because it could allow access to variables that
    // should not be accessed. We cannot hide it completely, as that also hides it within this interface. With this
    // solution, users could still use it to build a string in an expression.
    //@Deprecated("Immutable variable. This is meant for read-only.", level = DeprecationLevel.WARNING)
    val subsystemName : String

    // Function to denote variables. The parameter is deliberately called v to reduce space in an IDE such as IntelliJ.
    fun v(v : String) : Variable = Variable(v)

    //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
    // Expressions

    // Variables + Basic Types
    // Boolean is only relevant for String + Boolean
    operator fun Variable.plus(inc : Number): VariableBasicExpression = VariableBasicExpression(this.name, inc, "+", subsystemName)
    operator fun Variable.plus(inc : UByte) : VariableBasicExpression = VariableBasicExpression(this.name, inc, "+", subsystemName)
    operator fun Variable.plus(inc : UShort) : VariableBasicExpression = VariableBasicExpression(this.name, inc, "+", subsystemName)
    operator fun Variable.plus(inc : UInt) : VariableBasicExpression = VariableBasicExpression(this.name, inc, "+", subsystemName)
    operator fun Variable.plus(inc : ULong) : VariableBasicExpression = VariableBasicExpression(this.name, inc, "+", subsystemName)
    operator fun Variable.plus(inc : String) : VariableBasicExpression = VariableBasicExpression(this.name, inc, "+", subsystemName)
    operator fun Variable.plus(inc : Char) : VariableBasicExpression = VariableBasicExpression(this.name, inc, "+", subsystemName)
    operator fun Variable.plus(inc : Boolean) : VariableBasicExpression = VariableBasicExpression(this.name, inc, "+", subsystemName)
    operator fun Number.plus(v : Variable) : VariableBasicExpression = VariableBasicExpression(v.name, this, "+", subsystemName)
    operator fun UByte.plus(v : Variable) : VariableBasicExpression = VariableBasicExpression(v.name, this, "+", subsystemName)
    operator fun UShort.plus(v : Variable) : VariableBasicExpression = VariableBasicExpression(v.name, this, "+", subsystemName)
    operator fun UInt.plus(v : Variable) : VariableBasicExpression = VariableBasicExpression(v.name, this, "+", subsystemName)
    operator fun ULong.plus(v : Variable) : VariableBasicExpression = VariableBasicExpression(v.name, this, "+", subsystemName)
    operator fun String.plus(v : Variable) : VariableBasicExpression = VariableBasicExpression(v.name, this, "+", subsystemName)
    operator fun Char.plus(v : Variable) : VariableBasicExpression = VariableBasicExpression(v.name, this, "+", subsystemName)
    operator fun Boolean.plus(v : Variable) : VariableBasicExpression = VariableBasicExpression(v.name, this, "+", subsystemName)

    // Variables - Basic Types
    operator fun Variable.minus(dec : Number) : VariableBasicExpression = VariableBasicExpression(this.name, dec, "-", subsystemName)
    operator fun Variable.minus(dec : UByte) : VariableBasicExpression = VariableBasicExpression(this.name, dec, "-", subsystemName)
    operator fun Variable.minus(dec : UShort) : VariableBasicExpression = VariableBasicExpression(this.name, dec, "-", subsystemName)
    operator fun Variable.minus(dec : UInt) : VariableBasicExpression = VariableBasicExpression(this.name, dec, "-", subsystemName)
    operator fun Variable.minus(dec : ULong) : VariableBasicExpression = VariableBasicExpression(this.name, dec, "-", subsystemName)
    operator fun Variable.minus(dec : String) : VariableBasicExpression = VariableBasicExpression(this.name, dec, "-", subsystemName)
    operator fun Variable.minus(dec : Char) : VariableBasicExpression = VariableBasicExpression(this.name, dec, "-", subsystemName)
    operator fun Number.minus(v : Variable) : VariableBasicExpression = VariableBasicExpression(v.name, this, "-", subsystemName)
    operator fun UByte.minus(v : Variable) : VariableBasicExpression = VariableBasicExpression(v.name, this, "-", subsystemName)
    operator fun UShort.minus(v : Variable) : VariableBasicExpression = VariableBasicExpression(v.name, this, "-", subsystemName)
    operator fun UInt.minus(v : Variable) : VariableBasicExpression = VariableBasicExpression(v.name, this, "-", subsystemName)
    operator fun ULong.minus(v : Variable) : VariableBasicExpression = VariableBasicExpression(v.name, this, "-", subsystemName)
    operator fun String.minus(v : Variable) : VariableBasicExpression = VariableBasicExpression(v.name, this, "-", subsystemName)
    operator fun Char.minus(v : Variable) : VariableBasicExpression = VariableBasicExpression(v.name, this, "-", subsystemName)

    // Variable * Basic Types (Strings and Chars do not support this)
    operator fun Variable.times(mul : Number) : VariableBasicExpression = VariableBasicExpression(this.name, mul, "*", subsystemName)
    operator fun Variable.times(mul : UByte) : VariableBasicExpression = VariableBasicExpression(this.name, mul, "*", subsystemName)
    operator fun Variable.times(mul : UShort) : VariableBasicExpression = VariableBasicExpression(this.name, mul, "*", subsystemName)
    operator fun Variable.times(mul : UInt) : VariableBasicExpression = VariableBasicExpression(this.name, mul, "*", subsystemName)
    operator fun Variable.times(mul : ULong) : VariableBasicExpression = VariableBasicExpression(this.name, mul, "*", subsystemName)
    operator fun Number.times(v : Variable) : VariableBasicExpression = VariableBasicExpression(v.name, this, "*", subsystemName)
    operator fun UByte.times(v : Variable) : VariableBasicExpression = VariableBasicExpression(v.name, this, "*", subsystemName)
    operator fun UShort.times(v : Variable) : VariableBasicExpression = VariableBasicExpression(v.name, this, "*", subsystemName)
    operator fun UInt.times(v : Variable) : VariableBasicExpression = VariableBasicExpression(v.name, this, "*", subsystemName)
    operator fun ULong.times(v : Variable) : VariableBasicExpression = VariableBasicExpression(v.name, this, "*", subsystemName)

    // Variable / Basic Types (Strings and Chars do not support this)
    operator fun Variable.div(dv : Number) : VariableBasicExpression = VariableBasicExpression(this.name, dv, "/", subsystemName)
    operator fun Variable.div(dv : UByte) : VariableBasicExpression = VariableBasicExpression(this.name, dv, "/", subsystemName)
    operator fun Variable.div(dv: UShort) : VariableBasicExpression = VariableBasicExpression(this.name, dv, "/", subsystemName)
    operator fun Variable.div(dv : UInt) : VariableBasicExpression = VariableBasicExpression(this.name, dv, "/", subsystemName)
    operator fun Variable.div(dv : ULong) : VariableBasicExpression = VariableBasicExpression(this.name, dv, "/", subsystemName)
    operator fun Number.div(v : Variable) : VariableBasicExpression = VariableBasicExpression(v.name, this, "/", subsystemName)
    operator fun UByte.div(v : Variable) : VariableBasicExpression = VariableBasicExpression(v.name, this, "/", subsystemName)
    operator fun UShort.div(v : Variable) : VariableBasicExpression = VariableBasicExpression(v.name, this, "/", subsystemName)
    operator fun UInt.div(v : Variable) : VariableBasicExpression = VariableBasicExpression(v.name, this, "/", subsystemName)
    operator fun ULong.div(v : Variable) : VariableBasicExpression = VariableBasicExpression(v.name, this, "/", subsystemName)

    // Expression + Basic Types
    // Boolean is only relevant for String + Boolean
    operator fun Expression.plus(inc : Number) : ExpressionBasicExpression = ExpressionBasicExpression(this, inc, "+")
    operator fun Expression.plus(inc : UByte) : ExpressionBasicExpression = ExpressionBasicExpression(this, inc, "+")
    operator fun Expression.plus(inc : UShort) : ExpressionBasicExpression = ExpressionBasicExpression(this, inc, "+")
    operator fun Expression.plus(inc : UInt) : ExpressionBasicExpression = ExpressionBasicExpression(this, inc, "+")
    operator fun Expression.plus(inc : ULong) : ExpressionBasicExpression = ExpressionBasicExpression(this, inc, "+")
    operator fun Expression.plus(inc : String) : ExpressionBasicExpression = ExpressionBasicExpression(this, inc, "+")
    operator fun Expression.plus(inc : Char) : ExpressionBasicExpression = ExpressionBasicExpression(this, inc, "+")
    operator fun Expression.plus(inc : Boolean) : ExpressionBasicExpression = ExpressionBasicExpression(this, inc, "+")
    operator fun Number.plus(expr: Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "+")
    operator fun UByte.plus(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "+")
    operator fun UShort.plus(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "+")
    operator fun UInt.plus(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "+")
    operator fun ULong.plus(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "+")
    operator fun String.plus(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "+")
    operator fun Char.plus(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "+")
    operator fun Boolean.plus(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "+")

    // Expression - Basic Types
    operator fun Expression.minus(dec : Number) : ExpressionBasicExpression = ExpressionBasicExpression(this, dec, "-")
    operator fun Expression.minus(dec : UByte) : ExpressionBasicExpression = ExpressionBasicExpression(this, dec, "-")
    operator fun Expression.minus(dec : UShort) : ExpressionBasicExpression = ExpressionBasicExpression(this, dec, "-")
    operator fun Expression.minus(dec : UInt) : ExpressionBasicExpression = ExpressionBasicExpression(this, dec, "-")
    operator fun Expression.minus(dec : ULong) : ExpressionBasicExpression = ExpressionBasicExpression(this, dec, "-")
    operator fun Expression.minus(dec : String) : ExpressionBasicExpression = ExpressionBasicExpression(this, dec, "-")
    operator fun Expression.minus(dec : Char) : ExpressionBasicExpression = ExpressionBasicExpression(this, dec, "-")
    operator fun Number.minus(expr: Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "-")
    operator fun UByte.minus(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "-")
    operator fun UShort.minus(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "-")
    operator fun UInt.minus(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "-")
    operator fun ULong.minus(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "-")
    operator fun String.minus(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "-")
    operator fun Char.minus(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "-")

    // Expression * Basic Types (Strings and Chars do not support this)
    operator fun Expression.times(mul : Number) : ExpressionBasicExpression = ExpressionBasicExpression(this, mul, "*")
    operator fun Expression.times(mul : UByte) : ExpressionBasicExpression = ExpressionBasicExpression(this, mul, "*")
    operator fun Expression.times(mul : UShort) : ExpressionBasicExpression = ExpressionBasicExpression(this, mul, "*")
    operator fun Expression.times(mul : UInt) : ExpressionBasicExpression = ExpressionBasicExpression(this, mul, "*")
    operator fun Expression.times(mul : ULong) : ExpressionBasicExpression = ExpressionBasicExpression(this, mul, "*")
    operator fun Number.times(expr: Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "*")
    operator fun UByte.times(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "*")
    operator fun UShort.times(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "*")
    operator fun UInt.times(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "*")
    operator fun ULong.times(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "*")

    // Expression / Basic Types (Strings and Chars do not support this)
    operator fun Expression.div(dv : Number) : ExpressionBasicExpression = ExpressionBasicExpression(this, dv, "/")
    operator fun Expression.div(dv : UByte) : ExpressionBasicExpression = ExpressionBasicExpression(this, dv, "/")
    operator fun Expression.div(dv : UShort) : ExpressionBasicExpression = ExpressionBasicExpression(this, dv, "/")
    operator fun Expression.div(dv : UInt) : ExpressionBasicExpression = ExpressionBasicExpression(this, dv, "/")
    operator fun Expression.div(dv : ULong) : ExpressionBasicExpression = ExpressionBasicExpression(this, dv, "/")
    operator fun Number.div(expr: Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "/")
    operator fun UByte.div(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "/")
    operator fun UShort.div(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "/")
    operator fun UInt.div(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "/")
    operator fun ULong.div(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "/")

    // Variables + Variables
    operator fun Variable.plus(v : Variable) : VariableVariableExpression = VariableVariableExpression(this.name, v.name, "+", subsystemName)

    // Variables - Variables
    operator fun Variable.minus(v : Variable) : VariableVariableExpression = VariableVariableExpression(this.name, v.name, "-", subsystemName)

    // Variables * Variables
    operator fun Variable.times(v : Variable) : VariableVariableExpression = VariableVariableExpression(this.name, v.name, "*", subsystemName)

    // Variables / Variables
    operator fun Variable.div(v : Variable) : VariableVariableExpression = VariableVariableExpression(this.name, v.name, "/", subsystemName)

    // Variables + Expression
    operator fun Variable.plus(expr : Expression) : VariableExpressionExpression = VariableExpressionExpression(this.name, expr, "+", subsystemName)
    operator fun Expression.plus(v : Variable) : VariableExpressionExpression = VariableExpressionExpression(v.name, this, "+", subsystemName)

    // Variables - Expression
    operator fun Variable.minus(expr : Expression) : VariableExpressionExpression = VariableExpressionExpression(this.name, expr, "-", subsystemName)
    operator fun Expression.minus(v : Variable) : VariableExpressionExpression = VariableExpressionExpression(v.name, this, "-", subsystemName)

    // Variables * Expression
    operator fun Variable.times(expr : Expression) : VariableExpressionExpression = VariableExpressionExpression(this.name, expr, "*", subsystemName)
    operator fun Expression.times(v : Variable) : VariableExpressionExpression = VariableExpressionExpression(v.name, this, "*", subsystemName)

    // Variables / Expression
    operator fun Variable.div(expr : Expression) : VariableExpressionExpression = VariableExpressionExpression(this.name, expr, "/", subsystemName)
    operator fun Expression.div(v : Variable) : VariableExpressionExpression = VariableExpressionExpression(v.name, this, "/", subsystemName)

    // Expression + Expression
    operator fun Expression.plus(expr : Expression) : ExpressionExpressionExpression = ExpressionExpressionExpression(this, expr, "+")

    // Expression - Expression
    operator fun Expression.minus(expr : Expression) : ExpressionExpressionExpression = ExpressionExpressionExpression(this, expr, "-")

    // Expression * Expression
    operator fun Expression.times(expr : Expression) : ExpressionExpressionExpression = ExpressionExpressionExpression(this, expr, "*")

    // Expression / Expression
    operator fun Expression.div(expr : Expression) : ExpressionExpressionExpression = ExpressionExpressionExpression(this, expr, "/")

    // Conditions are always booleans, and they can only be used with operator + and a String.

    // Condition + String
    operator fun Condition.plus(value : String) : ConditionStringExpression = ConditionStringExpression(this, value, "+")
    operator fun String.plus(value : Condition) : ConditionStringExpression = ConditionStringExpression(value, this, "+")

    // Condition + Variable
    operator fun Condition.plus(v : Variable) : ConditionVariableExpression = ConditionVariableExpression(this, v.name, "+", subsystemName)
    operator fun Variable.plus(cond : Condition) : ConditionVariableExpression = ConditionVariableExpression(cond, this.name, "+", subsystemName)

    // Condition + Expression
    operator fun Condition.plus(expr : Expression) : ConditionExpressionExpression = ConditionExpressionExpression(this, expr, "+")
    operator fun Expression.plus(cond : Condition) : ConditionExpressionExpression = ConditionExpressionExpression(cond, this, "+")

    // Above this line: Expressions
    //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
    // Below this line: Conditions
    
    // Variable eq Basic
    infix fun Variable.eq(target : Number) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "eq")
    infix fun Variable.eq(target : UByte) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "eq")
    infix fun Variable.eq(target : UShort) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "eq")
    infix fun Variable.eq(target : UInt) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "eq")
    infix fun Variable.eq(target : ULong) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "eq")
    infix fun Variable.eq(target : String) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "eq")
    infix fun Variable.eq(target : Char) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "eq")
    infix fun Variable.eq(target : Boolean) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "eq")
    infix fun Number.eq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "eq")
    infix fun UByte.eq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "eq")
    infix fun UShort.eq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "eq")
    infix fun UInt.eq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "eq")
    infix fun ULong.eq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "eq")
    infix fun String.eq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "eq")
    infix fun Char.eq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "eq")
    infix fun Boolean.eq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "eq")

    // Variable neq Basic
    infix fun Variable.neq(target : Number) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "neq")
    infix fun Variable.neq(target : UByte) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "neq")
    infix fun Variable.neq(target : UShort) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "neq")
    infix fun Variable.neq(target : UInt) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "neq")
    infix fun Variable.neq(target : ULong) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "neq")
    infix fun Variable.neq(target : String) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "neq")
    infix fun Variable.neq(target : Char) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "neq")
    infix fun Variable.neq(target : Boolean) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "neq")
    infix fun Number.neq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "neq")
    infix fun UByte.neq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "neq")
    infix fun UShort.neq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "neq")
    infix fun UInt.neq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "neq")
    infix fun ULong.neq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "neq")
    infix fun String.neq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "neq")
    infix fun Char.neq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "neq")
    infix fun Boolean.neq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "neq")

    // Variable geq Basic
    // Booleans are not included
    infix fun Variable.geq(target : Number) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "geq")
    infix fun Variable.geq(target : UByte) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "geq")
    infix fun Variable.geq(target : UShort) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "geq")
    infix fun Variable.geq(target : UInt) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "geq")
    infix fun Variable.geq(target : ULong) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "geq")
    infix fun Variable.geq(target : String) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "geq")
    infix fun Variable.geq(target : Char) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "geq")
    infix fun Number.geq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "geq")
    infix fun UByte.geq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "geq")
    infix fun UShort.geq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "geq")
    infix fun UInt.geq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "geq")
    infix fun ULong.geq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "geq")
    infix fun String.geq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "geq")
    infix fun Char.geq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "geq")

    // Variable leq Basic
    // Booleans are not included
    infix fun Variable.leq(target : Number) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "leq")
    infix fun Variable.leq(target : UByte) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "leq")
    infix fun Variable.leq(target : UShort) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "leq")
    infix fun Variable.leq(target : UInt) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "leq")
    infix fun Variable.leq(target : ULong) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "leq")
    infix fun Variable.leq(target : String) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "leq")
    infix fun Variable.leq(target : Char) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "leq")
    infix fun Number.leq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "leq")
    infix fun UByte.leq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "leq")
    infix fun UShort.leq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "leq")
    infix fun UInt.leq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "leq")
    infix fun ULong.leq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "leq")
    infix fun String.leq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "leq")
    infix fun Char.leq(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "leq")

    // Variable gt Basic
    // Booleans are not included
    infix fun Variable.gt(target : Number) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "gt")
    infix fun Variable.gt(target : UByte) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "gt")
    infix fun Variable.gt(target : UShort) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "gt")
    infix fun Variable.gt(target : UInt) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "gt")
    infix fun Variable.gt(target : ULong) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "gt")
    infix fun Variable.gt(target : String) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "gt")
    infix fun Variable.gt(target : Char) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "gt")
    infix fun Number.gt(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "gt")
    infix fun UByte.gt(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "gt")
    infix fun UShort.gt(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "gt")
    infix fun UInt.gt(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "gt")
    infix fun ULong.gt(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "gt")
    infix fun String.gt(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "gt")
    infix fun Char.gt(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "gt")

    // Variable lt Basic
    infix fun Variable.lt(target : Number) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "lt")
    infix fun Variable.lt(target : UByte) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "lt")
    infix fun Variable.lt(target : UShort) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "lt")
    infix fun Variable.lt(target : UInt) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "lt")
    infix fun Variable.lt(target : ULong) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "lt")
    infix fun Variable.lt(target : String) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "lt")
    infix fun Variable.lt(target : Char) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "lt")
    infix fun Number.lt(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "lt")
    infix fun UByte.lt(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "lt")
    infix fun UShort.lt(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "lt")
    infix fun UInt.lt(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "lt")
    infix fun ULong.lt(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "lt")
    infix fun String.lt(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "lt")
    infix fun Char.lt(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "lt")

    // Expression eq Basic
    infix fun Expression.eq(target : Number) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "eq")
    infix fun Expression.eq(target : UByte) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "eq")
    infix fun Expression.eq(target : UShort) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "eq")
    infix fun Expression.eq(target : UInt) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "eq")
    infix fun Expression.eq(target : ULong) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "eq")
    infix fun Expression.eq(target : String) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "eq")
    infix fun Expression.eq(target : Char) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "eq")
    infix fun Expression.eq(target : Boolean) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "eq")
    infix fun Number.eq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "eq")
    infix fun UByte.eq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "eq")
    infix fun UShort.eq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "eq")
    infix fun UInt.eq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "eq")
    infix fun ULong.eq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "eq")
    infix fun String.eq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "eq")
    infix fun Char.eq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "eq")
    infix fun Boolean.eq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "eq")

    // Expression neq Basic
    infix fun Expression.neq(target : Number) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "neq")
    infix fun Expression.neq(target : UByte) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "neq")
    infix fun Expression.neq(target : UShort) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "neq")
    infix fun Expression.neq(target : UInt) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "neq")
    infix fun Expression.neq(target : ULong) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "neq")
    infix fun Expression.neq(target : String) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "neq")
    infix fun Expression.neq(target : Char) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "neq")
    infix fun Expression.neq(target : Boolean) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "neq")
    infix fun Number.neq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "neq")
    infix fun UByte.neq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "neq")
    infix fun UShort.neq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "neq")
    infix fun UInt.neq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "neq")
    infix fun ULong.neq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "neq")
    infix fun String.neq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "neq")
    infix fun Char.neq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "neq")
    infix fun Boolean.neq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "neq")

    // Expression geq Basic
    // Booleans are not included
    infix fun Expression.geq(target : Number) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "geq")
    infix fun Expression.geq(target : UByte) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "geq")
    infix fun Expression.geq(target : UShort) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "geq")
    infix fun Expression.geq(target : UInt) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "geq")
    infix fun Expression.geq(target : ULong) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "geq")
    infix fun Expression.geq(target : String) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "geq")
    infix fun Expression.geq(target : Char) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "geq")
    infix fun Number.geq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "geq")
    infix fun UByte.geq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "geq")
    infix fun UShort.geq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "geq")
    infix fun UInt.geq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "geq")
    infix fun ULong.geq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "geq")
    infix fun String.geq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "geq")
    infix fun Char.geq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "geq")

    // Expression leq Basic
    // Booleans are not included
    infix fun Expression.leq(target : Number) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "leq")
    infix fun Expression.leq(target : UByte) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "leq")
    infix fun Expression.leq(target : UShort) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "leq")
    infix fun Expression.leq(target : UInt) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "leq")
    infix fun Expression.leq(target : ULong) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "leq")
    infix fun Expression.leq(target : String) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "leq")
    infix fun Expression.leq(target : Char) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "leq")
    infix fun Number.leq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "leq")
    infix fun UByte.leq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "leq")
    infix fun UShort.leq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "leq")
    infix fun UInt.leq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "leq")
    infix fun ULong.leq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "leq")
    infix fun String.leq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "leq")
    infix fun Char.leq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "leq")

    // Expression gt Basic
    // Booleans are not included
    infix fun Expression.gt(target : Number) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "gt")
    infix fun Expression.gt(target : UByte) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "gt")
    infix fun Expression.gt(target : UShort) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "gt")
    infix fun Expression.gt(target : UInt) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "gt")
    infix fun Expression.gt(target : ULong) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "gt")
    infix fun Expression.gt(target : String) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "gt")
    infix fun Expression.gt(target : Char) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "gt")
    infix fun Number.gt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "gt")
    infix fun UByte.gt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "gt")
    infix fun UShort.gt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "gt")
    infix fun UInt.gt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "gt")
    infix fun ULong.gt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "gt")
    infix fun String.gt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "gt")
    infix fun Char.gt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "gt")

    // Expression lt Basic
    // Booleans are not included
    infix fun Expression.lt(target : Number) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "lt")
    infix fun Expression.lt(target : UByte) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "lt")
    infix fun Expression.lt(target : UShort) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "lt")
    infix fun Expression.lt(target : UInt) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "lt")
    infix fun Expression.lt(target : ULong) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "lt")
    infix fun Expression.lt(target : String) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "lt")
    infix fun Expression.lt(target : Char) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "lt")
    infix fun Number.lt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "lt")
    infix fun UByte.lt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "lt")
    infix fun UShort.lt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "lt")
    infix fun UInt.lt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "lt")
    infix fun ULong.lt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "lt")
    infix fun String.lt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "lt")
    infix fun Char.lt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "lt")

    // Variable eq Variable
    infix fun Variable.eq(target : Variable) : VariableVariableCondition = VariableVariableCondition(this.name, target.name, subsystemName, "eq")

    // Variable neq Variable
    infix fun Variable.neq(target : Variable) : VariableVariableCondition = VariableVariableCondition(this.name, target.name, subsystemName, "neq")

    // Variable geq Variable
    infix fun Variable.geq(target : Variable) : VariableVariableCondition = VariableVariableCondition(this.name, target.name, subsystemName, "geq")

    // Variable leq Variable
    infix fun Variable.leq(target : Variable) : VariableVariableCondition = VariableVariableCondition(this.name, target.name, subsystemName, "leq")

    // Variable gt Variable
    infix fun Variable.gt(target : Variable) : VariableVariableCondition = VariableVariableCondition(this.name, target.name, subsystemName, "gt")

    // Variable lt Variable
    infix fun Variable.lt(target : Variable) : VariableVariableCondition = VariableVariableCondition(this.name, target.name, subsystemName, "lt")

    // Variable eq Expression
    infix fun Variable.eq(target : Expression) : VariableExpressionCondition = VariableExpressionCondition(this.name, target, subsystemName, "eq")
    infix fun Expression.eq(target : Variable) : VariableExpressionCondition = VariableExpressionCondition(target.name, this, subsystemName, "eq")

    // Variable neq Expression
    infix fun Variable.neq(target : Expression) : VariableExpressionCondition = VariableExpressionCondition(this.name, target, subsystemName, "neq")
    infix fun Expression.neq(target : Variable) : VariableExpressionCondition = VariableExpressionCondition(target.name, this, subsystemName, "neq")

    // Variable geq Expression
    infix fun Variable.geq(target : Expression) : VariableExpressionCondition = VariableExpressionCondition(this.name, target, subsystemName, "geq")
    infix fun Expression.geq(target : Variable) : VariableExpressionCondition = VariableExpressionCondition(target.name, this, subsystemName, "geq")

    // Variable leq Expression
    infix fun Variable.leq(target : Expression) : VariableExpressionCondition = VariableExpressionCondition(this.name, target, subsystemName, "leq")
    infix fun Expression.leq(target : Variable) : VariableExpressionCondition = VariableExpressionCondition(target.name, this, subsystemName, "leq")

    // Variable gt Expression
    infix fun Variable.gt(target : Expression) : VariableExpressionCondition = VariableExpressionCondition(this.name, target, subsystemName, "gt")
    infix fun Expression.gt(target : Variable) : VariableExpressionCondition = VariableExpressionCondition(target.name, this, subsystemName, "gt")

    // Variable lt Expression
    infix fun Variable.lt(target : Expression) : VariableExpressionCondition = VariableExpressionCondition(this.name, target, subsystemName, "lt")
    infix fun Expression.lt(target : Variable) : VariableExpressionCondition = VariableExpressionCondition(target.name, this, subsystemName, "lt")

    // Expression eq Expression
    infix fun Expression.eq(target : Expression) : ExpressionExpressionCondition = ExpressionExpressionCondition(this, target, "eq")

    // Expression neq Expression
    infix fun Expression.neq(target : Expression) : ExpressionExpressionCondition = ExpressionExpressionCondition(this, target, "neq")

    // Expression geq Expression
    infix fun Expression.geq(target : Expression) : ExpressionExpressionCondition = ExpressionExpressionCondition(this, target, "geq")

    // Expression leq Expression
    infix fun Expression.leq(target : Expression) : ExpressionExpressionCondition = ExpressionExpressionCondition(this, target, "leq")

    // Expression gt Expression
    infix fun Expression.gt(target : Expression) : ExpressionExpressionCondition = ExpressionExpressionCondition(this, target, "gt")

    // Expression lt Expression
    infix fun Expression.lt(target : Expression) : ExpressionExpressionCondition = ExpressionExpressionCondition(this, target, "lt")

    // Condition eq bool
    infix fun Condition.eq(target : Boolean) : ConditionBoolCondition = ConditionBoolCondition(this, target, "eq")
    infix fun Boolean.eq(target : Condition) : ConditionBoolCondition = ConditionBoolCondition(target, this, "eq")

    // Condition neq bool
    infix fun Condition.neq(target : Boolean) : ConditionBoolCondition = ConditionBoolCondition(this, target, "neq")
    infix fun Boolean.neq(target : Condition) : ConditionBoolCondition = ConditionBoolCondition(target, this, "neq")

    // Condition eq Variable
    infix fun Condition.eq(target : Variable) : ConditionVariableCondition = ConditionVariableCondition(this, target.name, subsystemName, "eq")
    infix fun Variable.eq(target : Condition) : ConditionVariableCondition = ConditionVariableCondition(target, this.name, subsystemName, "eq")

    // Condition neq Variable
    infix fun Condition.neq(target : Variable) : ConditionVariableCondition = ConditionVariableCondition(this, target.name, subsystemName, "neq")
    infix fun Variable.neq(target : Condition) : ConditionVariableCondition = ConditionVariableCondition(target, this.name, subsystemName, "neq")

    // Condition eq Expression
    infix fun Condition.eq(target : Expression) : ConditionExpressionCondition = ConditionExpressionCondition(this, target, "eq")
    infix fun Expression.eq(target : Condition) : ConditionExpressionCondition = ConditionExpressionCondition(target, this, "eq")

    // Condition neq Expression
    infix fun Condition.neq(target : Expression) : ConditionExpressionCondition = ConditionExpressionCondition(this, target, "neq")
    infix fun Expression.neq(target : Condition) : ConditionExpressionCondition = ConditionExpressionCondition(target, this, "neq")

    // Condition eq Condition
    infix fun Condition.eq(target : Condition) : ConditionConditionCondition = ConditionConditionCondition(this, target, "eq")

    // Condition neq Condition
    infix fun Condition.neq(target : Condition) : ConditionConditionCondition = ConditionConditionCondition(this, target, "neq")


    // BOOLEAN ONLY OPERATIONS

    // Variable and bool
    infix fun Variable.and(target : Boolean) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "and")
    infix fun Boolean.and(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "and")

    // Variable or bool
    infix fun Variable.or(target : Boolean) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "or")
    infix fun Boolean.or(target : Variable) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "or")

    // Variable and Condition
    infix fun Variable.and(target : Condition) : ConditionVariableCondition = ConditionVariableCondition(target, this.name, subsystemName, "and")
    infix fun Condition.and(target : Variable) : ConditionVariableCondition = ConditionVariableCondition(this, target.name, subsystemName, "and")

    // Variable or Condition
    infix fun Variable.or(target : Condition) : ConditionVariableCondition = ConditionVariableCondition(target, this.name, subsystemName, "or")
    infix fun Condition.or(target : Variable) : ConditionVariableCondition = ConditionVariableCondition(this, target.name, subsystemName, "or")

    // Variable and Variable
    infix fun Variable.and(target : Variable) : VariableVariableCondition = VariableVariableCondition(this.name, target.name, subsystemName, "and")

    // Variable or Variable
    infix fun Variable.or(target : Variable) : VariableVariableCondition = VariableVariableCondition(this.name, target.name, subsystemName, "or")

    // Condition and Condition
    infix fun Condition.and(target : Condition) : ConditionConditionCondition = ConditionConditionCondition(this, target, "and")

    // Condition or Condition
    infix fun Condition.or(target : Condition) : ConditionConditionCondition = ConditionConditionCondition(this, target, "or")

    // NOT functions

    fun not(target : Boolean) = DefaultCondition(!target)

    fun not(target : Variable) = NotVariableCondition(target.name, subsystemName)

    fun not(target : Expression) = NotExpressionCondition(target)

    fun not(target : Condition) = NotConditionCondition(target)
}