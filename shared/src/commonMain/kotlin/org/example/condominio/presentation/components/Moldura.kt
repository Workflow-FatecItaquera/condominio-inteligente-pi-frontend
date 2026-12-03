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
import androidx.compose.ui.unit.*
import org.example.condominio.navigation.*
import org.example.condominio.navigation.PaginaLume.*
import org.example.condominio.portal.*

private data class Link(val texto: String, val icone: String, val destino: Destino)
private val principais = listOf(Link("Início","home",Destino(INICIO)), Link("Serviços","grid",Destino(SERVICOS)), Link("Avisos","bell",Destino(ATIVIDADES)), Link("Meu perfil","person",Destino(PERFIL)))
private val linkPortaria = Link("Portaria","gate",Destino(CENTRAL_PORTARIA))
private val linkEquipamentos = Link("Equipamentos","camera",Destino(EQUIPAMENTOS))
private val linkPlataforma = Link("Equipamentos (plataforma)","camera",Destino(PLATAFORMA_IOT))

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

@Composable
fun Moldura(atual: Destino, abrir: (Destino) -> Unit, voltar: () -> Unit, avisos: SnackbarHostState = remember { SnackbarHostState() }, conteudo: @Composable () -> Unit) {
    val cat = LocalPortal.current
    LaunchedEffect(cat.versao) {
        cat.confirmacao?.let { mensagem -> cat.confirmacao=null; avisos.showSnackbar(mensagem) }
    }
    val perfil = cat.papel?.titulo.orEmpty()
    val plataforma=LocalPlataforma.current
    var menuAberto by remember { mutableStateOf(false) }
    var busca by remember { mutableStateOf("") }
    fun ativo(link:Link) = atual==link.destino || link.destino.pagina==SERVICOS && atual.servicoId!=null
    val principais = if(cat.acessaPortaria) listOf(principais.first(),linkPortaria)+principais.drop(1) else principais
    val gestao = listOfNotNull(linkEquipamentos.takeIf { cat.gerenciaEquipamentos }, linkPlataforma.takeIf { cat.administraPlataforma })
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
        // Com o atalho da portaria os links do topo precisam de mais largura antes de virarem menu.
        val topoApertado = maxWidth < if(principais.size>4) 900.dp else 740.dp
        val menuRecolhido = topoApertado && !rodape && !lateral
        Row(Modifier.fillMaxSize()) {
            if (lateral) Column(Modifier.width(larguraMenu).fillMaxHeight().background(CorTexto).verticalScroll(rememberScrollState()).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Marca(true)
                Spacer(Modifier.height(12.dp))
                Legenda("Navegação", CorAreia)
                principais.forEach { LinkMenu(it, ativo(it), true, abrir) }
                Spacer(Modifier.height(12.dp))
                Legenda(perfil, CorAreia)
                cat.condominioAtivo?.let { Text(it.texto("nome"), color = CorFundo, fontSize = 13.sp) }
                if(plataforma==Plataforma.DESKTOP) {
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
                            (principais+gestao).forEach { link -> DropdownMenuItem(text={Text(link.texto)},leadingIcon={Icone(link.icone)},onClick={menuAberto=false;abrir(link.destino)}, modifier = Modifier.mao()) }
                        }
                    }
                    if (!lateral) Marca() else Text(cat.modulo(atual.servicoId)?.texto("titulo") ?: (principais+gestao).firstOrNull { it.destino==atual && it.destino.pagina in listOf(CENTRAL_PORTARIA,EQUIPAMENTOS,PLATAFORMA_IOT) }?.texto ?: "Gestão e convivência", color = CorTexto, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    if (!topoApertado && !lateral) principais.forEach { LinkMenu(it, ativo(it), false, abrir) }
                    if (perfil.isNotBlank()) Row(Modifier.clip(RoundedCornerShape(50)).background(CorTexto).mao().clickable { abrir(Destino(PERFIL)) }
                        .heightIn(min = 40.dp).padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        Icone("person", CorFundo, Modifier.size(16.dp))
                        Text(perfil, color = CorFundo, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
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
