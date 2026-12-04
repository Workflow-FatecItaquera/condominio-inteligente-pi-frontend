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
import org.example.condominio.navigation.*
import org.example.condominio.navigation.PaginaLume.*
import org.example.condominio.presentation.components.*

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
            // Reservas, cobranças, pedidos e equipamentos têm rotas próprias, que devolvem a lista inteira.
            val listas = listOf<Pair<String, suspend () -> Int>>(
                "reservas" to { p.app.reservas.listar().size },
                "cobrancas" to { p.app.cobrancas.listar().size },
                "vinculos" to { p.get("/api/aprovacoes" + p.filtro()).objetos().size },
                "equipamentos" to { RepositorioRemotoDispositivo(p.app.api) { p.cond }.listar().size }
            ).map { (chave, ler) -> async { chave to runCatching { ler().toLong() }.getOrNull() } }
            (portal + listas).awaitAll().toMap()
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
        Triple("Membros ativos", "membros", "person" to Destino(LISTA, "membros")),
        Triple("Apartamentos", "apartamentos", "home" to Destino(LISTA, "apartamentos")),
        Triple("Áreas comuns", "areascomuns", "sun" to Destino(LISTA, "areascomuns")),
        Triple("Reservas registradas", "reservas", "cal" to Destino(LISTA, "reservas")),
        Triple("Ocorrências registradas", "ocorrencias", "flag" to Destino(LISTA, "ocorrencias")),
        Triple("Cobranças lançadas", "cobrancas", "wallet" to Destino(LISTA, "cobrancas")),
        Triple("Equipamentos associados", "equipamentos", "camera" to Destino(EQUIPAMENTOS))
    ).filter { (_, chave, _) -> chave == "equipamentos" || p.modulo(chave) != null }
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

    Secao("Como funciona")
    Painel(Modifier.fillMaxWidth()) {
        listOf(
            "1. Cadastre as unidades e as áreas comuns do condomínio.",
            "2. Moradores e porteiros encontram o condomínio e pedem ingresso; você decide em Aprovações.",
            "3. Aprovados, os moradores reservam áreas, relatam ocorrências e consultam as próprias cobranças.",
            "4. O Lume Access é opcional: sem equipamentos, a portaria registra tudo manualmente."
        ).forEach { Text(it, color = CorTexto, fontSize = 14.sp, lineHeight = 20.sp) }
    }
}
