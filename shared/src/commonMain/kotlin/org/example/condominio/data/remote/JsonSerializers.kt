package org.example.condominio.data.remote

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import org.example.condominio.util.paraDataHoraOuNull
import org.example.condominio.util.paraTextoIso

/** Aceita data/hora ISO com frações de segundo, "Z" ou deslocamento de fuso. */
object LocalDateTimeLenientSerializer : KSerializer<LocalDateTime> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("LocalDateTimeLenient", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): LocalDateTime {
        val texto = decoder.decodeString()
        return texto.paraDataHoraOuNull() ?: error("Data/hora inválida: $texto")
    }

    override fun serialize(encoder: Encoder, value: LocalDateTime) {
        encoder.encodeString(value.paraTextoIso())
    }
}
