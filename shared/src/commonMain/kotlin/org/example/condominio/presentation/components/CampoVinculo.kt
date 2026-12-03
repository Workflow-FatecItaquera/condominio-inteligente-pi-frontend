package org.example.condominio.presentation.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.unit.sp
import org.example.condominio.presentation.config.*

@Composable
fun CampoVinculo(rotulo: String, s: Servico, valor: String, alterar: (String) -> Unit) {
    val cat = LocalCatalogo.current
    if (s == Servico.USUARIOS && s !in cat.servicos) {
        // Quem não consulta usuários só registra em seu próprio nome.
        LaunchedEffect(valor) { if (valor.isBlank()) cat.euId?.let { alterar(it.toString()) } }
        Text("$rotulo: em seu nome", color = CorTextoSecundario)
        return
    }
    if (s !in cat.servicos) {
        CampoTexto(rotulo, valor, { alterar(it.filter(Char::isDigit)) }, "Número do registro")
        Text("Informe o número do registro.", color = CorTextoSecundario, fontSize = 12.sp)
        return
    }
    val dados = cat[s]
    val opcoes = dados.itens.map { it.id.toString() to "${it.ficha().titulo} · #${it.id}" }
    CampoSelecao(rotulo, valor, opcoes, alterar, if (dados.carregando) "Carregando…" else "Selecione")
    if (dados.erro != null) Text(dados.erro, color = CorVermelho)
    else if (!dados.carregando && opcoes.isEmpty()) Text("Nenhum registro disponível em ${s.titulo.lowercase()}.", color = CorTextoSecundario)
}
