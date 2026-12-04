package org.example.condominio.presentation.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.unit.sp
import org.example.condominio.presentation.config.LocalCatalogo
import org.example.condominio.presentation.config.Servico
import org.example.condominio.presentation.config.ficha

/**
 * Condomínio de um cadastro administrativo: é sempre o que está em uso na sessão.
 *
 * Substitui o seletor de condomínios nos formulários do síndico por dois motivos:
 * - o síndico só administra o condomínio em que tem vínculo, então escolher outro nunca daria certo;
 * - "Limpar Campos" apagava o condomínio e o formulário não conseguia mais gravar. Quando o valor
 *   fica em branco, o campo o preenche de novo com o condomínio em uso.
 *
 * O servidor continua decidindo o acesso: o valor enviado vem da rota/sessão e é conferido lá.
 */
@Composable
fun CampoCondominioEmUso(valor: String, alterar: (String) -> Unit) {
    val cat = LocalCatalogo.current
    val emUso = cat.app.sessao.condominio
    LaunchedEffect(valor, emUso) { if (valor.isBlank() && emUso != null) alterar(emUso.toString()) }
    val id = valor.toLongOrNull() ?: emUso
    val nome = cat.item(Servico.CONDOMINIOS, id)?.ficha()?.titulo
    RotuloDoCampo("Condomínio")
    Text(nome ?: id?.let { "Condomínio #$it" } ?: "Nenhum condomínio em uso", color = CorTexto)
    Text("O cadastro vale para o condomínio em uso.", color = CorTextoSecundario, fontSize = 12.sp)
}
