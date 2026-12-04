package org.example.condominio.presentation.portaria

import org.example.condominio.presentation.components.mao
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.condominio.portal.Situacao
import org.example.condominio.presentation.components.*

private const val LIMITE_NOME = 100

/**
 * Nome (editável quando [aoRenomear] != null), localização, situação e identificador do equipamento.
 * A edição só fecha quando o nome recebido passa a ser o digitado, ou seja, depois da gravação.
 */
@Composable
fun CabecalhoDispositivoPortaria(
    dispositivo: DispositivoPortaria,
    salvando: Boolean,
    erro: String?,
    aoRenomear: ((novoNome: String) -> Unit)?,
    modifier: Modifier = Modifier
) {
    var editando by remember(dispositivo.id) { mutableStateOf(false) }
    var rascunho by remember(dispositivo.id) { mutableStateOf(dispositivo.nome) }
    LaunchedEffect(dispositivo.nome) { if (editando && dispositivo.nome == rascunho.trim()) editando = false }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SelectionContainer(Modifier.weight(1f, fill = false)) {
                Text(dispositivo.deviceId, fontWeight = FontWeight.ExtraBold, color = CorTexto, fontSize = 20.sp, lineHeight = 25.sp)
            }
            Situacao(dispositivo.situacao.rotulo)
        }
        if (!editando) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(listOfNotNull(dispositivo.nome.takeIf { it != dispositivo.deviceId }, dispositivo.localizacaoExibida, dispositivo.produto).joinToString(" · "),
                    Modifier.weight(1f, fill = false), color = CorTextoSecundario, fontSize = 13.sp, lineHeight = 18.sp)
                if (aoRenomear != null) IconButton(onClick = { rascunho = dispositivo.nome; editando = true }, modifier = Modifier.mao()) {
                    Icon(icones.getValue("edit"), "Editar nome de ${dispositivo.nome}", tint = CorTerracota)
                }
            }
        } else {
            Painel(Modifier.fillMaxWidth()) {
                CampoTexto("Nome de exibição", rascunho, { rascunho = it.take(LIMITE_NOME) }, "Ex.: Portão de pedestres", habilitado = !salvando)
                Text("O identificador do equipamento não muda.", color = CorTextoSecundario, fontSize = 12.sp)
                erro?.let { Text(it, color = CorVermelho, fontSize = 13.sp) }
                val valido = rascunho.isNotBlank() && rascunho.trim() != dispositivo.nome
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BotaoPrimario(if (salvando) "Salvando…" else "Salvar nome", { aoRenomear?.invoke(rascunho.trim()) },
                        habilitado = valido && !salvando, modificador = Modifier.weight(1f))
                    BotaoSecundario("Cancelar", { editando = false }, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun DetalhesDispositivoPortaria(dispositivo: DispositivoPortaria, modifier: Modifier = Modifier) {
    val linhas = listOf(
        DetalheDispositivo("Ativação", dispositivo.situacao.rotulo),
        DetalheDispositivo("Localização", dispositivo.localizacaoExibida)
    ) + dispositivo.detalhes
    var aberto by rememberSaveable(dispositivo.id) { mutableStateOf(false) }
    Painel(modifier.fillMaxWidth()) {
        Secao("Informações técnicas do equipamento")
        if (aberto) SelectionContainer {
            Column {
                linhas.forEachIndexed { i, l ->
                    if (i > 0) Divisor()
                    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(l.rotulo, Modifier.weight(0.42f), color = CorTextoSecundario, fontSize = 13.sp)
                        Text(l.valor, Modifier.weight(0.58f), color = CorTexto, fontSize = 13.sp)
                    }
                }
            }
        }
        BotaoSecundario(if (aberto) "Ocultar dados técnicos" else "Mostrar dados técnicos", { aberto = !aberto }, Modifier.widthIn(max = 280.dp))
    }
}
