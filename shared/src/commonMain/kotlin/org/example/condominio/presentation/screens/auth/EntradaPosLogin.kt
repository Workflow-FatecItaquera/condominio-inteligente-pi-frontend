package org.example.condominio.presentation.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.condominio.presentation.components.*

private data class Escolha(val titulo: String, val descricao: String, val icone: String, val acao: () -> Unit)

/** Primeira utilização. A escolha define o próximo passo, não um perfil da conta. */
@Composable
fun ComoDesejaComecar(
    aoMorador: () -> Unit, aoPorteiro: () -> Unit, aoCondominio: () -> Unit,
    aoPerfil: () -> Unit, aoSair: () -> Unit, aoVoltar: (() -> Unit)? = null
) {
    Pagina {
        Marca()
        Cabecalho("Como deseja começar?", "Uma só conta serve para vários condomínios, com um perfil em cada um.")
        val escolhas = listOf(
            Escolha("Participar como morador", "Encontre seu condomínio e tenha acesso aos serviços da sua unidade.", "home", aoMorador),
            Escolha("Participar como porteiro", "Encontre o condomínio onde trabalha e utilize as ferramentas de portaria.", "gate", aoPorteiro),
            Escolha("Cadastrar um condomínio", "Cadastre seu condomínio e comece a administrá-lo gratuitamente.", "building", aoCondominio)
        )
        Grade(escolhas, 260, alturaIgual = true) { CartaoEscolha(it) }
        Grade(listOfNotNull(aoVoltar?.let { "Voltar" to it }, "Meu perfil" to aoPerfil, "Sair" to aoSair), 180) { (texto, acao) ->
            BotaoSecundario(texto, acao)
        }
    }
}

@Composable
private fun CartaoEscolha(e: Escolha) {
    Column(
        Modifier.fillMaxWidth().superficieClicavel(FormaCartao, CorCampo, acao = e.acao).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(Modifier.size(52.dp).background(CorTerracota, RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
            Icone(e.icone, CorFundo, Modifier.size(28.dp))
        }
        Text(e.titulo, color = CorTexto, fontSize = 18.sp, lineHeight = 23.sp, fontWeight = FontWeight.Bold)
        Text(e.descricao, color = CorTextoSecundario, fontSize = 14.sp, lineHeight = 20.sp)
    }
}

/**
 * Escolha do condomínio em que se quer entrar. Escolher aqui não concede nada: o servidor já decidiu.
 * [solicitacoes] traz os pedidos que ainda não dão acesso.
 */
@Composable
fun MeusCondominios(
    itens: List<CondominioDoAcesso>, emUso: Long?, aoEntrar: (Long) -> Unit, aoAdicionar: () -> Unit,
    aoPerfil: () -> Unit, aoSair: () -> Unit, solicitacoes: @Composable ColumnScope.() -> Unit = {}
) {
    Pagina {
        Cabecalho("Meus condomínios", "Escolha o condomínio que deseja acessar.")
        if (itens.isEmpty()) Aviso("Nenhum condomínio liberou o seu acesso ainda.", TipoAviso.INFORMACAO)
        else Grade(itens, 320) { c -> CartaoDeCondominio(c, c.id == emUso) { aoEntrar(c.id) } }
        solicitacoes()
        BotaoPrimario("Adicionar condomínio", aoAdicionar, modificador = Modifier.widthIn(max = 360.dp))
        Grade(listOf("Meu perfil" to aoPerfil, "Sair" to aoSair), 180) { (texto, acao) -> BotaoSecundario(texto, acao) }
    }
}

@Composable
private fun CartaoDeCondominio(c: CondominioDoAcesso, emUso: Boolean, abrir: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().superficieClicavel(FormaCartao, CorCampo, if (emUso) CorTerracota else CorBorda, abrir).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            FotoDoCondominio(c.foto, c.nome)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(c.nome, color = CorTexto, fontSize = 18.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold)
                if (c.local.isNotBlank()) Text(c.local, color = CorTextoSecundario, fontSize = 13.sp, lineHeight = 17.sp)
                Text("Perfil: " + c.perfis.joinToString(", ") { it.titulo }, color = CorTexto, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                c.unidade?.let { Text("Unidade: $it", color = CorTexto, fontSize = 13.sp) }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (emUso) "Em uso. Continuar" else "Acessar", Modifier.weight(1f), color = CorTerracota,
                fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Icone("arrow", CorTerracota, Modifier.size(16.dp))
        }
    }
}
