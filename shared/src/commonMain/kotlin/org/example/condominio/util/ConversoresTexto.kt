package org.example.condominio.util

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import kotlin.math.abs
import kotlin.math.roundToLong

private const val TRACO = "—"

// ---------- Texto digitado -> valores ----------

fun String.paraDataOuNull(): LocalDate? =
    runCatching { LocalDate.parse(trim()) }.getOrNull()

fun String.paraDecimalOuNull(): Double? =
    trim().replace(',', '.').toDoubleOrNull()

/** Aceita "AAAA-MM-DDTHH:mm", "AAAA-MM-DDTHH:mm:ss", com espaço no lugar do "T", frações, "Z" e fuso. */
fun String.paraDataHoraOuNull(): LocalDateTime? {
    var texto = trim().replace(' ', 'T')
    if (texto.isEmpty()) return null
    val posT = texto.indexOf('T')
    if (posT < 0) {
        texto += "T00:00:00"
    } else {
        val corte = texto.indexOfAny(charArrayOf('Z', '+', '-'), posT + 1)
        if (corte > 0) texto = texto.substring(0, corte)
        if (texto.length == posT + 6) texto += ":00"
    }
    return runCatching { LocalDateTime.parse(texto) }.getOrNull()
}

fun LocalDateTime.paraTextoIso(): String {
    val texto = toString()
    return if (texto.length == 16) "$texto:00" else texto
}

/** Data e hora digitadas no fuso do aparelho, convertidas para o instante ISO-8601 UTC que a API recebe. */
fun String.paraInstanteUtcOuNull(): String? =
    paraDataHoraOuNull()?.toInstant(TimeZone.currentSystemDefault())?.toString()

/** Instante ISO-8601 da API exibido no fuso do aparelho. */
@OptIn(kotlin.time.ExperimentalTime::class)
fun String?.instanteFormatado(): String {
    val instante = this?.let { runCatching { Instant.parse(it) }.getOrNull() } ?: return this.textoOuTraco()
    return instante.toLocalDateTime(TimeZone.currentSystemDefault()).dataHoraFormatada()
}

// ---------- Valores -> texto exibido nos cards ----------

fun String?.textoOuTraco(): String = if (this.isNullOrBlank()) TRACO else this

fun Number?.numeroOuTraco(): String = this?.toString() ?: TRACO

fun Boolean?.simNao(): String = when (this) {
    true -> "Sim"
    false -> "Não"
    null -> TRACO
}

fun LocalDate?.dataFormatada(): String {
    if (this == null) return TRACO
    val iso = toString()
    return "${iso.substring(8, 10)}/${iso.substring(5, 7)}/${iso.substring(0, 4)}"
}

fun LocalDateTime?.dataHoraFormatada(): String {
    if (this == null) return TRACO
    val iso = paraTextoIso()
    return "${iso.substring(8, 10)}/${iso.substring(5, 7)}/${iso.substring(0, 4)} ${iso.substring(11, 16)}"
}

fun Double?.moeda(): String {
    if (this == null) return TRACO
    val centavos = (this * 100).roundToLong()
    val absoluto = abs(centavos)
    val inteiro = (absoluto / 100).toString().reversed().chunked(3).joinToString(".").reversed()
    val resto = (absoluto % 100).toString().padStart(2, '0')
    val sinal = if (centavos < 0) "-" else ""
    return "R$ $sinal$inteiro,$resto"
}
