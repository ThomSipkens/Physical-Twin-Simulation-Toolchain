package com.github.ThomSipkens.util.serializer

import com.github.ThomSipkens.util.ENDCOLOR
import com.github.ThomSipkens.util.RED
import com.github.ThomSipkens.util.isAcceptableType
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonEncoder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

// This serializer is used for when any of the supported types have to be combined into one type.
// In this serializer we thus check for each type and if at any point we attempt to serialize an "Any"
// that is not supported, it will already throw an error. By using Objects instead of primitives
// we can ensure that Chars are also supported, while also making it easy to expand later.
object AnySupportedTypeSerializer : KSerializer<Any> {

    override val descriptor : SerialDescriptor = buildClassSerialDescriptor("AnySupportedType") {
        element("type", PrimitiveSerialDescriptor("AnyType", PrimitiveKind.STRING))
        element("value", PrimitiveSerialDescriptor("AnyValue", PrimitiveKind.STRING))
    }

    override fun serialize(encoder: Encoder, value: Any) {
        val jsonEncoder = encoder as? JsonEncoder ?: throw Exception("${RED}[Serializer] - Error - Could not serialize the input. This serializer only supports Json.${ENDCOLOR}")

        if (!isAcceptableType(value)) {
            throw Exception("${RED}[Serializer] - Error - Could not serialize the input. ${value::class} is not an acceptable type.")
        }

        val typeString = value::class.simpleName ?: throw Exception("${RED}[Serializer] - Error - Could not serialize the input. A null value has been detected in one of the defined values.${ENDCOLOR}")

        val jsonObject = buildJsonObject {
            put("type", JsonPrimitive(typeString))
            put("value", JsonPrimitive(value.toString()))
        }
        jsonEncoder.encodeJsonElement(jsonObject)
    }

    override fun deserialize(decoder: Decoder): Any {
        val jsonDecoder = decoder as? JsonDecoder ?: throw Exception("${RED}[Serializer] - Error - Could not deserialize the input. This serializer only supports Json.${ENDCOLOR}")

        val anyElement = jsonDecoder.decodeJsonElement().jsonObject
        val typeString = anyElement.getValue("type").jsonPrimitive.content
        val valueString = anyElement.getValue("value").jsonPrimitive.content

        return when (typeString) {
            "Byte" -> valueString.toByte()
            "Short" -> valueString.toShort()
            "Int" -> valueString.toInt()
            "Long" -> valueString.toLong()
            "Float" -> valueString.toFloat()
            "Double" -> valueString.toDouble()
            "UByte" -> valueString.toUByte()
            "UShort" -> valueString.toUShort()
            "UInt" -> valueString.toUInt()
            "ULong" -> valueString.toULong()
            "Boolean" -> valueString.toBoolean()
            "String" -> valueString
            "Char" -> valueString[0]
            else -> throw Exception("${RED}[Serializer] - Error - Could not deserialize the input. ${typeString} is not an acceptable type.${ENDCOLOR}")
        }
    }
}