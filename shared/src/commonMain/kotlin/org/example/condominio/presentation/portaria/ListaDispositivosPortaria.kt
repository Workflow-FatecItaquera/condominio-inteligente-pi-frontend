package org.example.condominio.presentation.portaria

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.condominio.portal.Situacao
import org.example.condominio.presentation.components.*

internal const val SEM_EQUIPAMENTOS =
    "Este condomínio não tem equipamentos vinculados. O controle de visitantes continua disponível."

/** Equipamentos do condomínio. O deviceId é o identificador; o nome é apenas um apelido. */
@Composable
fun ListaDispositivosPortaria(
    dispositivos: Carga<List<DispositivoPortaria>>,
    aoAbrir: (Long) -> Unit,
    aoTentarNovamente: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ConteudoCarga(dispositivos, aoTentarNovamente) { lista ->
            var busca by rememberSaveable { mutableStateOf("") }
            if (lista.size > 4) CampoTexto("Localizar equipamento", busca, { busca = it }, "Identificador, nome ou local")
            val filtrados = lista.filter { d ->
                busca.isBlank() || listOf(d.nome, d.localizacao.orEmpty(), d.deviceId).any { it.contains(busca, ignoreCase = true) }
            }
            when {
                lista.isEmpty() -> EstadoVazio(SEM_EQUIPAMENTOS)
                filtrados.isEmpty() -> EstadoVazio("Nenhum equipamento corresponde à busca.")
                else -> Grade(filtrados, 340) { CartaoDispositivo(it) { aoAbrir(it.id) } }
            }
        }
    }
}

@Composable
private fun CartaoDispositivo(d: DispositivoPortaria, abrir: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().superficieClicavel(FormaCartao, CorCampo, acao = abrir).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icone("camera", CorTerracota, Modifier.size(24.dp))
            Text(d.deviceId, Modifier.weight(1f), fontWeight = FontWeight.ExtraBold, color = CorTexto, fontSize = 17.sp, lineHeight = 22.sp)
            Situacao(d.situacao.rotulo)
        }
        Text(listOfNotNull(d.nome.takeIf { it != d.deviceId }, d.localizacaoExibida).joinToString(" · "), color = CorTextoSecundario, fontSize = 13.sp)
        Text("Tipo: " + (d.produto ?: "não informado"), color = CorTextoSecundario, fontSize = 13.sp)
        val movimento = d.ultimaMovimentacao
        if (movimento == null) Text("Nenhuma movimentação recebida", color = CorTexto, fontSize = 14.sp)
        else Column {
            Text(movimento.tipo, color = CorTexto, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text("Recebida em ${movimento.recebidaEm.comSegundos()}", color = CorTexto, fontSize = 13.sp)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Ver controle de acesso", Modifier.weight(1f), color = CorTerracota, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Icone("arrow", CorTerracota, Modifier.size(16.dp))
        }
    }
}
