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
 * Landing page comercial do Lumen (web pública).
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
        FuncionalidadesGratuitas()
        Espaco()
        Catalogo(aoSolicitarProduto)
        Espaco()
        Planos(logado, aoCadastrarCondominio)
        Espaco()
        ChamadaFinal(logado, entrar, aoCadastrarCondominio)
        HorizontalDivider(color = CorBorda)
        Text("Lumen · Todo condomínio pode ser inteligente.", color = CorTextoSecundario, fontSize = 13.sp)
        Text("Produtos Lumen Access, Sense, Delivery e Protect são conceituais e ainda não estão à venda.",
            color = CorTextoSecundario, fontSize = 12.sp, lineHeight = 17.sp)
    }
}

/** Produto do catálogo conceitual. Nenhum está disponível atualmente. */
enum class ProdutoLumen(val nome: String, val funcao: String, val icone: String, val descricao: String, val situacao: String) {
    ACCESS("Lumen Access", "Controle de acesso", "lock",
        "Sensor de presença, câmera e tranca eletrônica. O porteiro vê quem chegou, consulta visitantes esperados e autoriza a abertura do portão pelo painel.",
        "Primeiro produto da linha · em desenvolvimento"),
    SENSE("Lumen Sense", "Monitoramento de ambientes", "chart",
        "Sensores de presença e contagem de pessoas para academias, salões e outras áreas comuns, mostrando ocupação e horários de maior movimento.",
        "Em planejamento"),
    DELIVERY("Lumen Delivery", "Encomendas inteligentes", "box",
        "Gestão de encomendas integrada a sensores ou armários inteligentes, para acompanhar recebimentos e retiradas.",
        "Em planejamento"),
    PROTECT("Lumen Protect", "Monitoramento preventivo", "bell",
        "Sensores para identificar vazamentos, consumo de energia e outras condições que pedem atenção ou manutenção.",
        "Em planejamento")
}

private val CorSelo = Color(0xFFF8E8D1)

@Composable
private fun Espaco() = Spacer(Modifier.height(10.dp))

@Composable
private fun Selo(texto: String, destaque: Boolean = true) {
    val forma = RoundedCornerShape(50)
    Text(texto.uppercase(), fontSize = 10.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold,
        color = if (destaque) CorTerracota else CorTextoSecundario,
        modifier = Modifier.clip(forma).background(if (destaque) CorSelo else CorCampo)
            .border(1.dp, if (destaque) CorSelo else CorBorda, forma).padding(horizontal = 10.dp, vertical = 4.dp))
}

@Composable
private fun TituloSecao(categoria: String, titulo: String, descricao: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Legenda(categoria)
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
            Box(Modifier.fillMaxWidth().height(if (amplo) 320.dp else 210.dp).clip(RoundedCornerShape(24.dp)).background(CorAreia)) {
                Predios(Modifier.fillMaxWidth().height(if (amplo) 170.dp else 110.dp).align(Alignment.BottomCenter))
                MascoteLume(Expressao.FELIZ, Modifier.size(if (amplo) 150.dp else 100.dp, if (amplo) 190.dp else 128.dp).align(Alignment.Center))
            }
        }
        val texto: @Composable () -> Unit = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Legenda("Plataforma de gestão condominial")
                Text("Todo condomínio pode ser inteligente.", fontWeight = FontWeight.ExtraBold, color = CorTexto,
                    fontSize = if (amplo) 44.sp else 34.sp, lineHeight = if (amplo) 48.sp else 38.sp, letterSpacing = (-1.6).sp)
                Text("Gestão gratuita. Tecnologia sob demanda.", color = CorTerracota, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                Text("Comece gratuitamente, conecte sua comunidade e transforme seu condomínio no seu próprio ritmo, sem investir em equipamentos no primeiro dia.",
                    color = CorTextoSecundario, fontSize = 16.sp, lineHeight = 23.sp)
                if (logado) BotaoPrimario("Voltar ao painel", entrar)
                else Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.widthIn(max = 360.dp)) {
                    BotaoPrimario("Cadastrar meu condomínio", cadastrar)
                    BotaoSecundario("Já tenho conta · Entrar", entrar)
                }
            }
        }
        if (amplo) Row(horizontalArrangement = Arrangement.spacedBy(36.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1.1f)) { texto() }; Box(Modifier.weight(1f)) { arte() }
        } else Column(verticalArrangement = Arrangement.spacedBy(16.dp)) { arte(); texto() }
    }
}

