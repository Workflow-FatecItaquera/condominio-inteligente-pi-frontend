package org.example.condominio.portal

import org.example.condominio.presentation.components.mao
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.ktor.http.HttpMethod
import kotlinx.serialization.json.*
import org.example.condominio.navigation.*
import org.example.condominio.navigation.PaginaLume.*
import org.example.condominio.presentation.components.*
import org.example.condominio.data.session.Papel

@Composable
fun GestaoPortal(d:Destino,ir:(Destino)->Unit){
    val p=LocalPortal.current;var pagina by remember(d,p.cond){mutableIntStateOf(0)}
    Pagina{
        when(d.pagina){
            FINANCAS->{
                Cabecalho("Resumo financeiro",categoria=p.papel?.titulo)
                if(p.papel==Papel.ADMIN)FiltroCondominio()
                Remoto("/api/indicadores"+p.filtro()){v->
                    Grade(v.jsonObject.entries.filter{it.key in listOf("Saldo a receber","Total cobrado","Total recebido","Despesas pagas")}) { (k,num)->
                        val destino=when(k){"Despesas pagas"->"despesas";"Total recebido"->"pagamentos";else->"cobrancas"}
                        Atalho(apresentar(k,num.jsonPrimitive.content),"wallet",{ir(Destino(LISTA,destino))},k)
                    }
                }
                listOf("cobrancas","pagamentos","despesas").mapNotNull(p::modulo).forEach { m->Linha(m.texto("titulo"),"Consultar lançamentos",m.texto("icone")){ir(Destino(LISTA,m.texto("id")))} }
            }
            APROVACOES->{
                Cabecalho("Aprovações","Pedidos de ingresso de moradores e porteiros, e reservas aguardando análise. Cada pedido mostra quem pede e a unidade ou portaria.")
                if(p.papel==Papel.ADMIN)FiltroCondominio()
                Remoto("/api/aprovacoes"+p.filtro()){v->val itens=v.objetos();if(itens.isEmpty())Text("Nenhuma aprovação pendente.")
                    itens.forEach { e->Linha(e.texto("tituloExibicao"),p.modulo(e.texto("recurso"))?.texto("titulo").orEmpty(),"check"){ir(Destino(DETALHE,e.texto("recurso"),e.id()))} }}
            }
            PERMISSOES->{
                var papel by remember{mutableStateOf("MORADOR")};Cabecalho("Permissões por perfil","As alterações valem para as próximas operações do perfil.","Governança")
                CampoSelecao("Perfil",papel,Papel.entries.filter { it!=Papel.ADMIN }.map {it.name to it.titulo},{papel=it})
                Remoto("/api/governanca/permissoes"){v->
                    v.objetos().filter { it.texto("papel")==papel && it.texto("maximo")!="-" }.forEach { e->
                        key(papel,e.texto("recurso"),e.texto("nivel")){
                            var nivel by remember{mutableStateOf(e.texto("nivel"))}
                            Painel(Modifier.fillMaxWidth()){
                                CampoSelecao(e.texto("titulo"),nivel,listOf("-" to "Sem acesso","R" to "Consultar")+if(e.texto("maximo")=="G")listOf("G" to "Consultar e agir") else emptyList(),{nivel=it})
                                if(nivel!=e.texto("nivel"))Enviar("Salvar permissão"){p.enviar(HttpMethod.Put,"/api/governanca/permissoes/$papel/${e.texto("recurso")}",mapOf("nivel" to nivel));p.versao++}
                            }
                        }
                    }
                }
            }
            CREDENCIAL->{
                var codigo by remember{mutableStateOf("")};var retorno by remember{mutableStateOf("")}
                Cabecalho("Validar credencial","Informe o código apresentado pelo visitante.","Portaria")
                CampoTexto("Código da visita",codigo,{codigo=it;retorno=""})
                Enviar("Validar e registrar entrada",codigo.isNotBlank()){
                    val e=p.enviar(HttpMethod.Post,"/api/portaria/validar",mapOf("codigo" to codigo)).jsonObject
                    retorno="Entrada registrada · "+e.texto("nome");codigo="";p.versao++
                };if(retorno.isNotBlank())Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
                    MascoteLume(Expressao.FELIZ,Modifier.size(42.dp,56.dp));Text(retorno)
                }
            }
            HISTORICO,ATIVIDADES->{
                val avisos=d.pagina==ATIVIDADES
                Cabecalho(if(avisos)"Notificações" else "Histórico administrativo")
                if(!avisos && d.id==null && p.papel==Papel.ADMIN)FiltroCondominio()
                val path=if(avisos)"/api/notificacoes?pagina=$pagina" else "/api/auditoria?pagina=$pagina"+(d.id?.let{"&registroId=$it&recurso=${d.servicoId}"} ?: p.filtro("&"))
                Remoto(path){v->val itens=v.objetos();if(itens.isEmpty())Text("Nenhum evento registrado.")
                    itens.forEach { e->
                        Painel(Modifier.fillMaxWidth()){
                            Secao(nome(e.texto("acao")));Text("${p.modulo(e.texto("recurso"))?.texto("titulo") ?: e.texto("recurso")} #${e.texto("registroId")} · ${e.texto("ator")}")
                            Text(e.texto("quando").replace('T',' ').take(19),color=CorTextoSecundario)
                            if(avisos){
                                if(e.texto("lido")!="true")Enviar("Marcar como lido"){p.enviar(HttpMethod.Put,"/api/notificacoes/${e.texto("id")}/leitura");p.versao++}
                                TextButton(onClick={ir(Destino(DETALHE,e.texto("recurso"),e.id("registroId")))}, modifier = Modifier.mao()){Text("Abrir registro")}
                            }
                        }
                    };if(pagina>0 || itens.size==30)Paginador(pagina,itens.size==30,{pagina=it})
                }
            }
            else->Unit
        }
    }
}
