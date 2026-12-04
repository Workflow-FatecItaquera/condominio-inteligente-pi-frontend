package org.example.condominio.portal

import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.ktor.http.HttpMethod
import kotlinx.serialization.json.*
import org.example.condominio.data.session.Papel
import org.example.condominio.navigation.*
import org.example.condominio.navigation.PaginaLume.*
import org.example.condominio.presentation.components.*

/**
 * Solicitações de ingresso e membros do condomínio em uso, para o síndico.
 *
 * Os pedidos vêm de `/api/aprovacoes` e a decisão usa `POST /api/portal/vinculos/{id}/acoes/aprovar|recusar`.
 * Nada é decidido aqui: o servidor confere o vínculo de síndico e recusa o que não valer.
 */
@Composable
fun PainelAprovacoes(ir: (Destino) -> Unit) {
    val p = LocalPortal.current
    SeletorCondominioAtivo()

    Secao("Solicitações pendentes")
    // A lista traz só o que esta conta pode decidir; os próprios pedidos dela ficam de fora.
    Remoto("/api/aprovacoes" + p.filtro()) { v ->
        val pedidos = v.objetos()
        if (pedidos.isEmpty()) {
            EstadoVazio(
                "Nenhuma solicitação pendente",
                "Quando um morador ou porteiro pedir para entrar no condomínio, o pedido aparece aqui.",
                Expressao.SONO
            )
        } else {
            Text(if (pedidos.size == 1) "1 solicitação aguardando decisão" else "${pedidos.size} solicitações aguardando decisão",
                color = CorTextoSecundario, fontSize = 13.sp)
            pedidos.forEach { pedido ->
                key(pedido.texto("id")) {
                    Remoto(rota(pedido.texto("recurso")) + "/" + pedido.texto("id")) { CartaoDePedido(it.jsonObject) }
                }
            }
        }
    }
    BotaoSecundario("Atualizar solicitações", { p.versao++ })

    Secao("Membros ativos")
    Remoto(rota("membros") + "?pagina=0&tamanho=8&q=&status=Ativo" + p.filtro("&")) { v ->
        val membros = v.jsonObject.lista("content")
        ResultadosPortal(membros, "person") { id -> ir(Destino(DETALHE, "membros", id)) }
        val total = v.jsonObject.texto("total").toLongOrNull() ?: membros.size.toLong()
        if (total > membros.size) Text("Exibindo ${membros.size} de $total membros.", color = CorTextoSecundario, fontSize = 13.sp)
    }
    BotaoSecundario("Ver todos os membros", { ir(Destino(LISTA, "membros")) })
    if (p.modulo("vinculos") != null)
        BotaoSecundario("Histórico de solicitações", { ir(Destino(LISTA, "vinculos")) })
    if (p.modulo("usuarios")?.texto("criar") == "true")
        Linha("Cadastrar morador ou porteiro", "Cadastro direto, sem esperar um pedido de ingresso", "person") {
            ir(Destino(FORMULARIO, "usuarios"))
        }
}

/** Perfil pedido: o servidor envia o papel do pedido; sem ele, vale a regra do contrato (porteiro não informa unidade). */
private fun perfilDoPedido(r: JsonObject, unidade: String): String {
    val bruto = r.texto("papel").ifBlank { r.texto("papeis") }
    if (bruto.isNotBlank())
        return bruto.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            .joinToString(", ") { n -> Papel.entries.find { it.name == n }?.titulo ?: n }
    return if (unidade.isBlank()) Papel.PORTARIA.titulo else Papel.MORADOR.titulo
}

private fun unidadeDoPedido(r: JsonObject): String {
    val refs = r["referenciasExibicao"] as? JsonObject
    return refs?.texto("apartamentoId").orEmpty().ifBlank { r.texto("unidade") }.ifBlank { r.texto("apartamento") }
}

@Composable
private fun Dado(rotulo: String, valor: String) {
    if (valor.isBlank()) return
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(rotulo, Modifier.widthIn(min = 110.dp), color = CorTextoSecundario, fontSize = 13.sp)
        Text(valor, Modifier.weight(1f), color = CorTexto, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun CartaoDePedido(r: JsonObject) {
    val p = LocalPortal.current
    val id = r.id() ?: return
    val titulo = r.texto("tituloExibicao")
    val unidade = unidadeDoPedido(r)
    val perfil = perfilDoPedido(r, unidade)
    val data = r.texto("criadaEm").ifBlank { r.texto("dataIngresso") }
    val acoes = r.strings("acoes")
    val podeAprovar = "aprovar" in acoes
    val podeRecusar = "recusar" in acoes
    var decisao by remember(id) { mutableStateOf<String?>(null) }

    Painel(Modifier.fillMaxWidth()) {
        Text(titulo, fontWeight = FontWeight.Bold, color = CorTexto, fontSize = 16.sp)
        Dado("Perfil solicitado", perfil)
        Dado("Unidade", unidade)
        Dado("Pedido em", if (data.isBlank()) "" else apresentar("criadaEm", data))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (podeAprovar) BotaoPrimario("Aprovar", { decisao = "aprovar" }, true, Modifier.weight(1f))
            if (podeRecusar) BotaoSecundario("Recusar", { decisao = "recusar" }, Modifier.weight(1f))
        }
    }

    decisao?.let { op ->
        var tipo by remember(op) { mutableStateOf("") }
        var financeiro by remember(op) { mutableStateOf("") }
        var motivo by remember(op) { mutableStateOf("") }
        val aprovar = op == "aprovar"
        AlertDialog(
            onDismissRequest = { decisao = null },
            title = { Text(if (aprovar) "Aprovar solicitação" else "Recusar solicitação") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(listOf(titulo, perfil, unidade).filter { it.isNotBlank() }.joinToString(" · "))
                    if (aprovar && unidade.isNotBlank()) {
                        CampoSelecao(
                            "Tipo de ocupação (opcional)", tipo,
                            listOf("PROPRIETARIO" to "Proprietário", "LOCATARIO" to "Locatário", "DEPENDENTE" to "Dependente"),
                            { tipo = it }, "Padrão do sistema"
                        )
                        CampoSelecao(
                            "Responsável financeiro (opcional)", financeiro,
                            listOf("true" to "Sim", "false" to "Não"), { financeiro = it }, "Padrão do sistema"
                        )
                    }
                    if (!aprovar) CampoTexto("Motivo (opcional)", motivo, { motivo = it.take(200) })
                }
            },
            confirmButton = {
                Enviar(if (aprovar) "Aprovar" else "Recusar") {
                    val corpo = if (aprovar) mapOf("tipo" to tipo, "responsavelFinanceiro" to financeiro)
                    else mapOf("resposta" to motivo)
                    p.enviar(HttpMethod.Post, "${rota("vinculos")}/$id/acoes/$op", corpo)
                    decisao = null
                    p.confirmar(if (aprovar) "Solicitação aprovada." else "Solicitação recusada.")
                }
            },
            dismissButton = { TextButton(onClick = { decisao = null }, modifier = Modifier.mao()) { Text("Cancelar") } }
        )
    }
}
