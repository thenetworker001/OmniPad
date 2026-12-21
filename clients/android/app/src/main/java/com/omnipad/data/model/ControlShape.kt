package com.omnipad.data.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

@Serializable(with = ControlShapeSerializer::class)
enum class ControlShape {
    CIRCLE,
    RECTANGLE
}

object ControlShapeSerializer : KSerializer<ControlShape> {

    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor(
            "ControlShape",
            PrimitiveKind.STRING
        )

    override fun serialize(
        encoder: Encoder,
        value: ControlShape
    ) {
        encoder.encodeString(value.name)
    }

    override fun deserialize(decoder: Decoder): ControlShape {
        return when (decoder.decodeString()) {
            "CIRCLE" -> ControlShape.CIRCLE

            "SQUARE",
            "ROUNDED_RECTANGLE",
            "RECTANGLE" -> ControlShape.RECTANGLE

            else -> throw IllegalArgumentException(
                "Unknown control shape"
            )
        }
    }
}