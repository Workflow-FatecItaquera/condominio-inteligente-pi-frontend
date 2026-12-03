package org.example.condominio.presentation.screens.home

import org.example.condominio.presentation.components.mao
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlinx.coroutines.launch
import org.example.condominio.data.session.Papel.*
import org.example.condominio.domain.model.*
import org.example.condominio.navigation.*
import org.example.condominio.navigation.PaginaLume.*
import org.example.condominio.presentation.components.*
import org.example.condominio.presentation.config.*
import org.example.condominio.presentation.config.Servico.*
import org.example.condominio.util.*

@Composable
fun HomeScreen(abrir: (Destino) -> Unit) {
    val cat = LocalCatalogo.current
    val papel = cat.papel
    val conta = cat.app.sessao.conta ?: return
    val nome = cat.eu?.nome ?: conta.nome
    val hero = when (papel) {
        MORADOR -> Triple("Espaços de convivência", "Reserve um espaço", AREAS)
        PORTARIA -> Triple("Controle de acesso", "Visitantes esperados", VISITANTES)
        SINDICO -> Triple("Gestão local", "Agenda de reservas", RESERVAS)
        ADMIN -> Triple("Administração geral", "Condomínios cadastrados", CONDOMINIOS)
    }
    val metricas = when (papel) {
        MORADOR -> emptyList()
        PORTARIA -> listOf(VISITANTES to "Visitas autorizadas", ENCOMENDAS to "Encomendas na portaria")
        SINDICO -> listOf(RESERVAS to "Reservas cadastradas", OCORRENCIAS to "Ocorrências abertas")
        ADMIN -> listOf(CONDOMINIOS to "Condomínios", USUARIOS to "Contas cadastradas", APARTAMENTOS to "Unidades", AREAS to "Áreas comuns")
    }
    val destaques = when (papel) {
        MORADOR -> listOf(ENCOMENDAS, RESERVAS)
        PORTARIA -> listOf(VISITANTES, ENCOMENDAS)
        SINDICO -> listOf(RESERVAS, OCORRENCIAS)
        ADMIN -> listOf(CONDOMINIOS, USUARIOS)
    }
    Pagina {
        Cabecalho(if (papel == ADMIN) "Administração geral" else nome?.let { "Olá, ${it.substringBefore(' ')}." } ?: "Olá!",
            when (papel) {
                MORADOR -> "Acompanhe a rotina do condomínio."
                PORTARIA -> "Acompanhe o movimento da portaria."
                else -> "Acompanhe a gestão do condomínio."
            }, "${papel.titulo}  /  Início")
        Destaque(hero.first, hero.second, "Consultar ${hero.third.titulo.lowercase()}", { abrir(lista(hero.third)) })
        if (metricas.isNotEmpty()) Grade(metricas) { (s, rotulo) ->
            val dados = cat[s]
            val n = when {
                dados.erro != null -> "Indisponível"
                dados.carregando -> "…"
                else -> dados.itens.count {
                    when (it) {
                        is Visitante -> it.situacao == "Autorizado"
                        is Encomenda -> it.retiradaEm == null && !it.status.equals("Retirada", true)
                        is Ocorrencia -> !it.status.equals("Resolvida", true)
                        else -> true
                    }
                }.toString()
            }
            Atalho(n, s.icone, { abrir(lista(s)) }, rotulo)
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Secao("Acesso rápido")
            TextButton(onClick = { abrir(Destino(SERVICOS)) }, modifier = Modifier.mao()) { Text("Ver todos") }
        }
        if (papel == ADMIN || papel == SINDICO) {
            val cobrancas = cat[COBRANCAS]
            val pagamentos = cat[PAGAMENTOS]
            val recebidos = pagamentos.itens.filterIsInstance<Pagamento>().groupBy { it.cobrancaId }
            val saldo = cobrancas.itens.filterIsInstance<Cobranca>().sumOf { c ->
                (c.valor - recebidos[c.id].orEmpty().sumOf { it.valor }).coerceAtLeast(0.0)
            }
            val resumo = when {
                cobrancas.erro != null || pagamentos.erro != null -> "Consultar lançamentos"
                cobrancas.carregando || pagamentos.carregando -> "Carregando…"
                else -> saldo.moeda()
            }
            Linha("Saldo a receber", resumo, "chart") { abrir(Destino(FINANCAS)) }
        }
        Grade(papel.atalhos()) { s -> Atalho(s.titulo, s.icone, { abrir(lista(s)) }) }
        Secao("Em destaque")
        destaques.forEach { s ->
            val item = cat[s].itens.maxByOrNull { it.id ?: 0 }
            if (item != null) Linha(item.ficha().titulo, "${s.titulo} · ${item.ficha().grupo}", s.icone) { abrir(detalhe(s, item.id)) }
            else Linha(s.titulo, when { cat[s].erro != null -> "Consultar serviço"; cat[s].carregando -> "Carregando…"; else -> "Nenhum registro" }, s.icone) { abrir(lista(s)) }
        }
    }
}

