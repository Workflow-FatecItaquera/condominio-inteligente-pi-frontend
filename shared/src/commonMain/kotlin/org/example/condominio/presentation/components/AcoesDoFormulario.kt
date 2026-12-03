package org.example.condominio.presentation.components

import androidx.compose.ui.Modifier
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
    BotaoPrimario(if (carregando) "Gravando…" else textoGravar, aoGravar, !carregando)
    BotaoSecundario("Limpar Campos", aoLimpar)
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
