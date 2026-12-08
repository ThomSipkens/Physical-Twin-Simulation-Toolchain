package com.github.ThomSipkens.engine.Update

import com.github.ThomSipkens.engine.log.Log
import com.github.ThomSipkens.engine.log.LogType
import com.github.ThomSipkens.engine.util.MAX_DOUBLE_PRECISION
import com.github.ThomSipkens.engine.util.isAcceptableType

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

// Return null when a mistake happens
fun evaluateCondition(value: Any, targetValue: Any, typeSensitive: Boolean, operator: String) : Boolean? {
    if (typeSensitive && value::class != targetValue::class) {
        Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) $operator $targetValue (${targetValue::class.simpleName})'. There was no way to evaluate these types. This may be due to type-sensitivity.", LogType.ERROR)
        return null
    }

    if (!(isAcceptableType(value) && isAcceptableType(targetValue))) {
        Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) $operator $targetValue (${targetValue::class.simpleName})'. There was an unsupported type used.", LogType.ERROR)
        return null
    }

    if ((value is Double && value.isNaN()) || (value is Float && value.isNaN()) ||
        (targetValue is Double && targetValue.isNaN()) || (targetValue is Float && targetValue.isNaN())) {
        Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) $operator $targetValue (${targetValue::class.simpleName})'. One of the values is NaN.", LogType.ERROR)
        return null
    }

    return when (operator) {
        "and" -> evaluateAnd(value, targetValue)
        "or" -> evaluateOr(value, targetValue)
        "eq" -> evaluateEq(value, targetValue, typeSensitive, operator)
        "neq" -> evaluateEq(value, targetValue, typeSensitive, operator)?.not()
        "geq" -> evaluateDifference(value, targetValue, typeSensitive, operator)
        "leq" -> evaluateDifference(value, targetValue, typeSensitive, operator)
        "gt" -> evaluateDifference(value, targetValue, typeSensitive, operator)
        "lt" -> evaluateDifference(value, targetValue, typeSensitive, operator)
        else -> {
            Log.addToLog("[System] - Could not evaluate RuleCondition. The given operator $operator is not supported. This is likely a backend issue.", LogType.ERROR)
            null
        }
    }
}

private fun evaluateAnd(value: Any, targetValue: Any) : Boolean? {
    if (value is Boolean && targetValue is Boolean) {
        return value && targetValue
    }
    Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) and $targetValue (${targetValue::class.simpleName})'. There was no way to evaluate these types. This operation is Boolean only.", LogType.ERROR)
    return null
}

private fun evaluateOr(value: Any, targetValue: Any) : Boolean? {
    if (value is Boolean && targetValue is Boolean) {
        return value || targetValue
    }
    Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) or $targetValue (${targetValue::class.simpleName})'. There was no way to evaluate these types. This operation is Boolean only.", LogType.ERROR)
    return null
}

// Compare eq, neq
// neq can invert the result
private fun evaluateEq(value: Any, targetValue: Any, typeSensitive: Boolean, operator : String) : Boolean? {
    if (value::class == targetValue::class) {
        return when {
            value is Double && targetValue is Double -> value == targetValue
            value is Float && targetValue is Float -> value == targetValue
            else -> value == targetValue
        }
    }

    if (!typeSensitive) {
        if (isNumber(value) && isNumber(targetValue)) {
            if (value is Double || value is Float || targetValue is Double || targetValue is Float) {
                if ((value is Long && (value > MAX_DOUBLE_PRECISION || value < -MAX_DOUBLE_PRECISION)) || (value is ULong && value > MAX_DOUBLE_PRECISION.toULong()) ||
                    (targetValue is Long && (targetValue > MAX_DOUBLE_PRECISION || targetValue < -MAX_DOUBLE_PRECISION)) || (targetValue is ULong && targetValue > MAX_DOUBLE_PRECISION.toULong())) {
                    Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) $operator $targetValue (${targetValue::class.simpleName})'. One of the values is too big.", LogType.ERROR)
                    return null
                }
            }
            return compareNumbers(value, targetValue) == 0
        }

        if (value is String || targetValue is String || value is Char || targetValue is Char) {
            return value.toString() == targetValue.toString()
        }
    }

    Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) $operator $targetValue (${targetValue::class.simpleName})'. There was no way to evaluate these types. This may be due to type-sensitivity.", LogType.ERROR)
    return null
}

