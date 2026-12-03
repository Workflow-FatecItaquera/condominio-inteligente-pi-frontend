package org.example.condominio.data.remote

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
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

/** Aceita um texto simples ou uma lista de textos (ex.: papéis do usuário) e entrega um único texto. */
object StringOuListaSerializer : KSerializer<String> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("StringOuLista", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): String {
        val jsonDecoder = decoder as? JsonDecoder ?: return decoder.decodeString()
        return when (val elemento = jsonDecoder.decodeJsonElement()) {
            is JsonArray -> elemento.joinToString(", ") { (it as? JsonPrimitive)?.contentOrNull ?: it.toString() }
            is JsonPrimitive -> elemento.contentOrNull.orEmpty()
            else -> elemento.toString()
        }
    }

    override fun serialize(encoder: Encoder, value: String) {
        encoder.encodeString(value)
    }
}
