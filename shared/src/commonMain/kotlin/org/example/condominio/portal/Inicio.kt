package org.example.condominio.portal

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import kotlinx.serialization.json.*
import org.example.condominio.data.session.Papel.*
import org.example.condominio.navigation.*
import org.example.condominio.navigation.PaginaLume.*
import org.example.condominio.presentation.components.*

@Composable
fun InicioPortal(ir:(Destino)->Unit){
    val p=LocalPortal.current
    val links=p.me.lista("vinculos")
    val ativo=p.condominioAtivo
    val unidade=links.firstOrNull { it.texto("status")=="Aprovado" && it.id("condominioId")==ativo?.id() && it.id("apartamentoId")!=null }
    Pagina {
        Cabecalho(if(p.papel==ADMIN)"Administração geral" else "Olá, ${p.me.texto("nome").substringBefore(' ')}.",
            when(p.papel){PORTARIA->"Acompanhe o movimento da portaria.";MORADOR->"Acompanhe a rotina da sua unidade.";else->"Acompanhe a gestão do condomínio."},p.papel?.titulo)
        SeletorCondominioAtivo()
        if(ativo?.texto("statusVerificacao")=="PENDENTE")Text("Este condomínio aguarda verificação: ainda não aparece na busca nem recebe pedidos.")
        when(p.papel){
            MORADOR -> if(unidade!=null) Destaque("Sua unidade",unidade.texto("unidade"),unidade.texto("condominio")) {ir(Destino(DETALHE,"apartamentos",unidade.id("apartamentoId")))}
                else Destaque("Primeiro acesso",if(links.any{it.texto("status")=="Aguardando"})"Vínculo em análise" else "Vincule sua unidade","Consultar vínculo"){ir(Destino(PRIMEIRO_ACESSO))}
            PORTARIA -> if(p.acessaPortaria) Destaque("Controle de acesso","Central de portaria","Visitantes, movimentações e portão"){ir(Destino(CENTRAL_PORTARIA))}
                else Destaque("Portaria","Encomendas do condomínio","Abrir encomendas"){ir(Destino(LISTA,"encomendas"))}
            SINDICO -> Destaque("Gestão local","Solicitações em análise","Abrir aprovações"){ir(Destino(APROVACOES))}
            else -> Destaque("Administração","Tudo sob o seu cuidado.","Consultar condomínios"){ir(Destino(LISTA,"condominios"))}
        }
        if(p.papel!=PORTARIA && p.acessaPortaria) Linha("Central de portaria","Visitantes esperados, movimentações e portão","gate"){ir(Destino(CENTRAL_PORTARIA))}
        LinhasDeEquipamentos(ir)
        if(p.papel==MORADOR && p.condominios.isEmpty()) {
            Linha("Cadastrar meu condomínio","Você passa a ser o síndico; a plataforma verifica o cadastro","building"){ir(Destino(FORMULARIO,"condominios"))}
            Linha("Atualizar situação","Consultar a decisão sobre o pedido","link"){p.versao++}
            return@Pagina
        }
        if(p.papel==ADMIN) FiltroCondominio()
        Remoto("/api/indicadores"+p.filtro()) { dados ->
            Grade(dados.jsonObject.entries.toList(),170){ (k,v)->
                val destino=when(k){"Contas ativas"->Destino(LISTA,"membros");"Condomínios"->Destino(LISTA,"condominios");"Unidades"->Destino(LISTA,"apartamentos")
                    "Aprovações pendentes"->Destino(APROVACOES);"Visitas autorizadas"->Destino(LISTA,"visitas");"Encomendas na portaria"->Destino(LISTA,"encomendas")
                    "Ocorrências abertas"->Destino(LISTA,"ocorrencias");else->Destino(FINANCAS)}
                Atalho(apresentar(k,v.jsonPrimitive.content),if(destino.pagina==FINANCAS)"wallet" else "grid",{ir(destino)},k)
            }
        }
        Secao("Acesso rápido")
        val atalhos=when(p.papel){MORADOR->listOf("visitas","visitantes","reservas","areascomuns","encomendas","ocorrencias","cobrancas","condominios");PORTARIA->listOf("visitas","visitantes","encomendas","apartamentos","membros","ocorrencias")
            SINDICO->listOf("vinculos","membros","ocupacoes","apartamentos","areascomuns","reservas","ocorrencias","encomendas","visitas","visitantes","cobrancas","pagamentos","despesas","usuarios");else->listOf("condominios","usuarios","apartamentos","vinculos","membros")}
        Grade(atalhos.mapNotNull(p::modulo)){ m->Atalho(m.texto("titulo"),m.texto("icone"),{ir(Destino(LISTA,m.texto("id")))}) }
        if(p.me.texto("avisosAtivos")!="false")Linha("Notificações","Atividades recentes do seu perfil","bell"){ir(Destino(ATIVIDADES))}
        BotaoSecundario("Ver todos os serviços",{ir(Destino(SERVICOS))})
    }
}

