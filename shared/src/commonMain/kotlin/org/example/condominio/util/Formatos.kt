package org.example.condominio.util

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.math.abs
import kotlin.math.roundToLong

/*
 * Conversão entre o que a pessoa digita (DD/MM/AAAA, MM/AAAA, R$ com vírgula) e o texto que os
 * formulários guardam para o servidor. Enquanto a data está incompleta ou não existe, o texto guardado
 * são só os dígitos, que a validação do formulário recusa.
 */

private val DATA_GRAVADA = Regex("""(\d{4})-(\d{2})-(\d{2})(?:[T ](\d{2}):(\d{2}).*)?""")
private val COMPETENCIA_GRAVADA = Regex("""(\d{4})-(\d{2})""")

private fun tamanhoDaData(hora: Boolean) = if (hora) 12 else 8

/** Dígitos DDMMAAAA (ou DDMMAAAAHHMM) de um valor gravado, digitado ou colado. */
fun digitosDaData(valor: String, hora: Boolean): String {
    val gravada = DATA_GRAVADA.matchEntire(valor.trim()) ?: return valor.filter(Char::isDigit)
    val (ano, mes, dia, horas, minutos) = gravada.destructured
    return dia + mes + ano + if (hora) horas + minutos else ""
}

/** "AAAA-MM-DD" (ou "AAAA-MM-DD HH:mm") quando os dígitos formam uma data real; senão, os próprios dígitos. */
fun valorDaData(digitos: String, hora: Boolean): String {
    if (digitos.length != tamanhoDaData(hora)) return digitos
    val dia = digitos.substring(0, 2).toInt()
    val mes = digitos.substring(2, 4).toInt()
    val ano = digitos.substring(4, 8).toInt()
    if (ano !in 1900..2200) return digitos
    val data = runCatching { LocalDate(ano, mes, dia) }.getOrNull() ?: return digitos
    if (!hora) return data.toString()
    val horas = digitos.substring(8, 10).toInt()
    val minutos = digitos.substring(10, 12).toInt()
    val momento = runCatching { LocalDateTime(ano, mes, dia, horas, minutos) }.getOrNull() ?: return digitos
    return momento.paraTextoIso().take(16).replace('T', ' ')
}

/** Digitação completa que não corresponde a uma data ou horário existente. */
fun dataImpossivel(valor: String, hora: Boolean): Boolean =
    valor.length == tamanhoDaData(hora) && valor.all(Char::isDigit) && valorDaData(valor, hora) == valor

fun digitosDaCompetencia(valor: String): String {
    val gravada = COMPETENCIA_GRAVADA.matchEntire(valor.trim()) ?: return valor.filter(Char::isDigit)
    val (ano, mes) = gravada.destructured
    return mes + ano
}

fun valorDaCompetencia(digitos: String): String {
    if (digitos.length != 6 || digitos.take(2).toInt() !in 1..12) return digitos
    return digitos.drop(2) + "-" + digitos.take(2)
}

fun competenciaValida(valor: String): Boolean =
    COMPETENCIA_GRAVADA.matchEntire(valor)?.let { it.groupValues[2].toInt() in 1..12 } == true

private val QUANTIA = Regex("""\d{0,8}(,\d{0,2})?""")

/** Normaliza o que foi digitado ou colado num campo de dinheiro; nulo quando não é uma quantia. */
fun quantiaDigitada(texto: String): String? {
    var limpo = texto.replace("R$", "").filterNot(Char::isWhitespace)
    limpo = if (',' in limpo) limpo.replace(".", "") else {
        // Sem vírgula, um ponto seguido de até dois dígitos é decimal; os demais separam milhares.
        val ponto = limpo.lastIndexOf('.')
        if (ponto >= 0 && limpo.length - ponto - 1 <= 2) limpo.take(ponto).replace(".", "") + "," + limpo.drop(ponto + 1)
        else limpo.replace(".", "")
    }
    return limpo.takeIf { QUANTIA.matches(it) }
}

/** Valor numérico no formato do campo de dinheiro, por exemplo 150.5 vira "150,50". */
fun quantiaDoCampo(valor: Double): String {
    val centavos = (valor * 100).roundToLong()
    val absoluto = abs(centavos)
    return (if (centavos < 0) "-" else "") + "${absoluto / 100},${(absoluto % 100).toString().padStart(2, '0')}"
}

/* Exibição de documentos e telefones; um valor fora do tamanho esperado aparece como está. */

private fun pontuado(valor: String, formato: String): String {
    if (valor.length != formato.count { it == '#' } || !valor.all(Char::isDigit)) return valor
    var lidos = 0
    return formato.map { if (it == '#') valor[lidos++] else it }.joinToString("")
}

fun cpfFormatado(valor: String) = pontuado(valor, "###.###.###-##")
fun cnpjFormatado(valor: String) = pontuado(valor, "##.###.###/####-##")
fun cepFormatado(valor: String) = pontuado(valor, "#####-###")
fun telefoneFormatado(valor: String) =
    pontuado(valor, if (valor.length == 11) "(##) #####-####" else "(##) ####-####")

fun competenciaFormatada(valor: String): String =
    if (competenciaValida(valor)) valor.drop(5) + "/" + valor.take(4) else valor

fun cpfValido(digitos: String): Boolean {
    if (digitos.length != 11 || !digitos.all(Char::isDigit) || digitos.all { it == digitos[0] }) return false
    fun verificador(quantos: Int): Int {
        val soma = (0 until quantos).sumOf { (digitos[it] - '0') * (quantos + 1 - it) }
        return (soma * 10 % 11) % 10
    }
    return verificador(9) == digitos[9] - '0' && verificador(10) == digitos[10] - '0'
}

/**
 * Dígitos aceitos num campo de tamanho fixo. Digitar além do limite não tem efeito; um texto colado
 * maior que o limite é mantido para a validação apontar o erro, em vez de ser cortado em silêncio.
 */
fun digitosAceitos(texto: String, atual: String, maximo: Int): String? {
    val digitos = texto.filter(Char::isDigit)
    return when {
        digitos.length <= maximo || digitos.length < atual.length -> digitos
        digitos.length - atual.length > 1 -> digitos.take(maximo + 6)
        else -> null
    }
}

/** Telefone digitado ou colado; um número colado com +55 perde o código do país. */
fun telefoneAceito(texto: String, atual: String): String? {
    val digitos = texto.filter(Char::isDigit)
    if (texto.trim().startsWith("+55") && digitos.length in 12..13) return digitos.drop(2)
    return digitosAceitos(texto, atual, 11)
}

/** Nomes de pessoas: letras com acentos, espaços, hífen, apóstrofo e ponto. */
fun nomeDePessoaAceito(texto: String): String =
    texto.filter { it.isLetter() || it in " -'’." }

fun nomeDePessoaValido(nome: String): Boolean =
    nome.trim().length in 3..100 && nome.any(Char::isLetter) && nomeDePessoaAceito(nome) == nome
