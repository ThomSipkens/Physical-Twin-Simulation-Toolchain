package com.github.ThomSipkens.util.serializer

import com.github.ThomSipkens.util.ENDCOLOR
import com.github.ThomSipkens.util.RED
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonEncoder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonPrimitive

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

// A custom serializer for the IntRange type, which did not exist

object IntRangeSerializer : KSerializer<IntRange> {

    override val descriptor : SerialDescriptor = JsonPrimitive.serializer().descriptor

    override fun serialize(encoder: Encoder, value: IntRange) {
        val jsonEncoder = encoder as? JsonEncoder ?: throw Exception("${RED}[Serializer] - Error - Could not serialize the input. This serializer only supports Json.${ENDCOLOR}")
        jsonEncoder.encodeJsonElement(JsonPrimitive("${value.first}..${value.last}"))
    }

    override fun deserialize(decoder: Decoder): IntRange {
        val jsonDecoder = decoder as? JsonDecoder ?: throw Exception("${RED}[Serializer] - Error - Could not deserialize the input. This serializer only supports Json.${ENDCOLOR}")
        val stringRange = jsonDecoder.decodeJsonElement().jsonPrimitive.content
        val rangeItems = stringRange.split("..")
        return IntRange(rangeItems[0].toInt(), rangeItems[1].toInt())
    }
}