@Composable
private fun ComoFunciona() {
    TituloSecao("Como funciona", "Comece em minutos, evolua no seu ritmo")
    Grade(listOf(
        Triple("1", "Cadastre o condomínio", "O síndico cria a conta e informa blocos, unidades e áreas comuns. Após validar a responsabilidade pelo condomínio, o painel é liberado."),
        Triple("2", "Conecte moradores e equipe", "Moradores e porteiros criam a conta, encontram o condomínio na busca e aguardam a aprovação do síndico."),
        Triple("3", "Adicione tecnologia quando quiser", "A gestão é gratuita. Dispositivos inteligentes serão incluídos aos poucos, conforme a necessidade e o orçamento.")
    ), largura = 250) { (n, titulo, texto) ->
        Painel(Modifier.fillMaxWidth()) {
            Text(n, color = CorTerracota, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp)
            Text(titulo, color = CorTexto, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(texto, color = CorTextoSecundario, fontSize = 14.sp, lineHeight = 20.sp)
        }
    }
}

@Composable
private fun Beneficios() {
    TituloSecao("Para cada perfil", "Feito para quem vive o condomínio",
        "Cada pessoa vê o que precisa. O perfil é definido pelo vínculo com o condomínio.")
    Grade(listOf(
        Triple("Síndicos", "building", listOf("Cadastre e administre o condomínio sozinho", "Aprove moradores e funcionários", "Acompanhe ocorrências, reservas e cobranças", "Registre despesas e pagamentos recebidos")),
        Triple("Moradores", "person", listOf("Autorize visitantes antecipadamente", "Acompanhe suas encomendas", "Reserve áreas comuns", "Registre ocorrências e acompanhe cobranças")),
        Triple("Porteiros", "pass", listOf("Controle visitantes e entradas", "Registre e entregue encomendas", "Veja os visitantes esperados", "Registre ocorrências da portaria"))
    ), largura = 250) { (titulo, icone, itens) ->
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
private fun FuncionalidadesGratuitas() {
    TituloSecao("Lumen Free", "Funcionalidades gratuitas para todo condomínio",
        "Disponíveis hoje, sem custo e sem precisar comprar equipamentos.")
    Grade(listOf(
        "Cadastro de condomínio" to "building", "Gestão de moradores" to "person", "Gestão de funcionários" to "link",
        "Cobranças e despesas" to "wallet", "Reserva de áreas comuns" to "cal", "Controle manual de visitantes" to "pass",
        "Controle manual de encomendas" to "box", "Registro de ocorrências" to "flag"
    ), largura = 200) { (titulo, icone) ->
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(CorCampo)
            .border(1.dp, CorBorda, RoundedCornerShape(14.dp)).padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icone(icone); Text(titulo, color = CorTexto, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        }
    }
}

@Composable
private fun Catalogo(aoSolicitar: ((ProdutoLumen) -> Unit)?) {
    TituloSecao("Tecnologia sob demanda", "Catálogo de dispositivos inteligentes",
        "Um ecossistema modular: o condomínio monta o conjunto que faz sentido para ele. Todos os produtos abaixo ainda não estão disponíveis.")
    Grade(ProdutoLumen.entries, largura = 250) { p ->
        Painel(Modifier.fillMaxWidth()) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(35.dp).background(CorSelo, RoundedCornerShape(11.dp)), contentAlignment = Alignment.Center) { Icone(p.icone) }
                Column {
                    Text(p.nome, color = CorTexto, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(p.funcao, color = CorTextoSecundario, fontSize = 13.sp)
                }
            }
            Text(p.descricao, color = CorTextoSecundario, fontSize = 14.sp, lineHeight = 20.sp)
            Selo("Indisponível atualmente", destaque = false)
            Text(p.situacao, color = CorTextoSecundario, fontSize = 12.sp)
            // Gancho opcional para uma futura lista de interesse; hoje não é exibido.
            aoSolicitar?.let { cb -> OutlinedButton(onClick = { cb(p) }, shape = RoundedCornerShape(13.dp), modifier = Modifier.mao()) { Text("Avise-me quando chegar", color = CorTerracota) } }
        }
    }
}

@Composable
private fun Planos(logado: Boolean, cadastrar: () -> Unit) {
    TituloSecao("Planos", "Comece grátis, expanda quando precisar",
        "Estrutura comercial prevista. Somente o Lumen Free está disponível hoje.")
    Grade(listOf(0, 1, 2), largura = 260) { i ->
        when (i) {
            0 -> CartaoPlano("Lumen Free", "Grátis", "Gestão condominial", true,
                listOf("Cadastro de condomínio", "Moradores e funcionários", "Reservas de áreas comuns", "Visitantes, encomendas e ocorrências manuais")) {
                if (!logado) BotaoPrimario("Começar grátis", cadastrar)
            }
            1 -> CartaoPlano("Lumen Smart", "Por dispositivo", "Automação modular", false,
                listOf("Controle de acesso inteligente*", "Integração com sensores*", "Monitoramento de ambientes*", "Funções essenciais do dispositivo sem assinatura")) {
                Text("*Mediante aquisição dos dispositivos correspondentes.", color = CorTextoSecundario, fontSize = 12.sp)
            }
            else -> CartaoPlano("Lumen Pro", "Assinatura", "Serviços avançados", false,
                listOf("Relatórios avançados", "Automações personalizadas", "Histórico ampliado de eventos", "Suporte prioritário")) {
                Text("Não inclui necessariamente os equipamentos físicos.", color = CorTextoSecundario, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun CartaoPlano(nome: String, preco: String, resumo: String, disponivel: Boolean, itens: List<String>, rodape: @Composable ColumnScope.() -> Unit) {
    val forma = RoundedCornerShape(17.dp)
    Column(Modifier.fillMaxWidth().clip(forma).background(if (disponivel) Color(0xFFFFF3DD) else CorCampo)
        .border(if (disponivel) 2.dp else 1.dp, if (disponivel) CorTerracota else CorBorda, forma).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Selo(if (disponivel) "Disponível agora" else "Indisponível atualmente", disponivel)
        Text(nome, color = CorTexto, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text(preco, color = CorTerracota, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
        Text(resumo, color = CorTextoSecundario, fontSize = 13.sp)
        HorizontalDivider(color = CorBorda)
        itens.forEach { i ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                Icone("check", if (disponivel) CorTerracota else CorTextoSecundario, Modifier.size(16.dp).padding(top = 3.dp))
                Text(i, color = CorTexto, fontSize = 14.sp, lineHeight = 20.sp)
            }
        }
        rodape()
    }
}

@Composable
private fun ChamadaFinal(logado: Boolean, entrar: () -> Unit, cadastrar: () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(CorAreia).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Transforme seu condomínio no seu próprio ritmo.", color = CorTexto, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 28.sp)
        Text("Crie sua conta gratuita hoje. Moradores não encontraram o condomínio? Convide o síndico para conhecer o Lumen.",
            color = CorTexto, fontSize = 15.sp, lineHeight = 21.sp)
        Column(Modifier.widthIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (logado) BotaoPrimario("Voltar ao painel", entrar)
            else { BotaoPrimario("Criar conta grátis", cadastrar); BotaoSecundario("Entrar", entrar) }
        }
    }
}
