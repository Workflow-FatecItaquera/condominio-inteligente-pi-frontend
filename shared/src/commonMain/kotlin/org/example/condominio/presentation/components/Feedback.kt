package org.example.condominio.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Cada tipo tem ícone próprio: a diferença não depende só da cor. */
enum class TipoAviso(val icone: String, val cor: Color, val fundo: Color) {
    INFORMACAO("bell", CorTexto, CorAreia),
    CONFIRMACAO("check", CorTexto, CorAreia),
    PORTAO("gate", CorTerracota, CorAreia),
    ATENCAO("alert", CorVermelho, CorErroSuave),
    ERRO("alert", CorVermelho, CorErroSuave),
    ACESSO("lock", CorVermelho, CorErroSuave)
}

internal fun tipoDoAviso(titulo: String, mensagem: String): TipoAviso {
    val texto = "$titulo $mensagem".lowercase()
    return when {
        titulo.endsWith("enviada!") -> TipoAviso.CONFIRMACAO
        listOf("sessão expir", "sem permissão", "não tem permissão", "acesso negado").any { it in texto } -> TipoAviso.ACESSO
        titulo.startsWith("Não foi") || listOf("falha", "sem conexão", "não foi possível conectar").any { it in texto } -> TipoAviso.ERRO
        else -> TipoAviso.INFORMACAO
    }
}

@Composable
private fun Selo(tipo: TipoAviso, tamanho: Int = 52) {
    Box(Modifier.size(tamanho.dp).background(tipo.fundo, CircleShape), contentAlignment = Alignment.Center) {
        Icone(tipo.icone, tipo.cor, Modifier.size((tamanho / 2).dp))
    }
}

/** Base dos avisos e confirmações do Lume. */
@Composable
fun DialogoLume(
    titulo: String,
    mensagem: String,
    tipo: TipoAviso,
    aoFechar: () -> Unit,
    confirmar: @Composable () -> Unit,
    cancelar: (@Composable () -> Unit)? = null
) {
    AlertDialog(
        onDismissRequest = aoFechar,
        icon = { Selo(tipo) },
        title = { Text(titulo, Modifier.fillMaxWidth(), color = CorTexto, fontSize = 20.sp, lineHeight = 25.sp, textAlign = TextAlign.Center) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(mensagem, Modifier.fillMaxWidth(), color = CorTextoSecundario, fontSize = 15.sp, lineHeight = 21.sp, textAlign = TextAlign.Center)
            }
        },
        containerColor = CorFundo,
        confirmButton = confirmar,
        dismissButton = cancelar
    )
}

/** Mensagem dentro da página, sem interromper o que a pessoa está fazendo. */
@Composable
fun Aviso(texto: String, tipo: TipoAviso = TipoAviso.INFORMACAO, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().clip(FormaCampo).background(if (tipo.fundo == CorAreia) CorAreiaClara else tipo.fundo)
            .border(1.dp, CorBorda, FormaCampo).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icone(tipo.icone, tipo.cor, Modifier.size(19.dp))
        Text(texto, color = CorTexto, fontSize = 14.sp, lineHeight = 19.sp)
    }
}

/** Estado sem registros ou indisponível: explica a situação e, quando couber, oferece o próximo passo. */
@Composable
fun EstadoVazio(
    titulo: String,
    texto: String,
    expressao: Expressao = Expressao.DUVIDA,
    acaoTexto: String? = null,
    acao: (() -> Unit)? = null
) {
    Column(
        Modifier.fillMaxWidth().clip(FormaCartao).background(CorAreiaSuave).border(1.dp, CorBorda, FormaCartao).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        MascoteLume(expressao, Modifier.size(70.dp, 94.dp), animado = false)
        Text(titulo, color = CorTexto, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(texto, color = CorTextoSecundario, fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center)
        if (acaoTexto != null && acao != null) BotaoPrimario(acaoTexto, acao, modificador = Modifier.widthIn(max = 300.dp))
    }
}

@Composable
fun Carregamento(texto: String = "Carregando…") {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(texto, color = CorTextoSecundario, fontSize = 13.sp)
        LinearProgressIndicator(Modifier.fillMaxWidth(), color = CorTerracota, trackColor = CorAreia)
    }
}

/** Confirmação discreta de uma ação concluída. */
@Composable
fun SnackbarLume(dados: SnackbarData) {
    Snackbar(Modifier.padding(16.dp).widthIn(max = 520.dp), shape = FormaCartao, containerColor = CorTexto, contentColor = CorFundo) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icone("check", CorAreia, Modifier.size(19.dp))
            Text(dados.visuals.message, fontSize = 14.sp)
        }
    }
}
