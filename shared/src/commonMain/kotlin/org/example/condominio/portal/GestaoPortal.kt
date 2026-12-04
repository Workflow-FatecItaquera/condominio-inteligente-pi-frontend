package org.example.condominio.portal

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import org.example.condominio.data.session.Papel
import org.example.condominio.navigation.*
import org.example.condominio.navigation.PaginaLume.*
import org.example.condominio.presentation.components.*

@Composable
fun GestaoPortal(d:Destino,ir:(Destino)->Unit){
    val p=LocalPortal.current
    Pagina{
        when(d.pagina){
            FINANCAS->{
                Cabecalho("Finanças")
                listOf("cobrancas","pagamentos","despesas").mapNotNull(p::modulo).forEach { m->Linha(m.texto("titulo"),"Consultar lançamentos",m.texto("icone")){ir(Destino(LISTA,m.texto("id")))} }
            }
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
