package org.example.condominio.navigation

import org.example.condominio.presentation.components.mao
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Clock
import kotlinx.coroutines.launch
import kotlinx.datetime.*
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.portal.AcoesDoServidor
import org.example.condominio.presentation.screens.visita.AcoesDaVisita
import org.example.condominio.presentation.screens.visita.PainelDaPortaria
import org.example.condominio.domain.model.*
import org.example.condominio.presentation.components.*
import org.example.condominio.presentation.config.*
import org.example.condominio.presentation.config.Servico.*
import org.example.condominio.resources.*

internal fun agora() = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())

@Composable
fun ListaScreen(s: Servico, abrir: (Destino) -> Unit) {
    val cat = LocalCatalogo.current
    val dados = cat[s]
    val escopo = rememberCoroutineScope()
    var excluindo by remember(s) { mutableStateOf<Pair<Long, String>?>(null) }
    var falha by remember(s) { mutableStateOf<String?>(null) }
    val acesso = cat.acesso(s)
    var busca by rememberSaveable(s.id) { mutableStateOf("") }
    var filtro by rememberSaveable(s.id) { mutableStateOf("") }
    val fichas = remember(dados.itens) { dados.itens.map { it to it.ficha() } }
    val opcoes = fichas.map { it.second.grupo }.filter { it.isNotBlank() }.distinct().sorted()
    val itens = fichas.filter { (item, ficha) ->
        (filtro.isEmpty() || filtro == ficha.grupo) && (listOf(ficha.titulo, ficha.grupo, item.id.toString()) +
            ficha.campos.map { it.second } + ficha.vinculos.map { cat.item(it.servico,it.id)?.ficha()?.titulo.orEmpty() })
            .any { it.contains(busca.trim(), ignoreCase = true) }
    }
    Pagina {
        Cabecalho(s.titulo)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MascoteLume(Expressao.FELIZ, Modifier.size(42.dp, 52.dp))
            Text(s.guia, color = CorTextoSecundario, modifier = Modifier.weight(1f))
        }
        if (acesso.criar) BotaoPrimario(when (s) {
            RESERVAS -> "Escolher espaço"
            OCORRENCIAS -> "Relatar ocorrência"
            VISITAS -> "Agendar visita"
            else -> "Adicionar ${s.singular}"
        }, { abrir(if (s == RESERVAS) Destino(PaginaLume.AGENDA, RESERVAS.id) else formulario(s)) }, modificador = Modifier.widthIn(max = 360.dp))
        if (s == VISITAS) PainelDaPortaria { abrir(detalhe(VISITAS, it)) }
        CampoTexto("Buscar", busca, { busca = it }, if (s == VISITANTES) "Nome ou documento do visitante" else "Buscar em ${s.titulo.lowercase()}")
        if (opcoes.isNotEmpty()) Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            (listOf("") + opcoes).forEach { op -> FilterChip(selected = filtro == op, onClick = { filtro = op }, label = { Text(op.ifBlank { "Todos" }) }, modifier = Modifier.mao(),
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CorTerracota, selectedLabelColor = CorFundo, containerColor = CorAreiaClara, labelColor = CorTexto)) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Text("${itens.size} registro(s)", color = CorTextoSecundario)
            TextButton(onClick = { escopo.launch { cat.carregar(s) } }, enabled = !dados.carregando, modifier = Modifier.mao(!dados.carregando)) { Text("Atualizar") }
        }
        if (dados.erro != null) Aviso(dados.erro, TipoAviso.ERRO)
        if (dados.carregando) Carregamento()
        if (itens.isEmpty() && !dados.carregando && dados.erro == null) {
            if (busca.isNotBlank() || filtro.isNotBlank()) EstadoVazio("Nada com esse filtro", "Altere a busca ou limpe os filtros para ver os outros registros.",
                Expressao.DUVIDA, "Limpar filtros", { busca = ""; filtro = "" })
            else EstadoVazio("Nenhum registro por aqui ainda", if (acesso.criar) "Use o botão principal acima para fazer o primeiro cadastro." else "Os registros aparecem aqui assim que forem cadastrados no condomínio.", Expressao.SONO)
        }
        Grade(itens, 270) { (item, ficha) ->
            val id = item.id ?: return@Grade
            CartaoRegistro(
                ficha.titulo, ficha.grupo, ficha.campos.take(3), s.icone, { abrir(detalhe(s, id)) },
                editar = if (cat.podeEditar(s, item)) ({ abrir(formulario(s, id)) }) else null,
                excluir = if (cat.podeExcluir(s, item)) ({ excluindo = id to ficha.titulo }) else null,
                foto = item.fotografia()?.let { (referencia, nome) -> { FotoDoVisitante(referencia, nome, Modifier.size(48.dp)) } }
            )
        }
    }
    excluindo?.let { (id, titulo) ->
        ConfirmarDialogo("Excluir ${s.singular}?", "“$titulo” sairá da listagem.", { excluindo = null }, {
            excluindo = null
            escopo.launch {
                try { cat.excluir(s, id) } catch (e: CancellationException) { throw e } catch (e: Exception) { falha = e.mensagemAmigavel() }
            }
        }, textoConfirmar = "Excluir", perigo = true)
    }
    falha?.let { MensagemDialogo("Não foi possível excluir", it, { falha = null }) }
}

