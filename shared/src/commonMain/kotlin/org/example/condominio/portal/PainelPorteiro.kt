package org.example.condominio.portal

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.coroutines.cancellation.CancellationException
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.data.repository.RepositorioRemotoDispositivo
import org.example.condominio.data.repository.RepositorioRemotoVisita
import org.example.condominio.navigation.Destino
import org.example.condominio.navigation.PaginaLume
import org.example.condominio.presentation.components.*
import org.example.condominio.presentation.portaria.DispositivoPortaria
import org.example.condominio.presentation.portaria.VisitanteEsperado
import org.example.condominio.presentation.portaria.comSegundos
import org.example.condominio.presentation.portaria.paraPortaria

/**
 * Resumo do porteiro na tela inicial: visitantes esperados e presentes, equipamentos e últimas
 * movimentações. Encomendas e ocorrências aparecem nos indicadores já existentes logo abaixo.
 * Só consulta o servidor (leitura); a operação continua na central de portaria.
 */
@Composable
fun PainelPorteiro(ir: (Destino) -> Unit) {
    val portal = LocalPortal.current
    val app = portal.app
    val condominio = app.sessao.condominio ?: return
    var visitantes by remember(condominio) { mutableStateOf<List<VisitanteEsperado>?>(null) }
    var equipamentos by remember(condominio) { mutableStateOf<List<DispositivoPortaria>?>(null) }
    var falha by remember(condominio) { mutableStateOf<String?>(null) }

    LaunchedEffect(condominio, portal.versao) {
        falha = null
        try {
            visitantes = RepositorioRemotoVisita(app.api) { condominio }.esperadas("").map { it.paraPortaria() }
        } catch (e: CancellationException) { throw e } catch (e: Exception) { falha = e.mensagemAmigavel() }
        try {
            equipamentos = RepositorioRemotoDispositivo(app.api) { condominio }.listar().map { it.paraPortaria() }
        } catch (e: CancellationException) { throw e } catch (e: Exception) { falha = e.mensagemAmigavel() }
    }

    Painel(Modifier.fillMaxWidth()) {
        Secao("Como funciona")
        Text(
            "1. Veja quem chegou na central. 2. Compare a foto do visitante esperado com a imagem de demonstração da câmera. " +
                "3. Autorize ou recuse. 4. Se autorizou, peça a abertura do LED, se houver equipamento. 5. Registre a entrada e, depois, a saída. " +
                "Sem equipamento, a portaria funciona do mesmo jeito, só pelas visitas.",
            color = CorTextoSecundario, fontSize = 13.sp, lineHeight = 18.sp
        )
    }
    falha?.let { Text("Parte do resumo não pôde ser carregada: $it", color = CorVermelho, fontSize = 13.sp) }
    val esperados = visitantes?.count { it.status == "AUTORIZADA" }
    val presentes = visitantes?.count { it.status == "ENTRADA_REGISTRADA" }
    Secao("Agora na portaria")
    Grade(
        listOf(
            Triple(esperados?.toString() ?: "—", "Visitantes esperados", "pass"),
            Triple(presentes?.toString() ?: "—", "Visitantes presentes", "person"),
            Triple(equipamentos?.size?.toString() ?: "—", "Equipamentos", "camera")
        ), 200
    ) { (valor, rotulo, icone) -> Indicador(valor, rotulo, icone) { ir(Destino(PaginaLume.CENTRAL_PORTARIA)) } }

    val ultimas = equipamentos.orEmpty().filter { it.ultimaMovimentacao != null }
        .sortedByDescending { it.ultimaMovimentacao?.recebidaEm }.take(3)
    Secao("Últimas movimentações")
    when {
        equipamentos == null -> Text("Carregando…", color = CorTextoSecundario, fontSize = 13.sp)
        equipamentos!!.isEmpty() -> Text(
            "Nenhum equipamento associado a este condomínio. A portaria manual continua disponível.",
            color = CorTextoSecundario, fontSize = 13.sp
        )
        ultimas.isEmpty() -> Text("Nenhuma movimentação recebida ainda.", color = CorTextoSecundario, fontSize = 13.sp)
        else -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ultimas.forEach { d ->
                Linha(d.nome, "Última movimentação recebida em ${d.ultimaMovimentacao?.recebidaEm.comSegundos()}", "gate") {
                    ir(Destino(PaginaLume.CENTRAL_PORTARIA))
                }
            }
        }
    }
}