// Compare >,<,>=,<=
private fun evaluateDifference(value: Any, targetValue: Any, typeSensitive: Boolean, operator : String) : Boolean? {
    if (isNumber(value) && isNumber(targetValue)) {
        if (value is Double || value is Float || targetValue is Double || targetValue is Float) {
            if ((value is Long && (value > MAX_DOUBLE_PRECISION || value < -MAX_DOUBLE_PRECISION)) || (value is ULong && value > MAX_DOUBLE_PRECISION.toULong()) ||
                (targetValue is Long && (targetValue > MAX_DOUBLE_PRECISION || targetValue < -MAX_DOUBLE_PRECISION)) || (targetValue is ULong && targetValue > MAX_DOUBLE_PRECISION.toULong())) {
                Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) $operator $targetValue (${targetValue::class.simpleName})'. One of the values is too big.", LogType.ERROR)
                return null
            }
        }

        val result = compareNumbers(value, targetValue)
        when (operator) {
            "geq" -> return result >= 0
            "leq" -> return result <= 0
            "gt" -> return result > 0
            "lt" -> return result < 0
            else -> {
                Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) $operator $targetValue (${targetValue::class.simpleName})'. There was no way to evaluate these types. This may be due to type-sensitivity.", LogType.ERROR)
                return null
            }
        }
    }

    if (value is String && targetValue is String) {
        when (operator) {
            "geq" -> return value >= targetValue
            "leq" -> return value <= targetValue
            "gt" -> return value > targetValue
            "lt" -> return value < targetValue
        }
    }

    if (value is Char && targetValue is Char) {
        when (operator) {
            "geq" -> return value >= targetValue
            "leq" -> return value <= targetValue
            "gt" -> return value > targetValue
            "lt" -> return value < targetValue
        }
    }

    if (!typeSensitive && ((value is Char && targetValue is String) || (value is String && targetValue is Char))) {
        when (operator) {
            "geq" -> return value.toString() >= targetValue.toString()
            "leq" -> return value.toString() <= targetValue.toString()
            "gt" -> return value.toString() > targetValue.toString()
            "lt" -> return value.toString() < targetValue.toString()
        }
    }

    Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) $operator $targetValue (${targetValue::class.simpleName})'. There was no way to evaluate these types. This may be due to type-sensitivity.", LogType.ERROR)
    return null
}

// Compare numbers
// Pre: call isNumber on the values
private fun compareNumbers(value : Any, targetValue: Any) : Int {
    if (value is Double || value is Float || targetValue is Double || targetValue is Float) {
        val valueDouble = toDouble(value)
        val targetDouble = toDouble(targetValue)

        return valueDouble!!.compareTo(targetDouble!!)
    }
    if (value is ULong && targetValue is ULong) {
        return value.compareTo(targetValue)
    }
    if (value is ULong) {
        val targetLong = toLong(targetValue)

        if (targetLong!! < 0L) {
            return 1
        } else {
            return value.compareTo(targetLong.toULong())
        }
    }
    if (targetValue is ULong) {
        val valueLong = toLong(value)

        if (valueLong!! < 0L) {
            return -1
        } else {
            return valueLong.toULong().compareTo(targetValue)
        }
    }
    return toLong(value)!!.compareTo(toLong(targetValue)!!)
}

// Check if it a number.
private fun isNumber(var1 : Any) : Boolean {
    return (var1 is Number || var1 is UShort || var1 is UByte || var1 is UInt || var1 is ULong)
}

private fun toDouble(var1 : Any) : Double? {
    return when (var1) {
        is Number -> var1.toDouble()
        is UInt -> var1.toDouble()
        is ULong -> var1.toDouble()
        is UByte -> var1.toDouble()
        is UShort -> var1.toDouble()
        else -> {
            Log.addToLog("[System] - Could not transform type ${var1::class.simpleName} to double. This is likely a backend issue.", LogType.ERROR)
            null
        }
    }
}

private fun toLong(var1 : Any) : Long? {
    return when (var1) {
        is Number -> var1.toLong()
        is UByte -> var1.toLong()
        is UShort -> var1.toLong()
        is UInt -> var1.toLong()
        else -> {
            Log.addToLog("[System] - Could not convert type ${var1::class.simpleName} to Long. This function is meant for Number, UByte, UShort, UInt only. This is a backend error.", LogType.ERROR)
            null
        }
    }
}