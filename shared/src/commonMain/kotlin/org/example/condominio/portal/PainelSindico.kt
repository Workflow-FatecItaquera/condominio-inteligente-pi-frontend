package org.example.condominio.portal

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.json.*
import org.example.condominio.data.repository.RepositorioRemotoDispositivo
import org.example.condominio.data.session.Papel
import org.example.condominio.navigation.*
import org.example.condominio.navigation.PaginaLume.*
import org.example.condominio.presentation.components.*

private val modulosDoCartao = mapOf("moradores" to "membros", "porteiros" to "membros")

/** Papéis de cada membro ativo do condomínio em uso; o servidor entrega no máximo 100 por página. */
private suspend fun papeisDosMembros(p: Portal): List<List<String>> {
    val papeis = mutableListOf<List<String>>()
    var pagina = 0
    do {
        val corpo = p.get(rota("membros") + "?pagina=$pagina&tamanho=100&q=&status=Ativo" + p.filtro("&")).jsonObject
        val itens = corpo.lista("content")
        papeis += itens.map { membro -> membro.texto("papeis").split(",").map { it.trim() } }
        pagina++
    } while (itens.isNotEmpty() && papeis.size < (corpo.texto("total").toIntOrNull() ?: 0))
    return papeis
}

/**
 * Painel do síndico. Os números vêm do servidor (total de cada cadastro no condomínio em uso);
 * quando um deles não pode ser lido, aparece "—", nunca um valor inventado.
 */
@Composable
fun PainelSindico(ir: (Destino) -> Unit) {
    val p = LocalPortal.current
    // Vazio enquanto carrega; depois, um total por cadastro (nulo quando a leitura falhou).
    var totais by remember(p.cond, p.versao) { mutableStateOf<Map<String, Long?>>(emptyMap()) }
    LaunchedEffect(p.cond, p.versao) {
        val estados = mapOf("membros" to "Ativo")
        val recursos = listOf("membros", "apartamentos", "areascomuns", "ocorrencias").filter { p.modulo(it) != null }
        totais = coroutineScope {
            val portal = recursos.map { r ->
                async {
                    r to runCatching {
                        p.get(rota(r) + "?pagina=0&tamanho=1&q=&status=${estados[r].orEmpty()}" + p.filtro("&"))
                            .jsonObject.texto("total").toLongOrNull()
                    }.getOrNull()
                }
            }
            // Reservas, cobranças, despesas, pedidos e equipamentos têm rotas próprias, que devolvem a lista inteira.
            val listas = listOf<Pair<String, suspend () -> Int>>(
                "reservas" to { p.app.reservas.listar().size },
                "cobrancas" to { p.app.cobrancas.listar().size },
                "despesas" to { p.app.despesas.listar().size },
                "vinculos" to { p.get("/api/aprovacoes" + p.filtro()).objetos().size },
                "equipamentos" to { RepositorioRemotoDispositivo(p.app.api) { p.cond }.listar().size }
            ).map { (chave, ler) -> async { chave to runCatching { ler().toLong() }.getOrNull() } }
            val pessoas = async { runCatching { papeisDosMembros(p) }.getOrNull() }
            val porPerfil = pessoas.await().let { papeis ->
                listOf(
                    "moradores" to papeis?.count { Papel.MORADOR.name in it }?.toLong(),
                    "porteiros" to papeis?.count { Papel.PORTARIA.name in it }?.toLong()
                )
            }
            (portal + listas).awaitAll().toMap() + porPerfil
        }
    }
    val carregado = totais.isNotEmpty()
    fun valor(chave: String) = if (!carregado) "…" else totais[chave]?.toString() ?: "—"

    val pendentes = totais["vinculos"]
    Destaque(
        when {
            pendentes == null -> "Solicitações de ingresso"
            pendentes == 0L -> "Nenhum pedido pendente"
            pendentes == 1L -> "1 pedido aguardando você"
            else -> "$pendentes pedidos aguardando você"
        },
        "Abrir aprovações", "Solicitações de ingresso"
    ) { ir(Destino(APROVACOES)) }

    Secao("O condomínio em números")
    val cartoes = listOf(
        Triple("Moradores", "moradores", "person" to Destino(LISTA, "membros")),
        Triple("Porteiros", "porteiros", "gate" to Destino(LISTA, "membros")),
        Triple("Apartamentos", "apartamentos", "home" to Destino(LISTA, "apartamentos")),
        Triple("Áreas comuns", "areascomuns", "sun" to Destino(LISTA, "areascomuns")),
        Triple("Reservas registradas", "reservas", "cal" to Destino(LISTA, "reservas")),
        Triple("Ocorrências registradas", "ocorrencias", "flag" to Destino(LISTA, "ocorrencias")),
        Triple("Cobranças lançadas", "cobrancas", "wallet" to Destino(LISTA, "cobrancas")),
        Triple("Despesas lançadas", "despesas", "chart" to Destino(LISTA, "despesas")),
        Triple("Equipamentos associados", "equipamentos", "camera" to Destino(EQUIPAMENTOS))
    ).filter { (_, chave, _) -> p.modulo(modulosDoCartao[chave] ?: chave) != null || chave == "equipamentos" }
    Grade(cartoes, 200) { (rotulo, chave, destino) ->
        Indicador(valor(chave), rotulo, destino.first) { ir(destino.second) }
    }

    // Só aparece o que o servidor confirmou estar vazio.
    val passos = listOfNotNull(
        Triple("Cadastre as unidades", "Moradores escolhem a unidade ao pedir ingresso", "home" to Destino(FORMULARIO, "apartamentos"))
            .takeIf { totais["apartamentos"] == 0L },
        Triple("Cadastre as áreas comuns", "Elas ficam disponíveis para reservas", "sun" to Destino(FORMULARIO, "areascomuns"))
            .takeIf { totais["areascomuns"] == 0L },
        Triple("Traga moradores e porteiros", "Aprove pedidos ou cadastre as pessoas diretamente", "person" to Destino(APROVACOES))
            .takeIf { (totais["membros"] ?: Long.MAX_VALUE) <= 1L },
        Triple("Associe um equipamento (opcional)", "A portaria manual funciona sem equipamentos", "camera" to Destino(EQUIPAMENTOS))
            .takeIf { totais["equipamentos"] == 0L }
    )
    if (passos.isNotEmpty()) {
        Secao("Primeiros passos")
        passos.forEach { (titulo, detalhe, destino) -> Linha(titulo, detalhe, destino.first) { ir(destino.second) } }
    }
}
