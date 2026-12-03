package org.example.condominio.portal

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.example.condominio.navigation.*
import org.example.condominio.presentation.components.*

@Composable
fun RegrasPortal(ir:(Destino)->Unit) {
    val portal=LocalPortal.current
    val orientacoes=mapOf(
        "condominios" to "Unidades ativas impedem o arquivamento do condomínio.",
        "apartamentos" to "Bloco e número identificam a unidade. Vínculos e cobranças em aberto impedem o arquivamento.",
        "vinculos" to "O morador solicita o vínculo. A aprovação libera os dados da unidade.",
        "reservas" to "Solicitações aguardam aprovação e já ocupam o horário na agenda.",
        "areascomuns" to "Consulte a agenda antes de reservar. Áreas indisponíveis impedem novas reservas.",
        "politicas" to "A antecedência, a duração e o limite por morador se aplicam ao condomínio.",
        "manutencoes" to "Uma manutenção bloqueia o horário da área até ser concluída ou cancelada.",
        "visitantes" to "O responsável autoriza a visita. A portaria valida o código dentro do prazo e registra a saída.",
        "encomendas" to "O código identifica a entrega. A retirada registra o horário de saída.",
        "cobrancas" to "Cada lançamento identifica unidade, competência e descrição. A conferência atualiza o saldo.",
        "pagamentos" to "O morador informa o pagamento. A administração confere o valor antes de abater o saldo.",
        "suportes" to "A administração atende o pedido e registra a resposta antes de resolvê-lo.",
        "comunicados" to "A publicação libera a mensagem para o público escolhido. Apenas avisos abertos a todos aparecem no site.",
        "paginas" to "Cada página tem um endereço exclusivo. A publicação torna o conteúdo acessível no site."
    )
    Pagina {
        Cabecalho("Entidades e regras",categoria="Governança")
        orientacoes.forEach { (id,regra) ->
            portal.modulo(id)?.let { m -> Linha(m.texto("titulo"),regra,m.texto("icone")){ir(Destino(PaginaLume.LISTA,id))} }
        }
    }
}
