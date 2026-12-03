package org.example.condominio.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/** Botões comuns aos formulários de CRUD: Gravar, Limpar Campos e voltar à listagem. */
@Composable
fun AcoesDoFormulario(
    carregando: Boolean,
    aoGravar: () -> Unit,
    aoLimpar: () -> Unit,
    aoVoltar: () -> Unit,
    textoGravar: String = "Gravar"
) {
    var confirmarSaida by remember { mutableStateOf(false) }
    val gravar = if (carregando) "Gravando…" else textoGravar
    // Em formulários largos os dois botões ficam lado a lado; no celular, empilhados.
    BoxWithConstraints(Modifier.fillMaxWidth().padding(top = 6.dp)) {
        if (maxWidth >= 480.dp) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BotaoPrimario(gravar, aoGravar, !carregando, Modifier.weight(1f))
            BotaoSecundario("Limpar Campos", aoLimpar, Modifier.weight(1f))
        } else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BotaoPrimario(gravar, aoGravar, !carregando)
            BotaoSecundario("Limpar Campos", aoLimpar)
        }
    }
    TextButton(onClick = { confirmarSaida = true }, modifier = Modifier.mao()) { Text("← Voltar à listagem", color = CorTextoSecundario) }
    if (confirmarSaida) ConfirmarDialogo(
        titulo = "Descartar preenchimento?",
        mensagem = "Os campos preenchidos nesta tela serão descartados.",
        aoCancelar = { confirmarSaida = false },
        aoConfirmar = { confirmarSaida = false; aoVoltar() },
        textoConfirmar = "Descartar",
        perigo = true
    )
}