private fun grupoDoCampo(rotulo: String) = when (rotulo) {
    "Endereço", "Bairro", "Cidade", "UF", "CEP" -> "Endereço"
    "Início", "Término", "Válida até", "Entrada", "Saída", "Recorrência", "Abertura", "Recebida em", "Retirada em" -> "Datas e horários"
    "Valor", "Vencimento", "Competência", "Pagamento", "Data", "Forma" -> "Valores"
    "E-mail", "Telefone", "Interfone" -> "Contato"
    else -> "Informações"
}

@Composable
fun DetalheScreen(s: Servico, id: Long?, abrir: (Destino) -> Unit, voltar: () -> Unit) {
    val cat = LocalCatalogo.current
    val item = cat.item(s, id)
    val escopo = rememberCoroutineScope()
    var confirmar by remember { mutableStateOf(false) }
    var mensagem by remember { mutableStateOf<String?>(null) }
    var ocupado by remember { mutableStateOf(false) }
    if (item == null || id == null) {
        Pagina {
            Cabecalho(if (cat[s].carregando) "Carregando…" else cat[s].erro ?: "Registro indisponível")
            BotaoSecundario("Voltar", voltar)
        }
        return
    }
    val ficha = item.ficha()
    val foto = item.fotografia()
    val relacionados = cat.servicos.flatMap { outro ->
        cat[outro].itens.filter { Vinculo(s,id) in it.ficha().vinculos }.map { outro to it }
    }
    Pagina {
        Cabecalho(ficha.titulo, ficha.grupo, s.titulo)
        DuasColunas(principal = {
            foto?.let { (referencia, nome) -> FotoDoVisitante(referencia, nome, Modifier.size(180.dp)) }
            // A própria imagem já diz se há fotografia.
            ficha.campos.filter { foto == null || it.first != "Foto" }.groupBy { grupoDoCampo(it.first) }
                .forEach { (titulo, dados) -> GrupoDeDados(titulo, dados) }
            Text("Registro nº $id", color = CorTextoSecundario, fontSize = 12.sp)
        }, lateral = {
            if (item is AreaComum && cat.acesso(RESERVAS).criar) BotaoPrimario("Consultar agenda e reservar", { abrir(Destino(PaginaLume.AGENDA, RESERVAS.id, areaId = id)) })
            // No formulário de visita, areaId leva o visitante já escolhido.
            if (item is Visitante && cat.acesso(VISITAS).criar) BotaoPrimario("Agendar visita", { abrir(Destino(PaginaLume.FORMULARIO, VISITAS.id, areaId = id)) })
            if (item is Visita) AcoesDaVisita(item)
            // No formulário de pagamento, areaId leva a cobrança de origem.
            if (item is Cobranca && cat.acesso(PAGAMENTOS).criar) BotaoPrimario("Registrar pagamento", { abrir(Destino(PaginaLume.FORMULARIO, PAGAMENTOS.id, areaId = id)) })
            if (s == ENCOMENDAS || s == OCORRENCIAS || s == CONDOMINIOS) AcoesDoServidor(s.id, id)
            if (cat.podeEditar(s, item)) BotaoSecundario("Editar ${s.singular}", { if (!ocupado) abrir(formulario(s,id)) })
            if (cat.podeExcluir(s, item)) TextButton(onClick = { confirmar = true }, enabled = !ocupado, modifier = Modifier.mao(!ocupado)) { Text("Excluir registro", color = CorVermelho) }
            val ligados = ficha.vinculos.mapNotNull { v -> cat.item(v.servico, v.id)?.let { v to it } }
            if (ligados.isNotEmpty()) {
                Secao("Ligado a")
                ligados.forEach { (v, alvo) -> Linha(alvo.ficha().titulo, v.servico.titulo, v.servico.icone) { abrir(detalhe(v.servico,v.id)) } }
            }
            if (relacionados.isNotEmpty()) {
                Secao("Relacionados")
                relacionados.forEach { (outro, r) -> Linha(r.ficha().titulo, outro.titulo, outro.icone) { abrir(detalhe(outro, r.id)) } }
            }
        })
    }
    if (confirmar) ConfirmarDialogo("Excluir ${s.singular}?", "“${ficha.titulo}” sairá da listagem.", { confirmar = false }, {
        confirmar = false
        ocupado = true
        escopo.launch {
            try { cat.excluir(s, id); voltar() }
            catch (e: CancellationException) { throw e } catch (e: Exception) { mensagem = e.mensagemAmigavel() }
            finally { ocupado = false }
        }
    }, textoConfirmar = "Excluir", perigo = true)
    mensagem?.let { MensagemDialogo("Não foi possível concluir", it, { mensagem = null }) }
}
