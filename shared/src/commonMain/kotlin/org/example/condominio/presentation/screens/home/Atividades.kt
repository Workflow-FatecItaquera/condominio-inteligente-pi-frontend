package org.example.condominio.presentation.screens.home

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import org.example.condominio.domain.model.*
import org.example.condominio.navigation.*
import org.example.condominio.presentation.components.*
import org.example.condominio.presentation.config.*
import org.example.condominio.presentation.config.Servico.*
import org.example.condominio.util.dataHoraFormatada
import kotlinx.datetime.LocalDateTime

private data class Atividade(val quando: LocalDateTime, val titulo: String, val detalhe: String, val destino: Destino)

@Composable
fun AtividadesScreen(abrir: (Destino) -> Unit) {
    val cat = LocalCatalogo.current
    val fontes = listOf(ENCOMENDAS, OCORRENCIAS, VISITANTES).filter { it in cat.servicos }
    val atividades = fontes.flatMap { s -> cat[s].itens.flatMap { item ->
        val d = detalhe(s, item.id)
        when (item) {
            is Encomenda -> listOfNotNull(
                item.recebidaEm?.let { Atividade(it, "Encomenda recebida", item.descricao, d) },
                item.retiradaEm?.let { Atividade(it, "Encomenda retirada", item.descricao, d) })
            is Ocorrencia -> listOfNotNull(item.criadaEm?.let { Atividade(it, "Ocorrência registrada", item.descricao, d) })
            is Visitante -> listOfNotNull(item.ultimaVisita?.let { Atividade(it, "Visita registrada", item.nome, d) })
            else -> emptyList()
        }
    } }.sortedByDescending { it.quando }
    Pagina {
        Cabecalho("Notificações", "Movimentações registradas na portaria e no condomínio.", cat.papel.titulo)
        if (fontes.any { cat[it].carregando }) Text("Consultando atividades…", color = CorTextoSecundario)
        fontes.filter { cat[it].erro != null }.forEach { s ->
            Linha(s.titulo, cat[s].erro.orEmpty(), s.icone) { abrir(lista(s)) }
        }
        if (atividades.isEmpty() && fontes.all { !cat[it].carregando && cat[it].erro == null }) Text("Nenhuma atividade registrada.")
        atividades.forEach { a -> Linha(a.titulo, "${a.detalhe} · ${a.quando.dataHoraFormatada()}", a.destino.servico!!.icone) { abrir(a.destino) } }
    }
}
