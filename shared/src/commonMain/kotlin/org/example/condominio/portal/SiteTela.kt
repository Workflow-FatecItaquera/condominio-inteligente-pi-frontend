package org.example.condominio.portal

import org.example.condominio.presentation.components.mao
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.condominio.presentation.components.*

/**
 * Landing page comercial do Lume (web pública).
 *
 * Todo o conteúdo é estático: não depende da API. A navegação é decidida por quem chama.
 */
@Composable
fun SiteTela(
    entrar: () -> Unit,
    cadastrar: () -> Unit,
    logado: Boolean = LocalPortal.current.app.sessao.autenticado,
    aoCadastrarCondominio: () -> Unit = cadastrar,
    aoSolicitarProduto: ((ProdutoLumen) -> Unit)? = null
) {
    Pagina {
        BarraSuperior(logado, entrar, cadastrar)
        HorizontalDivider(color = CorBorda)
        Heroi(logado, entrar, aoCadastrarCondominio)
        Espaco()
        ComoFunciona()
        Espaco()
        Beneficios()
        Espaco()
        Modelo(logado, aoCadastrarCondominio)
        Espaco()
        Catalogo(aoSolicitarProduto)
        Espaco()
        ChamadaFinal(logado, entrar, aoCadastrarCondominio)
        HorizontalDivider(color = CorBorda)
        Text("Lume · Gestão condominial", color = CorTextoSecundario, fontSize = 13.sp)
        Text("Os produtos Lume Access, Sense, Delivery e Protect ainda não estão à venda.",
            color = CorTextoSecundario, fontSize = 12.sp, lineHeight = 17.sp)
    }
}

/** Produto do catálogo conceitual. Nenhum está disponível atualmente. */
enum class ProdutoLumen(val nome: String, val funcao: String, val icone: String, val descricao: String, val situacao: String) {
    ACCESS("Lume Access", "Controle de acesso", "lock",
        "Sensor de presença, câmera e tranca eletrônica. O porteiro vê quem chegou, consulta visitantes esperados e autoriza a abertura do portão pelo painel.",
        "Protótipo acadêmico"),
    SENSE("Lume Sense", "Monitoramento de ambientes", "chart",
        "Sensores de presença e contagem de pessoas para academias, salões e outras áreas comuns, mostrando ocupação e horários de maior movimento.",
        "Em planejamento"),
    DELIVERY("Lume Delivery", "Encomendas inteligentes", "box",
        "Gestão de encomendas integrada a sensores ou armários inteligentes, para acompanhar recebimentos e retiradas.",
        "Em planejamento"),
    PROTECT("Lume Protect", "Monitoramento preventivo", "bell",
        "Sensores para identificar vazamentos, consumo de energia e outras condições que pedem atenção ou manutenção.",
        "Em planejamento")
}

private val CorSelo = Color(0xFFF8E8D1)

@Composable
private fun Espaco() = Spacer(Modifier.height(10.dp))

@Composable
private fun Selo(texto: String, destaque: Boolean = true) {
    val forma = RoundedCornerShape(50)
    Text(texto, fontSize = 12.sp, fontWeight = FontWeight.Bold,
        color = if (destaque) CorTerracota else CorTextoSecundario,
        modifier = Modifier.clip(forma).background(if (destaque) CorSelo else CorCampo)
            .border(1.dp, if (destaque) CorSelo else CorBorda, forma).padding(horizontal = 10.dp, vertical = 4.dp))
}

@Composable
private fun TituloSecao(titulo: String, descricao: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(titulo, fontWeight = FontWeight.Bold, color = CorTexto, fontSize = 26.sp, lineHeight = 30.sp, letterSpacing = (-0.8).sp)
        descricao?.let { Text(it, color = CorTextoSecundario, fontSize = 15.sp, lineHeight = 21.sp) }
    }
}

@Composable
private fun BarraSuperior(logado: Boolean, entrar: () -> Unit, cadastrar: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val compacto = maxWidth < 520.dp
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Marca()
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (logado) Button(onClick = entrar, shape = RoundedCornerShape(13.dp), modifier = Modifier.mao()) { Text("Voltar ao painel") }
                else {
                    TextButton(onClick = entrar, modifier = Modifier.mao()) { Text(if (compacto) "Entrar" else "Entrar na minha conta", color = CorTerracota) }
                    Button(onClick = cadastrar, shape = RoundedCornerShape(13.dp), modifier = Modifier.mao()) { Text(if (compacto) "Criar conta" else "Criar conta grátis") }
                }
            }
        }
    }
}

