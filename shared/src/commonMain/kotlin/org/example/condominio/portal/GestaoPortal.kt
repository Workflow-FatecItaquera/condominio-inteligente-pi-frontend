package org.example.condominio.portal

import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlin.coroutines.cancellation.CancellationException
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.util.moeda
import org.example.condominio.data.session.Papel
import org.example.condominio.navigation.*
import org.example.condominio.navigation.PaginaLume.*
import org.example.condominio.presentation.components.*

@Composable
fun GestaoPortal(d:Destino,ir:(Destino)->Unit){
    val p=LocalPortal.current
    Pagina{
        when(d.pagina){
            FINANCAS->Financas(ir)
            APROVACOES->{
                Cabecalho("Aprovações","Pedidos de moradores e porteiros para entrar no seu condomínio.")
                if(p.papel==Papel.SINDICO)PainelAprovacoes(ir) else
                Remoto("/api/aprovacoes"+p.filtro()){v->val itens=v.objetos();if(itens.isEmpty())Text("Nenhuma aprovação pendente.")
                    itens.forEach { e->Linha(e.texto("tituloExibicao"),p.modulo(e.texto("recurso"))?.texto("titulo").orEmpty(),"check"){ir(Destino(DETALHE,e.texto("recurso"),e.id()))} }}
            }
            else->Unit
        }
    }
}

/** Resumo calculado dos lançamentos que esta conta pode consultar, com acesso a cada cadastro. */
@Composable
private fun Financas(ir:(Destino)->Unit){
    val p=LocalPortal.current
    val sindico=p.papel==Papel.SINDICO
    Cabecalho("Finanças",if(sindico)"Cobranças das unidades, pagamentos conferidos e despesas." else "Suas cobranças e os pagamentos registrados.")
    var totais by remember(p.cond,p.versao){mutableStateOf<List<Triple<String,String,String>>?>(null)}
    var falha by remember(p.cond,p.versao){mutableStateOf<String?>(null)}
    LaunchedEffect(p.cond,p.versao){
        try {
            val pagamentos=p.app.pagamentos.listar()
            val pagoPorCobranca=pagamentos.groupBy { it.cobrancaId }.mapValues { (_,itens)->itens.sumOf { it.valor } }
            val emAberto=p.app.cobrancas.listar().sumOf { (it.valor-(pagoPorCobranca[it.id] ?: 0.0)).coerceAtLeast(0.0) }
            totais=listOfNotNull(
                Triple(emAberto.moeda(),if(sindico)"A receber" else "Em aberto","cobrancas"),
                Triple(pagamentos.sumOf { it.valor }.moeda(),if(sindico)"Recebido" else "Pago","pagamentos"),
                if(p.modulo("despesas")==null)null
                else Triple(p.app.despesas.listar().filter { it.dataPagamento==null }.sumOf { it.valor }.moeda(),"Despesas a pagar","despesas"))
        } catch(e:CancellationException){throw e} catch(e:Exception){falha=e.mensagemAmigavel()}
    }
    falha?.let { Aviso(it,TipoAviso.ERRO);BotaoSecundario("Tentar novamente",{p.versao++}) }
    totais?.let { Grade(it,200){ (valor,rotulo,id)->Indicador(valor,rotulo,p.modulo(id)?.texto("icone") ?: "wallet"){ir(Destino(LISTA,id))} } }
    if(totais==null && falha==null)Carregamento()
    Secao("Lançamentos")
    Grade(listOf("cobrancas","pagamentos","despesas").mapNotNull(p::modulo),260){ m->Linha(m.texto("titulo"),"Consultar e registrar".takeIf { sindico } ?: "Consultar",m.texto("icone")){ir(Destino(LISTA,m.texto("id")))} }
}
