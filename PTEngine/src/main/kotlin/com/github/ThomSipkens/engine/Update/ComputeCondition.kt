package com.github.ThomSipkens.engine.Update

import com.github.ThomSipkens.engine.util.MAX_DOUBLE_PRECISION
import com.github.ThomSipkens.engine.util.isUnsigned

fun evaluateCondition(value : Any, targetValue : Any, typeSensitive : Boolean, operator : String) : Boolean? {
    when (operator) {
        "eq" -> {
            if (value::class == targetValue::class) {
                return targetValue == value
            } else if (!typeSensitive) {
                if ((value is Number || isUnsigned(value)) && (targetValue is Number || isUnsigned(targetValue))) {
                    val valueDouble = toDouble(value) ?: return null
                    val targetDouble = toDouble(targetValue) ?: return null
                    return if (valueDouble > MAX_DOUBLE_PRECISION || targetDouble > MAX_DOUBLE_PRECISION) {
                        value.toString() == targetValue.toString()
                    } else {
                        valueDouble == targetDouble
                    }
                }

                if (value is String || targetValue is String || value is Char || targetValue is Char) {
                    return value.toString() == targetValue.toString()
                }
            }
            throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) == $targetValue (${targetValue::class})'. " +
                    "There was no way to evaluate these types. This may be due to type-sensitivity.")
        }
        "neq" -> {
            if (value::class == targetValue::class) {
                return targetValue != value
            } else if (!typeSensitive) {
                if ((value is Number || isUnsigned(value)) && (targetValue is Number || isUnsigned(targetValue))) {
                    val valueDouble = toDouble(value) ?: return null
                    val targetDouble = toDouble(targetValue) ?: return null
                    return if (valueDouble > MAX_DOUBLE_PRECISION || targetDouble > MAX_DOUBLE_PRECISION) {
                        value.toString() != targetValue.toString()
                    } else {
                        valueDouble != targetDouble
                    }
                }

                if (value is String || targetValue is String || value is Char || targetValue is Char) {
                    return value.toString() != targetValue.toString()
                }
            }
            throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) != $targetValue (${targetValue::class})'. " +
                    "There was no way to evaluate these types. This may be due to type-sensitivity.")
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
                        }
                    }
                    value is String -> {
                        return value >= targetValue.toString()
                    }
                    value is Char -> {
                        return value >= targetValue.toString().toCharArray()[0]
                    }
                    else ->  {
                        throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) >= $targetValue (${targetValue::class})'. " +
                                "There was no way to evaluate these types. This may be due to type-sensitivity.")
                    }
                }
            } else if(!typeSensitive) {
                if ((value is Number || isUnsigned(value)) && (targetValue is Number || isUnsigned(targetValue))) {
                    val valueDouble = toDouble(value) ?: return null
                    val targetDouble = toDouble(targetValue) ?: return null
                    if (valueDouble > MAX_DOUBLE_PRECISION || targetDouble > MAX_DOUBLE_PRECISION) {
                        when {
                            value is Long && targetValue is Long -> return value >= targetValue
                            value is ULong && targetValue is ULong -> return value >= targetValue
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
                                throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) >= $targetValue (${targetValue::class})'. " +
                                        "There was no way to evaluate these types. This may be due to type-sensitivity.")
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
            throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) >= $targetValue (${targetValue::class})'. " +
                    "There was no way to evaluate these types. This may be due to type-sensitivity.")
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
                        }
                    }
                    value is String -> {
                        return value <= targetValue.toString()
                    }
                    value is Char -> {
                        return value <= targetValue.toString().toCharArray()[0]
                    }
                    else ->  {
                        throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) <= $targetValue (${targetValue::class})'. " +
                                "There was no way to evaluate these types. This may be due to type-sensitivity.")
                    }
                }
            } else if(!typeSensitive) {
                if ((value is Number || isUnsigned(value)) && (targetValue is Number || isUnsigned(targetValue))) {
                    val valueDouble = toDouble(value) ?: return null
                    val targetDouble = toDouble(targetValue) ?: return null
                    if (valueDouble > MAX_DOUBLE_PRECISION || targetDouble > MAX_DOUBLE_PRECISION) {
                        when {
                            value is Long && targetValue is Long -> return value <= targetValue
                            value is ULong && targetValue is ULong -> return value <= targetValue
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
                                throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) <= $targetValue (${targetValue::class})'. " +
                                        "There was no way to evaluate these types. This may be due to type-sensitivity.")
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
            throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) <= $targetValue (${targetValue::class})'. " +
                    "There was no way to evaluate these types. This may be due to type-sensitivity.")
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
                        }
                    }
                    value is String -> {
                        return value > targetValue.toString()
                    }
                    value is Char -> {
                        return value > targetValue.toString().toCharArray()[0]
                    }
                    else ->  {
                        throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) > $targetValue (${targetValue::class})'. " +
                                "There was no way to evaluate these types. This may be due to type-sensitivity.")
                    }
                }
            } else if(!typeSensitive) {
                if ((value is Number || isUnsigned(value)) && (targetValue is Number || isUnsigned(targetValue))) {
                    val valueDouble = toDouble(value) ?: return null
                    val targetDouble = toDouble(targetValue) ?: return null
                    if (valueDouble > MAX_DOUBLE_PRECISION || targetDouble > MAX_DOUBLE_PRECISION) {
                        when {
                            value is Long && targetValue is Long -> return value > targetValue
                            value is ULong && targetValue is ULong -> return value > targetValue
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
                                throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) > $targetValue (${targetValue::class})'. " +
                                        "There was no way to evaluate these types. This may be due to type-sensitivity.")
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
            throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) > $targetValue (${targetValue::class})'. " +
                    "There was no way to evaluate these types. This may be due to type-sensitivity.")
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
                        }
                    }
                    value is String -> {
                        return value < targetValue.toString()
                    }
                    value is Char -> {
                        return value < targetValue.toString().toCharArray()[0]
                    }
                    else ->  {
                        throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) < $targetValue (${targetValue::class})'. " +
                                "There was no way to evaluate these types. This may be due to type-sensitivity.")
                    }
                }
            } else if(!typeSensitive) {
                if ((value is Number || isUnsigned(value)) && (targetValue is Number || isUnsigned(targetValue))) {
                    val valueDouble = toDouble(value) ?: return null
                    val targetDouble = toDouble(targetValue) ?: return null
                    if (valueDouble > MAX_DOUBLE_PRECISION || targetDouble > MAX_DOUBLE_PRECISION) {
                        when {
                            value is Long && targetValue is Long -> return value < targetValue
                            value is ULong && targetValue is ULong -> return value < targetValue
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
                                throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) < $targetValue (${targetValue::class})'. " +
                                        "There was no way to evaluate these types. This may be due to type-sensitivity.")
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
            throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) < $targetValue (${targetValue::class})'. " +
                    "There was no way to evaluate these types. This may be due to type-sensitivity.")
        }
        "and" -> {
            if (value is Boolean && targetValue is Boolean) {
                return value && targetValue
            }
            throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) and $targetValue (${targetValue::class})'. " +
                    "There was no way to evaluate these types. This operation is Boolean only (or a representative that can evaluate into a Boolean.")
        }
        "or" -> {
            if (value is Boolean && targetValue is Boolean) {
                return value || targetValue
            }
            throw Exception("[System] - Error - Could not evaluate condition '$value (${value::class}) or $targetValue (${targetValue::class})'. " +
                    "There was no way to evaluate these types. This operation is Boolean only (or a representative that can evaluate into a Boolean.")
        }
        else -> throw Exception("[System] - Error - Could not evaluate RuleCondition. The given operator $operator is not supported. This is likely a backend issue.")
    }
}