@Composable
private fun Heroi(logado: Boolean, entrar: () -> Unit, cadastrar: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val amplo = maxWidth > 760.dp
        val arte: @Composable () -> Unit = {
            Box(Modifier.fillMaxWidth().height(if (amplo) 340.dp else 230.dp).clip(RoundedCornerShape(24.dp)).background(CorAreia)) {
                CenarioCondominio(Modifier.fillMaxWidth().align(Alignment.BottomCenter), alturaMaxima = if (amplo) 270.dp else 190.dp)
                // O mascote fica no céu, à esquerda, sem cobrir a casa.
                MascoteLume(Expressao.FELIZ, Modifier.align(Alignment.TopStart).padding(16.dp)
                    .size(if (amplo) 84.dp else 58.dp, if (amplo) 108.dp else 74.dp))
            }
        }
        val texto: @Composable () -> Unit = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Todo condomínio pode ser inteligente.", fontWeight = FontWeight.ExtraBold, color = CorTexto,
                    fontSize = if (amplo) 44.sp else 34.sp, lineHeight = if (amplo) 48.sp else 38.sp, letterSpacing = (-1.4).sp)
                Text("Plataforma gratuita de gestão condominial para síndicos, moradores e porteiros. Dispositivos inteligentes são opcionais e vendidos à parte.",
                    color = CorTextoSecundario, fontSize = 16.sp, lineHeight = 23.sp)
                if (logado) BotaoPrimario("Voltar ao painel", entrar)
                else Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.widthIn(max = 360.dp)) {
                    BotaoPrimario("Cadastrar meu condomínio", cadastrar)
                    BotaoSecundario("Já tenho conta", entrar)
                }
            }
        }
        if (amplo) Row(horizontalArrangement = Arrangement.spacedBy(36.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { texto() }; Box(Modifier.weight(1.1f)) { arte() }
        } else Column(verticalArrangement = Arrangement.spacedBy(16.dp)) { arte(); texto() }
    }
}

@Composable
private fun ComoFunciona() {
    TituloSecao("Como funciona")
    Grade(listOf(
        Triple("1", "Cadastre o condomínio", "O síndico cria a conta e informa blocos, unidades e áreas comuns. Após validar a responsabilidade pelo condomínio, o painel é liberado."),
        Triple("2", "Conecte moradores e equipe", "Moradores e porteiros criam a conta, encontram o condomínio na busca e aguardam a aprovação do síndico."),
        Triple("3", "Automação opcional", "Dispositivos inteligentes são vendidos à parte e ainda não estão disponíveis.")
    ), largura = 250, alturaIgual = true) { (n, titulo, texto) ->
        Painel(Modifier.fillMaxWidth()) {
            Text(n, color = CorTerracota, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp)
            Text(titulo, color = CorTexto, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(texto, color = CorTextoSecundario, fontSize = 14.sp, lineHeight = 20.sp)
        }
    }
}

@Composable
private fun Beneficios() {
    TituloSecao("Para cada perfil", "O que cada pessoa vê depende do vínculo com o condomínio.")
    Grade(listOf(
        Triple("Síndicos", "building", listOf("Cadastre e administre o condomínio sozinho", "Aprove moradores e funcionários", "Acompanhe ocorrências, reservas e cobranças", "Registre despesas e pagamentos recebidos")),
        Triple("Moradores", "person", listOf("Autorize visitantes antecipadamente", "Acompanhe suas encomendas", "Reserve áreas comuns", "Registre ocorrências e acompanhe cobranças")),
        Triple("Porteiros", "pass", listOf("Controle visitantes e entradas", "Registre e entregue encomendas", "Veja os visitantes esperados", "Registre ocorrências da portaria"))
    ), largura = 250, alturaIgual = true) { (titulo, icone, itens) ->
        Painel(Modifier.fillMaxWidth()) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(35.dp).background(CorSelo, RoundedCornerShape(11.dp)), contentAlignment = Alignment.Center) { Icone(icone) }
                Text(titulo, color = CorTexto, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            itens.forEach { i ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                    Icone("check", CorTerracota, Modifier.size(16.dp).padding(top = 3.dp))
                    Text(i, color = CorTextoSecundario, fontSize = 14.sp, lineHeight = 20.sp)
                }
            }
        }
    }
}

