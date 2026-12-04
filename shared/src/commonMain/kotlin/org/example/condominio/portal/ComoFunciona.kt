package org.example.condominio.portal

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
import org.example.condominio.data.session.Papel
import org.example.condominio.presentation.components.*

private fun passosDe(perfil: Papel?): List<Pair<String, String>> = when (perfil) {
    Papel.MORADOR -> listOf(
        "Cadastre seus visitantes" to "Informe o nome e a foto uma vez. O cadastro serve para as próximas visitas.",
        "Agende a visita" to "Escolha o visitante, o dia, o horário e a unidade. A portaria passa a esperar por ele, sem código para informar.",
        "Acompanhe a chegada" to "Em Visitas você vê quando a portaria libera, quando a pessoa entra e quando sai.",
        "Use o condomínio" to "Reserve áreas comuns, veja encomendas na portaria, relate ocorrências e consulte as suas cobranças."
    )
    Papel.PORTARIA -> listOf(
        "Veja quem é esperado" to "A Central de portaria mostra as visitas do dia e as movimentações recebidas do Lume Access.",
        "Compare a foto" to "Escolha o visitante e compare a foto cadastrada com a imagem demonstrativa da câmera. Não há reconhecimento facial.",
        "Decida" to "Autorize ou recuse a entrada. A decisão fica registrada.",
        "Acione e registre" to "Depois de autorizar, peça o acionamento demonstrativo se houver equipamento. Registre a entrada e, mais tarde, a saída.",
        "Sem equipamento" to "A portaria manual funciona do mesmo jeito, só pelas visitas."
    )
    Papel.SINDICO -> listOf(
        "Organize o condomínio" to "Cadastre as unidades e as áreas comuns.",
        "Receba as pessoas" to "Moradores e porteiros pedem ingresso e você decide em Aprovações.",
        "Acompanhe a rotina" to "Reservas, ocorrências e finanças ficam no mesmo lugar. Pagamentos são registrados por você.",
        "Portaria e Lume Access" to "Os equipamentos são opcionais. Quem libera visitantes é o porteiro; você consulta a movimentação."
    )
    null -> listOf(
        "Uma conta só" to "A mesma conta participa de vários condomínios, com um perfil em cada um.",
        "Peça ingresso ou cadastre" to "Encontre o seu condomínio como morador ou porteiro, ou cadastre um e administre como síndico.",
        "Aguarde a aprovação" to "Os dados do condomínio só aparecem depois que o responsável aceita o pedido."
    )
}

/** Explicação curta do perfil em uso. Fica no menu; não é exigida a cada entrada. */
@Composable
fun ComoFuncionaPortal() {
    val p = LocalPortal.current
    val perfil = p.papel.takeIf { p.condominioAtivo != null }
    Pagina {
        Cabecalho("Como funciona", perfil?.let { "O que você faz como ${it.titulo.lowercase()}." } ?: "O caminho até o seu condomínio.")
        passosDe(perfil).forEachIndexed { i, (titulo, texto) ->
            Row(Modifier.fillMaxWidth().widthIn(max = 720.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(Modifier.size(34.dp).background(CorAreia, RoundedCornerShape(50)), contentAlignment = Alignment.Center) {
                    Text("${i + 1}", color = CorTexto, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(titulo, color = CorTexto, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(texto, color = CorTextoSecundario, fontSize = 14.sp, lineHeight = 20.sp)
                }
            }
        }
    }
}
