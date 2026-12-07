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
import com.github.ThomSipkens.system.rules.conditions.NotVariableCondition
import com.github.ThomSipkens.system.rules.conditions.VariableBasicCondition
import com.github.ThomSipkens.system.rules.conditions.VariableExpressionCondition
import com.github.ThomSipkens.system.rules.conditions.VariableVariableCondition
import com.github.ThomSipkens.system.variables.Var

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
    fun v(v : String) : Var = Var(v)

    //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
    // Expressions

    // Variables + Basic Types
    // Boolean is only relevant for String + Boolean
    operator fun Var.plus(inc : Number): VariableBasicExpression = VariableBasicExpression(this.name, inc, "+", subsystemName)
    operator fun Var.plus(inc : UByte) : VariableBasicExpression = VariableBasicExpression(this.name, inc, "+", subsystemName)
    operator fun Var.plus(inc : UShort) : VariableBasicExpression = VariableBasicExpression(this.name, inc, "+", subsystemName)
    operator fun Var.plus(inc : UInt) : VariableBasicExpression = VariableBasicExpression(this.name, inc, "+", subsystemName)
    operator fun Var.plus(inc : ULong) : VariableBasicExpression = VariableBasicExpression(this.name, inc, "+", subsystemName)
    operator fun Var.plus(inc : String) : VariableBasicExpression = VariableBasicExpression(this.name, inc, "+", subsystemName)
    operator fun Var.plus(inc : Char) : VariableBasicExpression = VariableBasicExpression(this.name, inc, "+", subsystemName)
    operator fun Var.plus(inc : Boolean) : VariableBasicExpression = VariableBasicExpression(this.name, inc, "+", subsystemName)
    operator fun Number.plus(v : Var) : VariableBasicExpression = VariableBasicExpression(v.name, this, "+", subsystemName, inverted = true)
    operator fun UByte.plus(v : Var) : VariableBasicExpression = VariableBasicExpression(v.name, this, "+", subsystemName, inverted = true)
    operator fun UShort.plus(v : Var) : VariableBasicExpression = VariableBasicExpression(v.name, this, "+", subsystemName, inverted = true)
    operator fun UInt.plus(v : Var) : VariableBasicExpression = VariableBasicExpression(v.name, this, "+", subsystemName, inverted = true)
    operator fun ULong.plus(v : Var) : VariableBasicExpression = VariableBasicExpression(v.name, this, "+", subsystemName, inverted = true)
    operator fun String.plus(v : Var) : VariableBasicExpression = VariableBasicExpression(v.name, this, "+", subsystemName, inverted = true)
    operator fun Char.plus(v : Var) : VariableBasicExpression = VariableBasicExpression(v.name, this, "+", subsystemName, inverted = true)
    operator fun Boolean.plus(v : Var) : VariableBasicExpression = VariableBasicExpression(v.name, this, "+", subsystemName, inverted = true)

    // Variables - Basic Types. String - Var is not supported
    operator fun Var.minus(dec : Number) : VariableBasicExpression = VariableBasicExpression(this.name, dec, "-", subsystemName)
    operator fun Var.minus(dec : UByte) : VariableBasicExpression = VariableBasicExpression(this.name, dec, "-", subsystemName)
    operator fun Var.minus(dec : UShort) : VariableBasicExpression = VariableBasicExpression(this.name, dec, "-", subsystemName)
    operator fun Var.minus(dec : UInt) : VariableBasicExpression = VariableBasicExpression(this.name, dec, "-", subsystemName)
    operator fun Var.minus(dec : ULong) : VariableBasicExpression = VariableBasicExpression(this.name, dec, "-", subsystemName)
    operator fun Var.minus(dec : Char) : VariableBasicExpression = VariableBasicExpression(this.name, dec, "-", subsystemName)
    operator fun Number.minus(v : Var) : VariableBasicExpression = VariableBasicExpression(v.name, this, "-", subsystemName, inverted = true)
    operator fun UByte.minus(v : Var) : VariableBasicExpression = VariableBasicExpression(v.name, this, "-", subsystemName, inverted = true)
    operator fun UShort.minus(v : Var) : VariableBasicExpression = VariableBasicExpression(v.name, this, "-", subsystemName, inverted = true)
    operator fun UInt.minus(v : Var) : VariableBasicExpression = VariableBasicExpression(v.name, this, "-", subsystemName, inverted = true)
    operator fun ULong.minus(v : Var) : VariableBasicExpression = VariableBasicExpression(v.name, this, "-", subsystemName, inverted = true)
    operator fun Char.minus(v : Var) : VariableBasicExpression = VariableBasicExpression(v.name, this, "-", subsystemName, inverted = true)

    // Variable * Basic Types (Strings and Chars do not support this)
    operator fun Var.times(mul : Number) : VariableBasicExpression = VariableBasicExpression(this.name, mul, "*", subsystemName)
    operator fun Var.times(mul : UByte) : VariableBasicExpression = VariableBasicExpression(this.name, mul, "*", subsystemName)
    operator fun Var.times(mul : UShort) : VariableBasicExpression = VariableBasicExpression(this.name, mul, "*", subsystemName)
    operator fun Var.times(mul : UInt) : VariableBasicExpression = VariableBasicExpression(this.name, mul, "*", subsystemName)
    operator fun Var.times(mul : ULong) : VariableBasicExpression = VariableBasicExpression(this.name, mul, "*", subsystemName)
    operator fun Number.times(v : Var) : VariableBasicExpression = VariableBasicExpression(v.name, this, "*", subsystemName, inverted = true)
    operator fun UByte.times(v : Var) : VariableBasicExpression = VariableBasicExpression(v.name, this, "*", subsystemName, inverted = true)
    operator fun UShort.times(v : Var) : VariableBasicExpression = VariableBasicExpression(v.name, this, "*", subsystemName, inverted = true)
    operator fun UInt.times(v : Var) : VariableBasicExpression = VariableBasicExpression(v.name, this, "*", subsystemName, inverted = true)
    operator fun ULong.times(v : Var) : VariableBasicExpression = VariableBasicExpression(v.name, this, "*", subsystemName, inverted = true)

    // Variable / Basic Types (Strings and Chars do not support this)
    operator fun Var.div(dv : Number) : VariableBasicExpression = VariableBasicExpression(this.name, dv, "/", subsystemName)
    operator fun Var.div(dv : UByte) : VariableBasicExpression = VariableBasicExpression(this.name, dv, "/", subsystemName)
    operator fun Var.div(dv: UShort) : VariableBasicExpression = VariableBasicExpression(this.name, dv, "/", subsystemName)
    operator fun Var.div(dv : UInt) : VariableBasicExpression = VariableBasicExpression(this.name, dv, "/", subsystemName)
    operator fun Var.div(dv : ULong) : VariableBasicExpression = VariableBasicExpression(this.name, dv, "/", subsystemName)
    operator fun Number.div(v : Var) : VariableBasicExpression = VariableBasicExpression(v.name, this, "/", subsystemName, inverted = true)
    operator fun UByte.div(v : Var) : VariableBasicExpression = VariableBasicExpression(v.name, this, "/", subsystemName, inverted = true)
    operator fun UShort.div(v : Var) : VariableBasicExpression = VariableBasicExpression(v.name, this, "/", subsystemName, inverted = true)
    operator fun UInt.div(v : Var) : VariableBasicExpression = VariableBasicExpression(v.name, this, "/", subsystemName, inverted = true)
    operator fun ULong.div(v : Var) : VariableBasicExpression = VariableBasicExpression(v.name, this, "/", subsystemName, inverted = true)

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
    operator fun Number.plus(expr: Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "+", inverted = true)
    operator fun UByte.plus(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "+", inverted = true)
    operator fun UShort.plus(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "+", inverted = true)
    operator fun UInt.plus(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "+", inverted = true)
    operator fun ULong.plus(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "+", inverted = true)
    operator fun String.plus(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "+", inverted = true)
    operator fun Char.plus(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "+", inverted = true)
    operator fun Boolean.plus(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "+", inverted = true)

    // Expression - Basic Types. Expression - String is not supported.
    operator fun Expression.minus(dec : Number) : ExpressionBasicExpression = ExpressionBasicExpression(this, dec, "-")
    operator fun Expression.minus(dec : UByte) : ExpressionBasicExpression = ExpressionBasicExpression(this, dec, "-")
    operator fun Expression.minus(dec : UShort) : ExpressionBasicExpression = ExpressionBasicExpression(this, dec, "-")
    operator fun Expression.minus(dec : UInt) : ExpressionBasicExpression = ExpressionBasicExpression(this, dec, "-")
    operator fun Expression.minus(dec : ULong) : ExpressionBasicExpression = ExpressionBasicExpression(this, dec, "-")
    operator fun Expression.minus(dec : Char) : ExpressionBasicExpression = ExpressionBasicExpression(this, dec, "-")
    operator fun Number.minus(expr: Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "-", inverted = true)
    operator fun UByte.minus(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "-", inverted = true)
    operator fun UShort.minus(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "-", inverted = true)
    operator fun UInt.minus(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "-", inverted = true)
    operator fun ULong.minus(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "-", inverted = true)
    operator fun Char.minus(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "-", inverted = true)

    // Expression * Basic Types (Strings and Chars do not support this)
    operator fun Expression.times(mul : Number) : ExpressionBasicExpression = ExpressionBasicExpression(this, mul, "*")
    operator fun Expression.times(mul : UByte) : ExpressionBasicExpression = ExpressionBasicExpression(this, mul, "*")
    operator fun Expression.times(mul : UShort) : ExpressionBasicExpression = ExpressionBasicExpression(this, mul, "*")
    operator fun Expression.times(mul : UInt) : ExpressionBasicExpression = ExpressionBasicExpression(this, mul, "*")
    operator fun Expression.times(mul : ULong) : ExpressionBasicExpression = ExpressionBasicExpression(this, mul, "*")
    operator fun Number.times(expr: Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "*", inverted = true)
    operator fun UByte.times(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "*", inverted = true)
    operator fun UShort.times(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "*", inverted = true)
    operator fun UInt.times(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "*", inverted = true)
    operator fun ULong.times(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "*", inverted = true)

    // Expression / Basic Types (Strings and Chars do not support this)
    operator fun Expression.div(dv : Number) : ExpressionBasicExpression = ExpressionBasicExpression(this, dv, "/")
    operator fun Expression.div(dv : UByte) : ExpressionBasicExpression = ExpressionBasicExpression(this, dv, "/")
    operator fun Expression.div(dv : UShort) : ExpressionBasicExpression = ExpressionBasicExpression(this, dv, "/")
    operator fun Expression.div(dv : UInt) : ExpressionBasicExpression = ExpressionBasicExpression(this, dv, "/")
    operator fun Expression.div(dv : ULong) : ExpressionBasicExpression = ExpressionBasicExpression(this, dv, "/")
    operator fun Number.div(expr: Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "/", inverted = true)
    operator fun UByte.div(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "/", inverted = true)
    operator fun UShort.div(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "/", inverted = true)
    operator fun UInt.div(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "/", inverted = true)
    operator fun ULong.div(expr : Expression) : ExpressionBasicExpression = ExpressionBasicExpression(expr, this, "/", inverted = true)

    // Variables + Variables
    operator fun Var.plus(v : Var) : VariableVariableExpression = VariableVariableExpression(this.name, v.name, "+", subsystemName)

    // Variables - Variables
    operator fun Var.minus(v : Var) : VariableVariableExpression = VariableVariableExpression(this.name, v.name, "-", subsystemName)

    // Variables * Variables
    operator fun Var.times(v : Var) : VariableVariableExpression = VariableVariableExpression(this.name, v.name, "*", subsystemName)

    // Variables / Variables
    operator fun Var.div(v : Var) : VariableVariableExpression = VariableVariableExpression(this.name, v.name, "/", subsystemName)

    // Variables + Expression
    operator fun Var.plus(expr : Expression) : VariableExpressionExpression = VariableExpressionExpression(this.name, expr, "+", subsystemName)
    operator fun Expression.plus(v : Var) : VariableExpressionExpression = VariableExpressionExpression(v.name, this, "+", subsystemName, inverted = true)

    // Variables - Expression
    operator fun Var.minus(expr : Expression) : VariableExpressionExpression = VariableExpressionExpression(this.name, expr, "-", subsystemName)
    operator fun Expression.minus(v : Var) : VariableExpressionExpression = VariableExpressionExpression(v.name, this, "-", subsystemName, inverted = true)

    // Variables * Expression
    operator fun Var.times(expr : Expression) : VariableExpressionExpression = VariableExpressionExpression(this.name, expr, "*", subsystemName)
    operator fun Expression.times(v : Var) : VariableExpressionExpression = VariableExpressionExpression(v.name, this, "*", subsystemName, inverted = true)

    // Variables / Expression
    operator fun Var.div(expr : Expression) : VariableExpressionExpression = VariableExpressionExpression(this.name, expr, "/", subsystemName)
    operator fun Expression.div(v : Var) : VariableExpressionExpression = VariableExpressionExpression(v.name, this, "/", subsystemName, inverted = true)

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
    operator fun String.plus(value : Condition) : ConditionStringExpression = ConditionStringExpression(value, this, "+", inverted = true)

    // Condition + Variable
    operator fun Condition.plus(v : Var) : ConditionVariableExpression = ConditionVariableExpression(this, v.name, "+", subsystemName)
    operator fun Var.plus(cond : Condition) : ConditionVariableExpression = ConditionVariableExpression(cond, this.name, "+", subsystemName, inverted = true)

    // Condition + Expression
    operator fun Condition.plus(expr : Expression) : ConditionExpressionExpression = ConditionExpressionExpression(this, expr, "+")
    operator fun Expression.plus(cond : Condition) : ConditionExpressionExpression = ConditionExpressionExpression(cond, this, "+", inverted = true)

    // Above this line: Expressions
    //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
    // Below this line: Conditions
    
    // Variable eq Basic
    infix fun Var.eq(target : Number) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "eq")
    infix fun Var.eq(target : UByte) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "eq")
    infix fun Var.eq(target : UShort) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "eq")
    infix fun Var.eq(target : UInt) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "eq")
    infix fun Var.eq(target : ULong) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "eq")
    infix fun Var.eq(target : String) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "eq")
    infix fun Var.eq(target : Char) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "eq")
    infix fun Var.eq(target : Boolean) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "eq")
    infix fun Number.eq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "eq", inverted = true)
    infix fun UByte.eq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "eq", inverted = true)
    infix fun UShort.eq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "eq", inverted = true)
    infix fun UInt.eq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "eq", inverted = true)
    infix fun ULong.eq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "eq", inverted = true)
    infix fun String.eq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "eq", inverted = true)
    infix fun Char.eq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "eq", inverted = true)
    infix fun Boolean.eq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "eq", inverted = true)

    // Variable neq Basic
    infix fun Var.neq(target : Number) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "neq")
    infix fun Var.neq(target : UByte) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "neq")
    infix fun Var.neq(target : UShort) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "neq")
    infix fun Var.neq(target : UInt) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "neq")
    infix fun Var.neq(target : ULong) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "neq")
    infix fun Var.neq(target : String) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "neq")
    infix fun Var.neq(target : Char) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "neq")
    infix fun Var.neq(target : Boolean) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "neq")
    infix fun Number.neq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "neq", inverted = true)
    infix fun UByte.neq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "neq", inverted = true)
    infix fun UShort.neq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "neq", inverted = true)
    infix fun UInt.neq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "neq", inverted = true)
    infix fun ULong.neq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "neq", inverted = true)
    infix fun String.neq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "neq", inverted = true)
    infix fun Char.neq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "neq", inverted = true)
    infix fun Boolean.neq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "neq", inverted = true)

    // Variable geq Basic
    // Booleans are not included
    infix fun Var.geq(target : Number) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "geq")
    infix fun Var.geq(target : UByte) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "geq")
    infix fun Var.geq(target : UShort) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "geq")
    infix fun Var.geq(target : UInt) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "geq")
    infix fun Var.geq(target : ULong) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "geq")
    infix fun Var.geq(target : String) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "geq")
    infix fun Var.geq(target : Char) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "geq")
    infix fun Number.geq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "geq", inverted = true)
    infix fun UByte.geq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "geq", inverted = true)
    infix fun UShort.geq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "geq", inverted = true)
    infix fun UInt.geq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "geq", inverted = true)
    infix fun ULong.geq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "geq", inverted = true)
    infix fun String.geq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "geq", inverted = true)
    infix fun Char.geq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "geq", inverted = true)

    // Variable leq Basic
    // Booleans are not included
    infix fun Var.leq(target : Number) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "leq")
    infix fun Var.leq(target : UByte) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "leq")
    infix fun Var.leq(target : UShort) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "leq")
    infix fun Var.leq(target : UInt) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "leq")
    infix fun Var.leq(target : ULong) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "leq")
    infix fun Var.leq(target : String) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "leq")
    infix fun Var.leq(target : Char) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "leq")
    infix fun Number.leq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "leq", inverted = true)
    infix fun UByte.leq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "leq", inverted = true)
    infix fun UShort.leq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "leq", inverted = true)
    infix fun UInt.leq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "leq", inverted = true)
    infix fun ULong.leq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "leq", inverted = true)
    infix fun String.leq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "leq", inverted = true)
    infix fun Char.leq(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "leq", inverted = true)

    // Variable gt Basic
    // Booleans are not included
    infix fun Var.gt(target : Number) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "gt")
    infix fun Var.gt(target : UByte) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "gt")
    infix fun Var.gt(target : UShort) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "gt")
    infix fun Var.gt(target : UInt) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "gt")
    infix fun Var.gt(target : ULong) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "gt")
    infix fun Var.gt(target : String) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "gt")
    infix fun Var.gt(target : Char) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "gt")
    infix fun Number.gt(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "gt", inverted = true)
    infix fun UByte.gt(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "gt", inverted = true)
    infix fun UShort.gt(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "gt", inverted = true)
    infix fun UInt.gt(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "gt", inverted = true)
    infix fun ULong.gt(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "gt", inverted = true)
    infix fun String.gt(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "gt", inverted = true)
    infix fun Char.gt(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "gt", inverted = true)

    // Variable lt Basic
    infix fun Var.lt(target : Number) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "lt")
    infix fun Var.lt(target : UByte) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "lt")
    infix fun Var.lt(target : UShort) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "lt")
    infix fun Var.lt(target : UInt) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "lt")
    infix fun Var.lt(target : ULong) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "lt")
    infix fun Var.lt(target : String) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "lt")
    infix fun Var.lt(target : Char) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "lt")
    infix fun Number.lt(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "lt", inverted = true)
    infix fun UByte.lt(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "lt", inverted = true)
    infix fun UShort.lt(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "lt", inverted = true)
    infix fun UInt.lt(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "lt", inverted = true)
    infix fun ULong.lt(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "lt", inverted = true)
    infix fun String.lt(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "lt", inverted = true)
    infix fun Char.lt(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "lt", inverted = true)

    // Expression eq Basic
    infix fun Expression.eq(target : Number) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "eq")
    infix fun Expression.eq(target : UByte) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "eq")
    infix fun Expression.eq(target : UShort) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "eq")
    infix fun Expression.eq(target : UInt) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "eq")
    infix fun Expression.eq(target : ULong) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "eq")
    infix fun Expression.eq(target : String) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "eq")
    infix fun Expression.eq(target : Char) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "eq")
    infix fun Expression.eq(target : Boolean) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "eq")
    infix fun Number.eq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "eq", inverted = true)
    infix fun UByte.eq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "eq", inverted = true)
    infix fun UShort.eq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "eq", inverted = true)
    infix fun UInt.eq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "eq", inverted = true)
    infix fun ULong.eq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "eq", inverted = true)
    infix fun String.eq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "eq", inverted = true)
    infix fun Char.eq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "eq", inverted = true)
    infix fun Boolean.eq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "eq", inverted = true)

    // Expression neq Basic
    infix fun Expression.neq(target : Number) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "neq")
    infix fun Expression.neq(target : UByte) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "neq")
    infix fun Expression.neq(target : UShort) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "neq")
    infix fun Expression.neq(target : UInt) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "neq")
    infix fun Expression.neq(target : ULong) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "neq")
    infix fun Expression.neq(target : String) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "neq")
    infix fun Expression.neq(target : Char) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "neq")
    infix fun Expression.neq(target : Boolean) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "neq")
    infix fun Number.neq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "neq", inverted = true)
    infix fun UByte.neq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "neq", inverted = true)
    infix fun UShort.neq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "neq", inverted = true)
    infix fun UInt.neq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "neq", inverted = true)
    infix fun ULong.neq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "neq", inverted = true)
    infix fun String.neq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "neq", inverted = true)
    infix fun Char.neq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "neq", inverted = true)
    infix fun Boolean.neq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "neq", inverted = true)

    // Expression geq Basic
    // Booleans are not included
    infix fun Expression.geq(target : Number) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "geq")
    infix fun Expression.geq(target : UByte) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "geq")
    infix fun Expression.geq(target : UShort) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "geq")
    infix fun Expression.geq(target : UInt) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "geq")
    infix fun Expression.geq(target : ULong) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "geq")
    infix fun Expression.geq(target : String) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "geq")
    infix fun Expression.geq(target : Char) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "geq")
    infix fun Number.geq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "geq", inverted = true)
    infix fun UByte.geq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "geq", inverted = true)
    infix fun UShort.geq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "geq", inverted = true)
    infix fun UInt.geq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "geq", inverted = true)
    infix fun ULong.geq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "geq", inverted = true)
    infix fun String.geq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "geq", inverted = true)
    infix fun Char.geq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "geq", inverted = true)

    // Expression leq Basic
    // Booleans are not included
    infix fun Expression.leq(target : Number) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "leq")
    infix fun Expression.leq(target : UByte) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "leq")
    infix fun Expression.leq(target : UShort) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "leq")
    infix fun Expression.leq(target : UInt) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "leq")
    infix fun Expression.leq(target : ULong) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "leq")
    infix fun Expression.leq(target : String) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "leq")
    infix fun Expression.leq(target : Char) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "leq")
    infix fun Number.leq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "leq", inverted = true)
    infix fun UByte.leq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "leq", inverted = true)
    infix fun UShort.leq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "leq", inverted = true)
    infix fun UInt.leq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "leq", inverted = true)
    infix fun ULong.leq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "leq", inverted = true)
    infix fun String.leq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "leq", inverted = true)
    infix fun Char.leq(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "leq", inverted = true)

    // Expression gt Basic
    // Booleans are not included
    infix fun Expression.gt(target : Number) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "gt")
    infix fun Expression.gt(target : UByte) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "gt")
    infix fun Expression.gt(target : UShort) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "gt")
    infix fun Expression.gt(target : UInt) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "gt")
    infix fun Expression.gt(target : ULong) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "gt")
    infix fun Expression.gt(target : String) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "gt")
    infix fun Expression.gt(target : Char) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "gt")
    infix fun Number.gt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "gt", inverted = true)
    infix fun UByte.gt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "gt", inverted = true)
    infix fun UShort.gt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "gt", inverted = true)
    infix fun UInt.gt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "gt", inverted = true)
    infix fun ULong.gt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "gt", inverted = true)
    infix fun String.gt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "gt", inverted = true)
    infix fun Char.gt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "gt", inverted = true)

    // Expression lt Basic
    // Booleans are not included
    infix fun Expression.lt(target : Number) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "lt")
    infix fun Expression.lt(target : UByte) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "lt")
    infix fun Expression.lt(target : UShort) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "lt")
    infix fun Expression.lt(target : UInt) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "lt")
    infix fun Expression.lt(target : ULong) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "lt")
    infix fun Expression.lt(target : String) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "lt")
    infix fun Expression.lt(target : Char) : ExpressionBasicCondition = ExpressionBasicCondition(this, target, "lt")
    infix fun Number.lt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "lt", inverted = true)
    infix fun UByte.lt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "lt", inverted = true)
    infix fun UShort.lt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "lt", inverted = true)
    infix fun UInt.lt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "lt", inverted = true)
    infix fun ULong.lt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "lt", inverted = true)
    infix fun String.lt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "lt", inverted = true)
    infix fun Char.lt(target : Expression) : ExpressionBasicCondition = ExpressionBasicCondition(target, this, "lt", inverted = true)

    // Variable eq Variable
    infix fun Var.eq(target : Var) : VariableVariableCondition = VariableVariableCondition(this.name, target.name, subsystemName, "eq")

    // Variable neq Variable
    infix fun Var.neq(target : Var) : VariableVariableCondition = VariableVariableCondition(this.name, target.name, subsystemName, "neq")

    // Variable geq Variable
    infix fun Var.geq(target : Var) : VariableVariableCondition = VariableVariableCondition(this.name, target.name, subsystemName, "geq")

    // Variable leq Variable
    infix fun Var.leq(target : Var) : VariableVariableCondition = VariableVariableCondition(this.name, target.name, subsystemName, "leq")

    // Variable gt Variable
    infix fun Var.gt(target : Var) : VariableVariableCondition = VariableVariableCondition(this.name, target.name, subsystemName, "gt")

    // Variable lt Variable
    infix fun Var.lt(target : Var) : VariableVariableCondition = VariableVariableCondition(this.name, target.name, subsystemName, "lt")

    // Variable eq Expression
    infix fun Var.eq(target : Expression) : VariableExpressionCondition = VariableExpressionCondition(this.name, target, subsystemName, "eq")
    infix fun Expression.eq(target : Var) : VariableExpressionCondition = VariableExpressionCondition(target.name, this, subsystemName, "eq", inverted = true)

    // Variable neq Expression
    infix fun Var.neq(target : Expression) : VariableExpressionCondition = VariableExpressionCondition(this.name, target, subsystemName, "neq")
    infix fun Expression.neq(target : Var) : VariableExpressionCondition = VariableExpressionCondition(target.name, this, subsystemName, "neq", inverted = true)

    // Variable geq Expression
    infix fun Var.geq(target : Expression) : VariableExpressionCondition = VariableExpressionCondition(this.name, target, subsystemName, "geq")
    infix fun Expression.geq(target : Var) : VariableExpressionCondition = VariableExpressionCondition(target.name, this, subsystemName, "geq", inverted = true)

    // Variable leq Expression
    infix fun Var.leq(target : Expression) : VariableExpressionCondition = VariableExpressionCondition(this.name, target, subsystemName, "leq")
    infix fun Expression.leq(target : Var) : VariableExpressionCondition = VariableExpressionCondition(target.name, this, subsystemName, "leq", inverted = true)

    // Variable gt Expression
    infix fun Var.gt(target : Expression) : VariableExpressionCondition = VariableExpressionCondition(this.name, target, subsystemName, "gt")
    infix fun Expression.gt(target : Var) : VariableExpressionCondition = VariableExpressionCondition(target.name, this, subsystemName, "gt", inverted = true)

    // Variable lt Expression
    infix fun Var.lt(target : Expression) : VariableExpressionCondition = VariableExpressionCondition(this.name, target, subsystemName, "lt")
    infix fun Expression.lt(target : Var) : VariableExpressionCondition = VariableExpressionCondition(target.name, this, subsystemName, "lt", inverted = true)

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
    infix fun Boolean.eq(target : Condition) : ConditionBoolCondition = ConditionBoolCondition(target, this, "eq", inverted = true)

    // Condition neq bool
    infix fun Condition.neq(target : Boolean) : ConditionBoolCondition = ConditionBoolCondition(this, target, "neq")
    infix fun Boolean.neq(target : Condition) : ConditionBoolCondition = ConditionBoolCondition(target, this, "neq", inverted = true)

    // Condition eq Variable
    infix fun Condition.eq(target : Var) : ConditionVariableCondition = ConditionVariableCondition(this, target.name, "eq", subsystemName)
    infix fun Var.eq(target : Condition) : ConditionVariableCondition = ConditionVariableCondition(target, this.name, "eq", subsystemName, inverted = true)

    // Condition neq Variable
    infix fun Condition.neq(target : Var) : ConditionVariableCondition = ConditionVariableCondition(this, target.name, "neq", subsystemName)
    infix fun Var.neq(target : Condition) : ConditionVariableCondition = ConditionVariableCondition(target, this.name, "neq", subsystemName, inverted = true)

    // Condition eq Expression
    infix fun Condition.eq(target : Expression) : ConditionExpressionCondition = ConditionExpressionCondition(this, target, "eq")
    infix fun Expression.eq(target : Condition) : ConditionExpressionCondition = ConditionExpressionCondition(target, this, "eq", inverted = true)

    // Condition neq Expression
    infix fun Condition.neq(target : Expression) : ConditionExpressionCondition = ConditionExpressionCondition(this, target, "neq")
    infix fun Expression.neq(target : Condition) : ConditionExpressionCondition = ConditionExpressionCondition(target, this, "neq", inverted = true)

    // Condition eq Condition
    infix fun Condition.eq(target : Condition) : ConditionConditionCondition = ConditionConditionCondition(this, target, "eq")

    // Condition neq Condition
    infix fun Condition.neq(target : Condition) : ConditionConditionCondition = ConditionConditionCondition(this, target, "neq")


    // BOOLEAN ONLY OPERATIONS

    // Variable and bool
    infix fun Var.and(target : Boolean) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "and")
    infix fun Boolean.and(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "and", inverted = true)

    // Variable or bool
    infix fun Var.or(target : Boolean) : VariableBasicCondition = VariableBasicCondition(this.name, target, subsystemName, "or")
    infix fun Boolean.or(target : Var) : VariableBasicCondition = VariableBasicCondition(target.name, this, subsystemName, "or", inverted = true)

    // Variable and Condition
    infix fun Var.and(target : Condition) : ConditionVariableCondition = ConditionVariableCondition(target, this.name, "and", subsystemName, inverted = true)
    infix fun Condition.and(target : Var) : ConditionVariableCondition = ConditionVariableCondition(this, target.name, "and", subsystemName)

    // Variable or Condition
    infix fun Var.or(target : Condition) : ConditionVariableCondition = ConditionVariableCondition(target, this.name, "or", subsystemName, inverted = true)
    infix fun Condition.or(target : Var) : ConditionVariableCondition = ConditionVariableCondition(this, target.name, "or", subsystemName)

    // Variable and Variable
    infix fun Var.and(target : Var) : VariableVariableCondition = VariableVariableCondition(this.name, target.name, subsystemName, "and")

    // Variable or Variable
    infix fun Var.or(target : Var) : VariableVariableCondition = VariableVariableCondition(this.name, target.name, subsystemName, "or")

    // Condition and Condition
    infix fun Condition.and(target : Condition) : ConditionConditionCondition = ConditionConditionCondition(this, target, "and")

    // Condition or Condition
    infix fun Condition.or(target : Condition) : ConditionConditionCondition = ConditionConditionCondition(this, target, "or")

    // NOT functions

    fun not(target : Boolean) = DefaultCondition(!target)

    fun not(target : Var) = NotVariableCondition(target.name, subsystemName)

    fun not(target : Condition) = NotConditionCondition(target)
}