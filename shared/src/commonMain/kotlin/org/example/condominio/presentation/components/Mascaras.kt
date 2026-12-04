package org.example.condominio.presentation.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/** Exibe os dígitos no formato escolhido ('#' é um dígito). O valor do campo continua só com dígitos. */
class Mascara(private val formato: (Int) -> String) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digitos = text.text
        val saida = StringBuilder()
        val posicoes = IntArray(digitos.length)
        var lidos = 0
        for (simbolo in formato(digitos.length)) {
            if (lidos == digitos.length) break
            if (simbolo == '#') {
                posicoes[lidos] = saida.length
                saida.append(digitos[lidos])
                lidos++
            } else saida.append(simbolo)
        }
        while (lidos < digitos.length) {
            posicoes[lidos] = saida.length
            saida.append(digitos[lidos])
            lidos++
        }
        val mapa = object : OffsetMapping {
            override fun originalToTransformed(offset: Int) =
                if (offset >= posicoes.size) saida.length else posicoes[offset]
            override fun transformedToOriginal(offset: Int) = posicoes.count { it < offset }
        }
        return TransformedText(AnnotatedString(saida.toString()), mapa)
    }
}

val MascaraCpf = Mascara { "###.###.###-##" }
val MascaraCnpj = Mascara { "##.###.###/####-##" }
val MascaraTelefone = Mascara { if (it > 10) "(##) #####-####" else "(##) ####-####" }

/** Mantém só os dígitos, até o tamanho do documento ou telefone. */
fun apenasDigitos(texto: String, maximo: Int) = texto.filter(Char::isDigit).take(maximo)