@Composable
fun CentralServicos(abrir: (Destino) -> Unit) {
    val cat = LocalCatalogo.current
    val grupos = listOf("Convivência" to listOf(AREAS, RESERVAS, OCORRENCIAS), "Portaria" to listOf(VISITANTES, ENCOMENDAS),
        "Financeiro" to listOf(COBRANCAS, PAGAMENTOS, DESPESAS), "Cadastros" to listOf(CONDOMINIOS, APARTAMENTOS, USUARIOS))
    Pagina {
        Cabecalho("Central de serviços", "Escolha o que deseja fazer.", cat.papel.titulo)
        grupos.forEach { (titulo, servicos) ->
            val visiveis = servicos.filter { it in cat.servicos }
            if (visiveis.isNotEmpty()) {
                Secao(titulo)
                Grade(visiveis) { s -> Atalho(s.titulo, s.icone, { abrir(lista(s)) }) }
            }
        }
        if (COBRANCAS in cat.servicos) Linha("Resumo financeiro", "Valores por competência e lançamentos", "chart") { abrir(Destino(FINANCAS)) }
    }
}

@Composable
fun PerfilScreen(abrir: (Destino) -> Unit) {
    val cat = LocalCatalogo.current
    val sessao = cat.app.sessao
    val conta = sessao.conta ?: return
    Pagina {
        Cabecalho("Meu perfil", categoria = "Conta")
        Painel(Modifier.fillMaxWidth()) {
            Icone("person")
            Secao(cat.eu?.nome ?: conta.nome ?: conta.email)
            Text(conta.email, color = CorTextoSecundario)
            Text(cat.papel.titulo, color = CorTerracota, fontWeight = FontWeight.Bold)
            cat.eu?.let { u ->
                Text("Telefone · ${u.telefone.textoOuTraco()}", color = CorTexto)
                if (USUARIOS.acesso(cat.papel).editar) BotaoSecundario("Editar dados de contato", { abrir(formulario(USUARIOS, u.id)) })
            }
        }
        if (conta.papeis.size > 1) CampoSelecao("Perfil em uso", cat.papel.name, conta.papeis.map { it.name to it.titulo }, { nome ->
            conta.papeis.find { it.name == nome }?.let(sessao::selecionar)
        })
        BotaoSecundario("Sair da conta", sessao::encerrar)
    }
}

@Composable
fun FinanceiroScreen(abrir: (Destino) -> Unit) {
    val cat = LocalCatalogo.current
    val escopo = rememberCoroutineScope()
    val fontes = listOf(COBRANCAS, PAGAMENTOS, DESPESAS).filter { it in cat.servicos }
    var unidade by remember { mutableStateOf("") }
    val cobrancas = cat[COBRANCAS].itens.filterIsInstance<Cobranca>().filter { unidade.isBlank() || it.apartamentoId.toString() == unidade }
    Pagina {
        Cabecalho("Resumo financeiro", "Valores dos registros disponíveis para consulta.", cat.papel.titulo)
        CampoSelecao("Apartamento", unidade, listOf("" to "Todos os apartamentos") + cat[APARTAMENTOS].itens.map { it.id.toString() to it.ficha().titulo }, { unidade = it })
        fontes.filter { it != DESPESAS || unidade.isBlank() }.forEach { s ->
            val dados = cat[s]
            if (dados.erro != null) Linha(s.titulo, "${dados.erro} · Tentar novamente", "chart") { escopo.launch { cat.carregar(s) } }
            else {
                val itens = when (s) {
                    COBRANCAS -> cobrancas
                    PAGAMENTOS -> dados.itens.filterIsInstance<Pagamento>().filter { unidade.isBlank() || cobrancas.any { c -> c.id == it.cobrancaId } }
                    else -> dados.itens.filterIsInstance<Despesa>()
                }
                val soma = itens.sumOf { when(it) { is Cobranca -> it.valor; is Pagamento -> it.valor; is Despesa -> it.valor; else -> 0.0 } }
                Secao(s.titulo)
                Text(if (dados.carregando) "Carregando…" else soma.moeda(), color = CorTerracota, fontWeight = FontWeight.Bold, fontSize = 27.sp)
                itens.forEach { item -> Linha(item.ficha().titulo, item.ficha().grupo, s.icone) { abrir(detalhe(s, item.id)) } }
            }
        }
    }
}
