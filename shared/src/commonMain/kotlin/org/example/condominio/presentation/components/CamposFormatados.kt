package org.example.condominio.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import org.example.condominio.util.*

/* Campos com formato próprio. O valor guardado pelo formulário não leva a pontuação exibida. */

private val MascaraCep = Mascara { "#####-###" }
private val MascaraCompetencia = Mascara { "##/####" }

/** Mostra "R$ " antes da quantia digitada. */
private val MascaraReais = VisualTransformation { texto ->
    val prefixo = if (texto.text.isEmpty()) "" else "R$ "
    TransformedText(AnnotatedString(prefixo + texto.text), object : OffsetMapping {
        override fun originalToTransformed(offset: Int) = offset + prefixo.length
        override fun transformedToOriginal(offset: Int) = (offset - prefixo.length).coerceIn(0, texto.text.length)
    })
}

@Composable
fun CampoCpf(rotulo: String, valor: String, alterar: (String) -> Unit, erro: String? = null) {
    CampoTexto(rotulo, valor, { digitosAceitos(it, valor, 11)?.let(alterar) }, "000.000.000-00",
        erro = erro, mascara = MascaraCpf.takeIf { valor.length <= 11 }, teclado = KeyboardType.Number)
}

@Composable
fun CampoCnpj(rotulo: String, valor: String, alterar: (String) -> Unit, erro: String? = null) {
    CampoTexto(rotulo, valor, { digitosAceitos(it, valor, 14)?.let(alterar) }, "00.000.000/0000-00",
        erro = erro, mascara = MascaraCnpj.takeIf { valor.length <= 14 }, teclado = KeyboardType.Number)
}

@Composable
fun CampoCep(rotulo: String, valor: String, alterar: (String) -> Unit, erro: String? = null) {
    CampoTexto(rotulo, valor, { digitosAceitos(it, valor, 8)?.let(alterar) }, "00000-000",
        erro = erro, mascara = MascaraCep.takeIf { valor.length <= 8 }, teclado = KeyboardType.Number)
}

@Composable
fun CampoTelefone(rotulo: String, valor: String, alterar: (String) -> Unit, erro: String? = null) {
    CampoTexto(rotulo, valor, { telefoneAceito(it, valor)?.let(alterar) }, "(11) 98888-7777",
        erro = erro, mascara = MascaraTelefone.takeIf { valor.length <= 11 }, teclado = KeyboardType.Phone)
}

/** Número inteiro sem sinal. */
@Composable
fun CampoNumero(rotulo: String, valor: String, alterar: (String) -> Unit, dica: String = "", digitos: Int = 6, erro: String? = null) {
    CampoTexto(rotulo, valor, { digitosAceitos(it, valor, digitos)?.let(alterar) }, dica,
        erro = erro, teclado = KeyboardType.Number)
}

@Composable
fun CampoDinheiro(rotulo: String, valor: String, alterar: (String) -> Unit, erro: String? = null) {
    CampoTexto(rotulo, valor, { quantiaDigitada(it)?.let(alterar) }, "R$ 0,00",
        erro = erro, mascara = MascaraReais, teclado = KeyboardType.Decimal)
}

/** Mês de referência, digitado como MM/AAAA e guardado como AAAA-MM. */
@Composable
fun CampoCompetencia(rotulo: String, valor: String, alterar: (String) -> Unit) {
    val digitos = digitosDaCompetencia(valor)
    CampoTexto(
        rotulo, digitos,
        { texto -> digitosAceitos(digitosDaCompetencia(texto), digitos, 6)?.let { alterar(valorDaCompetencia(it)) } },
        "MM/AAAA", erro = "Mês inexistente.".takeIf { digitos.length == 6 && !competenciaValida(valor) },
        mascara = MascaraCompetencia.takeIf { digitos.length <= 6 }, teclado = KeyboardType.Number
    )
}

@Composable
fun CampoNomeDePessoa(
    rotulo: String, valor: String, alterar: (String) -> Unit, dica: String = "Nome completo", erro: String? = null
) {
    CampoTexto(rotulo, valor, { alterar(nomeDePessoaAceito(it)) }, dica, erro = erro, limite = 100)
}

@Composable
fun CampoEmail(
    rotulo: String, valor: String, alterar: (String) -> Unit, erro: String? = null,
    aoConcluir: (() -> Unit)? = null, maximo: Int = 200
) {
    CampoTexto(rotulo, valor, { alterar(it.filterNot(Char::isWhitespace)) }, "nome@exemplo.com",
        erro = erro, aoConcluir = aoConcluir, teclado = KeyboardType.Email, limite = maximo)
}
