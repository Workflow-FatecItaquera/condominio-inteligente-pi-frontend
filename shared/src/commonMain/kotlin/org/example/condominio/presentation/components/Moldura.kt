package org.example.condominio.presentation.components

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import org.example.condominio.data.session.Papel
import org.example.condominio.navigation.*
import org.example.condominio.navigation.PaginaLume.*
import org.example.condominio.portal.*

private data class Link(val texto: String, val icone: String, val destino: Destino)
private val principais = listOf(Link("Início","home",Destino(INICIO)), Link("Serviços","grid",Destino(SERVICOS)), Link("Meu perfil","person",Destino(PERFIL)))
private val linkPortaria = Link("Portaria","gate",Destino(CENTRAL_PORTARIA))
private val linkDispositivos = Link("Dispositivos","camera",Destino(DISPOSITIVOS))
private val linkEquipamentos = Link("Equipamentos","camera",Destino(EQUIPAMENTOS))
private val linkPerfil = Link("Meu perfil","person",Destino(PERFIL))
private val linkCondominios = Link("Meus condomínios","building",Destino(PRIMEIRO_ACESSO,perfil="MEUS"))
private val linkComoFunciona = Link("Como funciona","flag",Destino(COMO_FUNCIONA))
private val linkSair = Link("Sair","exit",Destino(BOAS_VINDAS))
private val daConta = listOf(linkCondominios, linkComoFunciona)

@Composable
private fun LinkMenu(link: Link, ativo: Boolean, escuro: Boolean, abrir: (Destino) -> Unit) {
    val fonte = remember { MutableInteractionSource() }
    val sobre by fonte.collectIsHoveredAsState()
    val foco by fonte.collectIsFocusedAsState()
    val cor = if (ativo || escuro) CorFundo else CorTexto
    val fundo = when {
        ativo -> CorTerracota
        sobre || foco -> if (escuro) Color(0x33FDF6E4) else CorAreia
        else -> Color.Transparent
    }
    Row(Modifier.clip(RoundedCornerShape(11.dp)).background(fundo)
        .border(1.5.dp, if (foco) CorAreia else Color.Transparent, RoundedCornerShape(11.dp))
        .then(if (escuro) Modifier.fillMaxWidth() else Modifier).mao().semantics { selected=ativo }
        .clickable(interactionSource = fonte, indication = LocalIndication.current) { abrir(link.destino) }
        .heightIn(min = 44.dp).padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        Icone(link.icone, cor, Modifier.size(19.dp))
        Text(link.texto, fontSize = 14.sp, color = cor, fontWeight = if (ativo) FontWeight.Bold else FontWeight.Medium)
    }
}