@Composable
private fun LinhasDeEquipamentos(ir:(Destino)->Unit){
    val p=LocalPortal.current
    if(p.gerenciaEquipamentos)Linha("Equipamentos","Ativar e configurar o Lumen Access","camera"){ir(Destino(EQUIPAMENTOS))}
    if(p.administraPlataforma)Linha("Equipamentos da plataforma","Registrar, liberar e diagnosticar","camera"){ir(Destino(PLATAFORMA_IOT))}
}

/** Quem participa de mais de um condomínio escolhe qual está usando. */
@Composable
fun SeletorCondominioAtivo(){
    val p=LocalPortal.current;val lista=p.condominios;val ativo=p.condominioAtivo ?: return
    if(lista.size>1)CampoSelecao("Condomínio em uso",ativo.texto("id"),lista.map { it.texto("id") to it.texto("nome") },{ it.toLongOrNull()?.let(p::usarCondominio) })
    else Text(ativo.texto("nome"),color=CorTextoSecundario)
}

@Composable
fun FiltroCondominio(){
    val p=LocalPortal.current
    SeletorRemoto("Filtrar por condomínio",rota("condominios"),p.cond?.toString().orEmpty(),{p.cond=it.toLongOrNull()},limpar=true)
}

@Composable
fun ServicosPortal(ir:(Destino)->Unit){
    val p=LocalPortal.current
    val grupos=listOf("Convivência" to listOf("areascomuns","reservas","manutencoes","ocorrencias","suportes","comunicados"),
        "Portaria" to listOf("visitantes","visitas","encomendas"),"Financeiro" to listOf("cobrancas","pagamentos","despesas"),
        "Cadastros" to listOf("condominios","apartamentos","membros","ocupacoes","usuarios","vinculos","veiculos","dependentes","pets"),
        "Governança" to listOf("politicas","paginas","site"))
    Pagina {
        Cabecalho("Central de serviços",categoria=p.papel?.titulo)
        if(p.papel==ADMIN)FiltroCondominio()
        if(p.acessaPortaria)Linha("Central de portaria","Visitantes esperados, movimentações e portão","gate"){ir(Destino(CENTRAL_PORTARIA))}
        LinhasDeEquipamentos(ir)
        grupos.forEach { (titulo,ids)->val itens=ids.mapNotNull(p::modulo)
            if(itens.isNotEmpty()){Secao(titulo);Grade(itens){m->Atalho(m.texto("titulo"),m.texto("icone"),{ir(Destino(LISTA,m.texto("id")))})}}
        }
        if(p.papel!=ADMIN)Linha("Participar de um condomínio","Solicitar e acompanhar pedidos","home"){ir(Destino(PRIMEIRO_ACESSO))}
        if(p.papel in listOf(SINDICO,ADMIN))Linha("Aprovações","Pedidos de acesso e verificações","check"){ir(Destino(APROVACOES))}
        if(p.papel in listOf(PORTARIA,ADMIN) && p.modulo("visitas")!=null)Linha("Validar credencial","Registrar entrada pelo código da visita","pass"){ir(Destino(CREDENCIAL))}
        if(p.modulo("cobrancas")!=null)Linha("Resumo financeiro","Cobranças, recebimentos e saldo","chart"){ir(Destino(FINANCAS))}
        if(p.papel in listOf(SINDICO,ADMIN))Linha("Entidades e regras","Consultar regras dos serviços","grid"){ir(Destino(REGRAS))}
    }
}
