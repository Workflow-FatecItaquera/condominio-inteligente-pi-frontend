package org.example.condominio.portal

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.domain.model.*
import org.example.condominio.navigation.Destino
import org.example.condominio.navigation.PaginaLume
import org.example.condominio.presentation.components.*
import org.example.condominio.util.dataFormatada
import org.example.condominio.util.dataHoraFormatada
import org.example.condominio.util.instanteFormatado
import org.example.condominio.util.moeda

private const val LIMITE = 3

private data class ResumoDoMorador(
    val visitas: Result<List<Visita>>,
    val reservas: Result<List<Reserva>>,
    val areas: Map<Long?, String>,
    val cobrancas: Result<List<Cobranca>>
)

private suspend fun <T> tentar(ler: suspend () -> T): Result<T> = try {
    Result.success(ler())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(e)
}

/**
 * Resumo do morador na tela inicial: próximas visitas, próximas reservas e cobranças em aberto.
 * Encomendas e ocorrências aparecem nos indicadores logo abaixo.
 */
@OptIn(kotlin.time.ExperimentalTime::class)
@Composable
fun PainelMorador(ir: (Destino) -> Unit) {
    val p = LocalPortal.current
    val app = p.app
    val condominio = app.sessao.condominio ?: return
    var resumo by remember(condominio) { mutableStateOf<ResumoDoMorador?>(null) }

    LaunchedEffect(condominio, p.versao) {
        resumo = coroutineScope {
            val visitas = async { tentar { app.visitas.listar() } }
            val reservas = async { tentar { app.reservas.listar() } }
            val areas = async { tentar { app.areasComuns.listar() } }
            val cobrancas = async {
                tentar {
                    val pagas = app.pagamentos.listar().groupBy { it.cobrancaId }
                        .mapValues { (_, itens) -> itens.sumOf { it.valor } }
                    app.cobrancas.listar().filter { it.valor - (pagas[it.id] ?: 0.0) > 0.004 }
                }
            }
            ResumoDoMorador(
                visitas.await(), reservas.await(),
                areas.await().getOrDefault(emptyList()).associate { it.id to it.nome }, cobrancas.await()
            )
        }
    }

    val agora = kotlin.time.Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    val dados = resumo
    Grade(listOf("visitas", "reservas", "cobrancas").filter { p.modulo(it) != null }, 300) { bloco ->
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            when (bloco) {
                "visitas" -> Bloco(
                    "Próximas visitas", dados?.visitas?.map { lista ->
                        lista.filter { it.status in STATUS_DE_VISITA_EM_ABERTO }.sortedBy { it.inicioPrevisto }
                    }, "Nenhuma visita agendada."
                ) { v ->
                    Linha(v.nome.ifBlank { v.visitante.nome }, "${v.inicioPrevisto.instanteFormatado()}, ${statusDaVisita(v.status)}", "pass") {
                        ir(Destino(PaginaLume.DETALHE, "visitas", v.id))
                    }
                }
                "reservas" -> Bloco(
                    "Próximas reservas", dados?.reservas?.map { lista ->
                        lista.filter { r -> r.fim?.let { it >= agora } == true }.sortedBy { it.inicio }
                    }, "Nenhuma reserva futura."
                ) { r ->
                    Linha(dados?.areas?.get(r.areaComumId) ?: "Área comum", r.inicio.dataHoraFormatada(), "cal") {
                        ir(Destino(PaginaLume.DETALHE, "reservas", r.id))
                    }
                }
                else -> Bloco(
                    "Cobranças em aberto", dados?.cobrancas?.map { lista -> lista.sortedBy { it.vencimento } },
                    "Nenhuma cobrança em aberto."
                ) { c ->
                    val vencida = c.vencimento?.let { it < agora.date } == true
                    Linha(c.descricao, "${c.valor.moeda()}, ${if (vencida) "venceu" else "vence"} em ${c.vencimento.dataFormatada()}", "wallet") {
                        ir(Destino(PaginaLume.DETALHE, "cobrancas", c.id))
                    }
                }
            }
        }
    }
}

@Composable
private fun <T> Bloco(titulo: String, leitura: Result<List<T>>?, vazio: String, item: @Composable (T) -> Unit) {
    Secao(titulo)
    val falha = leitura?.exceptionOrNull()
    val itens = leitura?.getOrNull()
    when {
        leitura == null -> Text("Carregando…", color = CorTextoSecundario, fontSize = 13.sp)
        falha != null -> Text("Não foi possível carregar: ${(falha as Exception).mensagemAmigavel()}", color = CorVermelho, fontSize = 13.sp)
        itens.isNullOrEmpty() -> Text(vazio, color = CorTextoSecundario, fontSize = 13.sp, modifier = Modifier.padding(vertical = 4.dp))
        else -> {
            itens.take(LIMITE).forEach { item(it) }
            if (itens.size > LIMITE) Text("Mais ${itens.size - LIMITE} na lista completa.", color = CorTextoSecundario, fontSize = 13.sp)
        }
    }
}
