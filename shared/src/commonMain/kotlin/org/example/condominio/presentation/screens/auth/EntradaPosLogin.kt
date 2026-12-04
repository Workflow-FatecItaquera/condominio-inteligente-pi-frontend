package org.example.condominio.presentation.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.condominio.presentation.components.*

/** Primeira utilização. A escolha define o próximo passo, não um perfil da conta. */
@Composable
fun ComoDesejaComecar(aoMorador: () -> Unit, aoPorteiro: () -> Unit, aoCondominio: () -> Unit, aoVoltar: (() -> Unit)? = null) {
    Pagina {
        Cabecalho("Como deseja começar?",
            "Participar de um condomínio depende da aprovação do responsável. Ao cadastrar o seu, você já é o síndico dele.")
        Linha("Participar como morador", "Encontre o condomínio, escolha a unidade e aguarde a aprovação.", "home", aoMorador)
        Linha("Participar como porteiro", "Encontre o condomínio e peça acesso à portaria, sem informar apartamento.", "gate", aoPorteiro)
        Linha("Cadastrar um condomínio", "Você recebe na hora o vínculo de síndico desse condomínio.", "building", aoCondominio)
        aoVoltar?.let { BotaoSecundario("Voltar", it, Modifier.widthIn(max = 360.dp)) }
    }
}

/** Escolha de condomínio para quem tem mais de um acesso ativo. Escolher aqui não concede nada: o servidor já decidiu. */
@Composable
fun MeusCondominios(
    itens: List<CondominioDoAcesso>, emUso: Long?, aoEntrar: (Long) -> Unit, aoAdicionar: () -> Unit, aoSolicitacoes: () -> Unit
) {
    Pagina {
        Cabecalho("Meus condomínios", "Escolha onde deseja entrar agora. Dá para trocar a qualquer momento, sem sair da conta.")
        itens.forEach { c ->
            Painel(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icone("building", CorTerracota, Modifier.size(20.dp))
                    Text(c.nome, color = CorTexto, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Text(c.perfis.joinToString(", ") { it.titulo } + (c.unidade?.let { " · $it" }.orEmpty()), color = CorTextoSecundario)
                BotaoPrimario(if (c.id == emUso) "Continuar neste condomínio" else "Entrar", { aoEntrar(c.id) }, modificador = Modifier.widthIn(max = 360.dp))
            }
        }
        BotaoSecundario("Adicionar condomínio", aoAdicionar, Modifier.widthIn(max = 360.dp))
        BotaoSecundario("Ver solicitações", aoSolicitacoes, Modifier.widthIn(max = 360.dp))
    }
}