@Composable
private fun Catalogo(aoSolicitar: ((ProdutoLumen) -> Unit)?) {
    TituloSecao("Catálogo de dispositivos", "Opcionais e separados da gestão. Nenhum está disponível atualmente.")
    Grade(ProdutoLumen.entries, largura = 250, alturaIgual = true) { p ->
        Painel(Modifier.fillMaxWidth()) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(35.dp).background(CorSelo, RoundedCornerShape(11.dp)), contentAlignment = Alignment.Center) { Icone(p.icone) }
                Column {
                    Text(p.nome, color = CorTexto, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(p.funcao, color = CorTextoSecundario, fontSize = 13.sp)
                }
            }
            Text(p.descricao, color = CorTextoSecundario, fontSize = 14.sp, lineHeight = 20.sp)
            Spacer(Modifier.weight(1f))
            Selo("Indisponível atualmente", destaque = false)
            Text(p.situacao, color = CorTextoSecundario, fontSize = 12.sp)
            // Gancho opcional para uma futura lista de interesse; hoje não é exibido.
            aoSolicitar?.let { cb -> OutlinedButton(onClick = { cb(p) }, shape = RoundedCornerShape(13.dp), modifier = Modifier.mao()) { Text("Avise-me quando chegar", color = CorTerracota) } }
        }
    }
}

private val funcoesGratuitas = listOf(
    "Cadastro do condomínio", "Gestão de moradores", "Gestão de funcionários", "Cobranças e despesas",
    "Reserva de áreas comuns", "Controle de visitantes", "Controle de encomendas", "Registro de ocorrências"
)

private val funcoesAutomacao = listOf(
    "Controle de acesso", "Integração com sensores", "Monitoramento de ambientes", "Ativação por equipamento"
)

/** Modelo do produto: a gestão é gratuita e a automação depende de dispositivos à parte. */
@Composable
private fun Modelo(logado: Boolean, cadastrar: () -> Unit) {
    TituloSecao("Gestão gratuita, automação à parte", "A gestão funciona sem comprar nenhum equipamento.")
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val lado = maxWidth >= 760.dp
        val colunasGratuitas = if (maxWidth >= 520.dp) 2 else 1
        val gratuita: @Composable (Modifier) -> Unit = { m ->
            CartaoModelo("Gestão gratuita", "Para síndicos, moradores e porteiros.", true, funcoesGratuitas, colunasGratuitas, m) {
                if (!logado) Box(Modifier.widthIn(max = 320.dp)) { BotaoPrimario("Começar grátis", cadastrar) }
            }
        }
        val automacao: @Composable (Modifier) -> Unit = { m ->
            CartaoModelo("Automação por dispositivos", "Módulos que acompanham cada equipamento.", false, funcoesAutomacao, 1, m) {
                Text("Os dispositivos são vendidos à parte e ainda não estão à venda.", color = CorTextoSecundario, fontSize = 13.sp, lineHeight = 18.sp)
            }
        }
        if (lado) Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            gratuita(Modifier.weight(1.35f).fillMaxHeight()); automacao(Modifier.weight(1f).fillMaxHeight())
        } else Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            gratuita(Modifier.fillMaxWidth()); automacao(Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun CartaoModelo(nome: String, resumo: String, disponivel: Boolean, itens: List<String>, colunas: Int,
    modifier: Modifier, rodape: @Composable () -> Unit) {
    val forma = RoundedCornerShape(17.dp)
    Column(modifier.clip(forma).background(if (disponivel) Color(0xFFFFF3DD) else CorCampo)
        .border(if (disponivel) 2.dp else 1.dp, if (disponivel) CorTerracota else CorBorda, forma).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Selo(if (disponivel) "Disponível agora" else "Indisponível atualmente", disponivel)
        Text(nome, color = CorTexto, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, lineHeight = 26.sp)
        Text(resumo, color = CorTextoSecundario, fontSize = 14.sp, lineHeight = 19.sp)
        HorizontalDivider(color = CorBorda)
        itens.chunked(colunas).forEach { linha ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                linha.forEach { i ->
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                        Icone("check", if (disponivel) CorTerracota else CorTextoSecundario, Modifier.size(16.dp).padding(top = 3.dp))
                        Text(i, color = CorTexto, fontSize = 14.sp, lineHeight = 20.sp)
                    }
                }
                repeat(colunas - linha.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        // Empurra o botão ou a nota para a base, alinhando os dois cartões lado a lado.
        Spacer(Modifier.weight(1f))
        rodape()
    }
}

@Composable
private fun ChamadaFinal(logado: Boolean, entrar: () -> Unit, cadastrar: () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(CorAreia).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Cadastre seu condomínio gratuitamente", color = CorTexto, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 28.sp)
        Text("Moradores e porteiros que não encontrarem o condomínio podem indicar o Lume ao síndico.",
            color = CorTexto, fontSize = 15.sp, lineHeight = 21.sp)
        Column(Modifier.widthIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (logado) BotaoPrimario("Voltar ao painel", entrar)
            else { BotaoPrimario("Criar conta grátis", cadastrar); BotaoSecundario("Entrar", entrar) }
        }
    }
}
