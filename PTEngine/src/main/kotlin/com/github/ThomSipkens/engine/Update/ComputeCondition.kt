package com.github.ThomSipkens.engine.Update

import com.github.ThomSipkens.engine.log.Log
import com.github.ThomSipkens.engine.log.LogType
import com.github.ThomSipkens.engine.util.MAX_DOUBLE_PRECISION
import com.github.ThomSipkens.engine.util.isUnsigned
import kotlin.math.*

fun evaluateCondition(value : Any, targetValue : Any, typeSensitive : Boolean, operator : String) : Boolean? {
    when (operator) {
        "eq" -> {
            if (value::class == targetValue::class) {
                return targetValue == value
            } else if (!typeSensitive) {
                if ((value is Number || isUnsigned(value)) && (targetValue is Number || isUnsigned(targetValue))) {
                    val valueDouble = toDouble(value) ?: return null
                    val targetDouble = toDouble(targetValue) ?: return null
                    return if (abs(valueDouble) > MAX_DOUBLE_PRECISION || abs(targetDouble) > MAX_DOUBLE_PRECISION) {
                        value.toString() == targetValue.toString()
                    } else {
                        valueDouble == targetDouble
                    }
                }

                if (value is String || targetValue is String || value is Char || targetValue is Char) {
                    return value.toString() == targetValue.toString()
                }
            }
            Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) == $targetValue (${targetValue::class.simpleName})'. There was no way to evaluate these types. This may be due to type-sensitivity.", LogType.ERROR)
            return null
        }
        "neq" -> {
            if (value::class == targetValue::class) {
                return targetValue != value
            } else if (!typeSensitive) {
                if ((value is Number || isUnsigned(value)) && (targetValue is Number || isUnsigned(targetValue))) {
                    val valueDouble = toDouble(value) ?: return null
                    val targetDouble = toDouble(targetValue) ?: return null
                    return if (abs(valueDouble) > MAX_DOUBLE_PRECISION || abs(targetDouble) > MAX_DOUBLE_PRECISION) {
                        value.toString() != targetValue.toString()
                    } else {
                        valueDouble != targetDouble
                    }
                }

                if (value is String || targetValue is String || value is Char || targetValue is Char) {
                    return value.toString() != targetValue.toString()
                }
            }
            Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) != $targetValue (${targetValue::class.simpleName})'. There was no way to evaluate these types. This may be due to type-sensitivity.", LogType.ERROR)
            return null
        }
        "geq" -> {
            if (value::class == targetValue::class) {
                when {
                    value is Number -> {
                        when {
                            value is Int && targetValue is Int -> return value >= targetValue
                            value is Long && targetValue is Long -> return value >= targetValue
                            value is Byte && targetValue is Byte -> return value >= targetValue
                            value is Short && targetValue is Short -> return value >= targetValue
                            value is Double && targetValue is Double -> return value >= targetValue
                            value is Float && targetValue is Float -> return value >= targetValue
                        }
                    }
                    value is UInt -> {
                        return value >= targetValue as UInt
                    }
                    value is ULong -> {
                        return value >= targetValue as ULong
                    }
                    value is UByte -> {
                        return value >= targetValue as UByte
                    }
                    value is UShort -> {
                        return value >= targetValue as UShort
                    }
                    value is String -> {
                        return value >= targetValue.toString()
                    }
                    value is Char -> {
                        return value >= targetValue.toString().toCharArray()[0]
                    }
                    else ->  {
                        Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) >= $targetValue (${targetValue::class.simpleName})'. There was no way to evaluate these types. This may be due to type-sensitivity.", LogType.ERROR)
                        return null
                    }
                }
            } else if(!typeSensitive) {
                if ((value is Number || isUnsigned(value)) && (targetValue is Number || isUnsigned(targetValue))) {
                    val valueDouble = toDouble(value) ?: return null
                    val targetDouble = toDouble(targetValue) ?: return null
                    if (abs(valueDouble) > MAX_DOUBLE_PRECISION || abs(targetDouble) > MAX_DOUBLE_PRECISION) {
                        when {
                            value is ULong && targetValue is Long -> {
                                if (value > Long.MAX_VALUE.toULong()) {
                                    return true
                                } else {
                                    return value.toLong() >= targetValue
                                }
                            }
                            value is Long && targetValue is ULong -> {
                                if (targetValue > Long.MAX_VALUE.toULong()) {
                                    return false
                                } else {
                                    return value >= targetValue.toLong()
                                }
                            }
                            else -> {
                                Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) >= $targetValue (${targetValue::class.simpleName})'. There was no way to evaluate these types. This may be due to type-sensitivity.", LogType.ERROR)
                                return null
                            }
                        }
                    } else {
                        return valueDouble >= targetDouble
                    }
                }

                if (value is String && targetValue is Char) {
                    return value >= targetValue.toString()
                }

                if (value is Char && targetValue is String) {
                    return value.toString() >= targetValue
                }
            }
            Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) >= $targetValue (${targetValue::class.simpleName})'. There was no way to evaluate these types. This may be due to type-sensitivity.", LogType.ERROR)
            return null
        }
        "leq" -> {
            if (value::class == targetValue::class) {
                when {
                    value is Number -> {
                        when {
                            value is Int && targetValue is Int -> return value <= targetValue
                            value is Long && targetValue is Long -> return value <= targetValue
                            value is Byte && targetValue is Byte -> return value <= targetValue
                            value is Short && targetValue is Short -> return value <= targetValue
                            value is Double && targetValue is Double -> return value <= targetValue
                            value is Float && targetValue is Float -> return value <= targetValue
                        }
                    }
                    value is UInt -> {
                        return value <= targetValue as UInt
                    }
                    value is ULong -> {
                        return value <= targetValue as ULong
                    }
                    value is UByte -> {
                        return value <= targetValue as UByte
                    }
                    value is UShort -> {
                        return value <= targetValue as UShort
                    }
                    value is String -> {
                        return value <= targetValue.toString()
                    }
                    value is Char -> {
                        return value <= targetValue.toString().toCharArray()[0]
                    }
                    else ->  {
                        Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) <= $targetValue (${targetValue::class.simpleName})'. There was no way to evaluate these types. This may be due to type-sensitivity.", LogType.ERROR)
                        return null
                    }
                }
            } else if(!typeSensitive) {
                if ((value is Number || isUnsigned(value)) && (targetValue is Number || isUnsigned(targetValue))) {
                    val valueDouble = toDouble(value) ?: return null
                    val targetDouble = toDouble(targetValue) ?: return null
                    if (abs(valueDouble) > MAX_DOUBLE_PRECISION || abs(targetDouble) > MAX_DOUBLE_PRECISION) {
                        when {
                            value is ULong && targetValue is Long -> {
                                if (value > Long.MAX_VALUE.toULong()) {
                                    return false
                                } else {
                                    return value.toLong() <= targetValue
                                }
                            }
                            value is Long && targetValue is ULong -> {
                                if (targetValue > Long.MAX_VALUE.toULong()) {
                                    return true
                                } else {
                                    return value <= targetValue.toLong()
                                }
                            }
                            else -> {
                                Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) <= $targetValue (${targetValue::class.simpleName})'. There was no way to evaluate these types. This may be due to type-sensitivity.", LogType.ERROR)
                                return null
                            }
                        }
                    } else {
                        return valueDouble <= targetDouble
                    }
                }

                if (value is String && targetValue is Char) {
                    return value <= targetValue.toString()
                }

                if (value is Char && targetValue is String) {
                    return value.toString() <= targetValue
                }
            }
            Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) <= $targetValue (${targetValue::class.simpleName})'. There was no way to evaluate these types. This may be due to type-sensitivity.", LogType.ERROR)
            return null
        }
        "gt" -> {
            if (value::class == targetValue::class) {
                when {
                    value is Number -> {
                        when {
                            value is Int && targetValue is Int -> return value > targetValue
                            value is Long && targetValue is Long -> return value > targetValue
                            value is Byte && targetValue is Byte -> return value > targetValue
                            value is Short && targetValue is Short -> return value > targetValue
                            value is Double && targetValue is Double -> return value > targetValue
                            value is Float && targetValue is Float -> return value > targetValue
                        }
                    }
                    value is UInt -> {
                        return value > targetValue as UInt
                    }
                    value is ULong -> {
                        return value > targetValue as ULong
                    }
                    value is UByte -> {
                        return value > targetValue as UByte
                    }
                    value is UShort -> {
                        return value > targetValue as UShort
                    }
                    value is String -> {
                        return value > targetValue.toString()
                    }
                    value is Char -> {
                        return value > targetValue.toString().toCharArray()[0]
                    }
                    else ->  {
                        Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) > $targetValue (${targetValue::class.simpleName})'. There was no way to evaluate these types. This may be due to type-sensitivity.", LogType.ERROR)
                        return null
                    }
                }
            } else if(!typeSensitive) {
                if ((value is Number || isUnsigned(value)) && (targetValue is Number || isUnsigned(targetValue))) {
                    val valueDouble = toDouble(value) ?: return null
                    val targetDouble = toDouble(targetValue) ?: return null
                    if (abs(valueDouble) > MAX_DOUBLE_PRECISION || abs(targetDouble) > MAX_DOUBLE_PRECISION) {
                        when {
                            value is ULong && targetValue is Long -> {
                                if (value > Long.MAX_VALUE.toULong()) {
                                    return true
                                } else {
                                    return value.toLong() > targetValue
                                }
                            }
                            value is Long && targetValue is ULong -> {
                                if (targetValue > Long.MAX_VALUE.toULong()) {
                                    return false
                                } else {
                                    return value > targetValue.toLong()
                                }
                            }
                            else -> {
                                Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) > $targetValue (${targetValue::class.simpleName})'. There was no way to evaluate these types. This may be due to type-sensitivity.", LogType.ERROR)
                                return null
                            }
                        }
                    } else {
                        return valueDouble > targetDouble
                    }
                }

                if (value is String && targetValue is Char) {
                    return value > targetValue.toString()
                }

                if (value is Char && targetValue is String) {
                    return value.toString() > targetValue
                }
            }
            Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) > $targetValue (${targetValue::class.simpleName})'. There was no way to evaluate these types. This may be due to type-sensitivity.", LogType.ERROR)
            return null
        }
        "lt" -> {
            if (value::class == targetValue::class) {
                when {
                    value is Number -> {
                        when {
                            value is Int && targetValue is Int -> return value < targetValue
                            value is Long && targetValue is Long -> return value < targetValue
                            value is Byte && targetValue is Byte -> return value < targetValue
                            value is Short && targetValue is Short -> return value < targetValue
                            value is Double && targetValue is Double -> return value < targetValue
                            value is Float && targetValue is Float -> return value < targetValue
                        }
                    }
                    value is UInt -> {
                        return value < targetValue as UInt
                    }
                    value is ULong -> {
                        return value < targetValue as ULong
                    }
                    value is UByte -> {
                        return value < targetValue as UByte
                    }
                    value is UShort -> {
                        return value < targetValue as UShort
                    }
                    value is String -> {
                        return value < targetValue.toString()
                    }
                    value is Char -> {
                        return value < targetValue.toString().toCharArray()[0]
                    }
                    else ->  {
                        Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) < $targetValue (${targetValue::class.simpleName})'. There was no way to evaluate these types. This may be due to type-sensitivity.", LogType.ERROR)
                        return null
                    }
                }
            } else if(!typeSensitive) {
                if ((value is Number || isUnsigned(value)) && (targetValue is Number || isUnsigned(targetValue))) {
                    val valueDouble = toDouble(value) ?: return null
                    val targetDouble = toDouble(targetValue) ?: return null
                    if (abs(valueDouble) > MAX_DOUBLE_PRECISION || abs(targetDouble) > MAX_DOUBLE_PRECISION) {
                        when {
                            value is ULong && targetValue is Long -> {
                                if (value > Long.MAX_VALUE.toULong()) {
                                    return false
                                } else {
                                    return value.toLong() < targetValue
                                }
                            }
                            value is Long && targetValue is ULong -> {
                                if (targetValue > Long.MAX_VALUE.toULong()) {
                                    return true
                                } else {
                                    return value < targetValue.toLong()
                                }
                            }
                            else -> {
                                Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) < $targetValue (${targetValue::class.simpleName})'. There was no way to evaluate these types. This may be due to type-sensitivity.", LogType.ERROR)
                                return null
                            }
                        }
                    } else {
                        return valueDouble < targetDouble
                    }
                }

                if (value is String && targetValue is Char) {
                    return value < targetValue.toString()
                }

                if (value is Char && targetValue is String) {
                    return value.toString() < targetValue
                }
            }
            Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) < $targetValue (${targetValue::class.simpleName})'. There was no way to evaluate these types. This may be due to type-sensitivity.", LogType.ERROR)
            return null
        }
        "and" -> {
            if (value is Boolean && targetValue is Boolean) {
                return value && targetValue
            }
            Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) and $targetValue (${targetValue::class.simpleName})'. There was no way to evaluate these types. This operation is Boolean only or a representative that can evaluate into a Boolean.", LogType.ERROR)
            return null
        }
        "or" -> {
            if (value is Boolean && targetValue is Boolean) {
                return value || targetValue
            }
            Log.addToLog("[System] - Could not evaluate condition '$value (${value::class.simpleName}) or $targetValue (${targetValue::class.simpleName})'. There was no way to evaluate these types. This operation is Boolean only or a representative that can evaluate into a Boolean.", LogType.ERROR)
            return null
        }
        else -> {
            Log.addToLog("[System] - Could not evaluate RuleCondition. The given operator $operator is not supported. This is likely a backend issue.", LogType.ERROR)
            return null
        }
    }
}