/** Condomínio, perfil e unidade em uso, sempre à vista, com a troca a um toque. */
@Composable
private fun FaixaDoCondominio(nome: String, contexto: String, compacto: Boolean, trocar: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(CorAreiaSuave).padding(horizontal = if (compacto) 12.dp else 24.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icone("building", CorTerracota, Modifier.size(18.dp))
        Column(Modifier.weight(1f)) {
            Text(nome, color = CorTexto, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (contexto.isNotBlank()) Text(contexto, color = CorTextoSecundario, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        TextButton(onClick = trocar, modifier = Modifier.mao()) {
            Text(if (compacto) "Trocar" else "Trocar condomínio", color = CorTerracota, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun Moldura(atual: Destino, abrir: (Destino) -> Unit, voltar: () -> Unit, avisos: SnackbarHostState = remember { SnackbarHostState() }, conteudo: @Composable () -> Unit) {
    val cat = LocalPortal.current
    LaunchedEffect(cat.versao) {
        cat.confirmacao?.let { mensagem -> cat.confirmacao=null; avisos.showSnackbar(mensagem) }
    }
    val perfil = cat.papel?.titulo.orEmpty()
    val plataforma=LocalPlataforma.current
    var menuAberto by remember { mutableStateOf(false) }
    var contaAberta by remember { mutableStateOf(false) }
    var busca by remember { mutableStateOf("") }
    fun ativo(link:Link) = atual==link.destino || link.destino.pagina==SERVICOS && atual.servicoId!=null
    // Sem condomínio não há serviços nem portaria para abrir.
    val principais = when {
        cat.condominioAtivo==null -> listOf(principais.first(),linkPerfil)
        cat.papel==Papel.PORTARIA -> listOf(principais.first(),linkDispositivos,linkPortaria)+principais.drop(1)
        cat.acessaPortaria -> listOf(principais.first(),linkPortaria)+principais.drop(1)
        else -> principais
    }
    fun acionar(link:Link) = if(link==linkSair) cat.app.sessao.encerrar() else abrir(link.destino)
    val gestao = listOfNotNull(linkEquipamentos.takeIf { cat.gerenciaEquipamentos })
    BoxWithConstraints(Modifier.fillMaxSize().background(CorFundo).onPreviewKeyEvent { event ->
        if(plataforma!=Plataforma.DESKTOP || event.type!=KeyEventType.KeyDown) false
        else when {
            event.isAltPressed && event.key==Key.DirectionLeft && atual.pagina!=INICIO -> { voltar(); true }
            event.key==Key.F5 -> { cat.versao++; true }
            else -> false
        }
    }) {
        val larguraMenu=if(maxWidth>=1180.dp)238.dp else 204.dp
        val compacto = maxWidth < 740.dp
        val lateral = (!compacto && plataforma == Plataforma.DESKTOP) || (maxWidth>=980.dp && plataforma==Plataforma.ANDROID)
        val rodape = plataforma==Plataforma.ANDROID && !lateral
        val menuRecolhido = compacto && !rodape && !lateral
        Row(Modifier.fillMaxSize()) {
            if (lateral) Column(Modifier.width(larguraMenu).fillMaxHeight().background(CorTexto).verticalScroll(rememberScrollState()).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Marca(true)
                Spacer(Modifier.height(12.dp))
                principais.forEach { LinkMenu(it, ativo(it), true, abrir) }
                daConta.forEach { LinkMenu(it, ativo(it), true, abrir) }
                LinkMenu(linkSair, false, true) { acionar(linkSair) }
                Spacer(Modifier.height(12.dp))
                if(plataforma==Plataforma.DESKTOP && cat.menu.isNotEmpty()) {
                    CompositionLocalProvider(LocalRotulo provides CorFundo) {
                        CampoTexto("Localizar serviço",busca,{busca=it},"Nome do serviço")
                    }
                }
                gestao.forEach { LinkMenu(it, ativo(it), true, abrir) }
                cat.menu.filter { it.texto("titulo").contains(busca,ignoreCase=true) }.forEach { s -> LinkMenu(Link(s.texto("titulo"),s.texto("icone"),Destino(LISTA,s.texto("id"))), atual.servicoId == s.texto("id"), true, abrir) }
            }
            Column(Modifier.weight(1f).fillMaxHeight()) {
                Row(Modifier.fillMaxWidth().background(CorAreia).padding(horizontal = if (compacto) 10.dp else 24.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (atual.pagina != INICIO) IconButton(onClick = voltar, modifier = Modifier.mao()) {
                        Icon(icones.getValue("back"), "Voltar", tint = CorTexto)
                    }
                    if(menuRecolhido) Box {
                        IconButton(onClick={menuAberto=true}, modifier = Modifier.mao()){Icon(icones.getValue("menu"),"Abrir navegação",tint=CorTexto)}
                        DropdownMenu(expanded=menuAberto,onDismissRequest={menuAberto=false}) {
                            (principais+gestao+daConta+linkSair).forEach { link -> DropdownMenuItem(text={Text(link.texto)},leadingIcon={Icone(link.icone)},onClick={menuAberto=false;acionar(link)}, modifier = Modifier.mao()) }
                        }
                    }
                    if (!lateral) Marca() else Text(cat.modulo(atual.servicoId)?.texto("titulo") ?: (principais+gestao).firstOrNull { it.destino==atual }?.texto.orEmpty(), color = CorTexto, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    if (!compacto && !lateral) principais.forEach { LinkMenu(it, ativo(it), false, abrir) }
                    Box {
                        Row(Modifier.clip(RoundedCornerShape(50)).background(CorTexto).mao().clickable(onClickLabel="Abrir menu da conta") { contaAberta = true }
                            .heightIn(min = 40.dp).padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            Icone("person", CorFundo, Modifier.size(16.dp))
                            Text("Conta", color = CorFundo, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        DropdownMenu(expanded=contaAberta,onDismissRequest={contaAberta=false}) {
                            (listOf(linkPerfil)+daConta+linkSair).forEach { link -> DropdownMenuItem(text={Text(link.texto)},leadingIcon={Icone(link.icone)},onClick={contaAberta=false;acionar(link)}, modifier = Modifier.mao()) }
                        }
                    }
                }
                cat.condominioAtivo?.let { condominio ->
                    FaixaDoCondominio(condominio.texto("nome"), listOfNotNull(perfil.ifBlank { null }, cat.unidadeAtiva).joinToString(" · "),
                        compacto) { abrir(linkCondominios.destino) }
                }
                HorizontalDivider(color = CorBordaCampo)
                Box(Modifier.weight(1f)) {
                    conteudo()
                    SnackbarHost(avisos, Modifier.align(Alignment.BottomCenter)) { SnackbarLume(it) }
                }
                if (rodape) {
                    HorizontalDivider(color = CorBordaCampo)
                    Row(Modifier.fillMaxWidth().background(CorAreiaSuave), horizontalArrangement = Arrangement.SpaceEvenly) {
                        principais.forEach { link ->
                            val ativo = atual == link.destino || (link.destino.pagina == SERVICOS && atual.servicoId != null)
                            Column(Modifier.weight(1f).semantics { selected=ativo }.mao().clickable { abrir(link.destino) }.heightIn(min=58.dp).padding(horizontal = 3.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Box(Modifier.width(52.dp).background(if (ativo) CorTerracota else Color.Transparent, RoundedCornerShape(50)).padding(4.dp), contentAlignment = Alignment.Center) {
                                    Icone(link.icone, if (ativo) CorFundo else CorTexto, Modifier.size(20.dp))
                                }
                                Text(link.texto, fontSize = 11.sp, color = if (ativo) CorTerracota else CorTexto, fontWeight = if (ativo) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}
