package org.example.condominio.portal

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import kotlinx.serialization.json.*
import org.example.condominio.navigation.*
import org.example.condominio.navigation.PaginaLume.*
import org.example.condominio.presentation.components.*
import org.example.condominio.data.session.Papel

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
                Cabecalho("Aprovações","Pedidos de ingresso de moradores e porteiros e, para a plataforma, condomínios a verificar.")
                if(p.papel==Papel.ADMIN)FiltroCondominio()
                Remoto("/api/aprovacoes"+p.filtro()){v->val itens=v.objetos();if(itens.isEmpty())Text("Nenhuma aprovação pendente.")
                    itens.forEach { e->Linha(e.texto("tituloExibicao"),p.modulo(e.texto("recurso"))?.texto("titulo").orEmpty(),"check"){ir(Destino(DETALHE,e.texto("recurso"),e.id()))} }}
            }
            ATIVIDADES->{
                // O servidor ainda não gera notificações.
                Cabecalho("Notificações")
                Remoto("/api/notificacoes"){v->if(v.objetos().isEmpty())Text("Nenhum evento registrado.")}
            }
            else->Unit
        }
    }
}
