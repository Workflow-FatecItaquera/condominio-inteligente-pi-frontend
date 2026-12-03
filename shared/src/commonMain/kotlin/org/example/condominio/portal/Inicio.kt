package org.example.condominio.portal

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
    val semCondominio=p.papel==MORADOR && p.condominios.isEmpty()
    Pagina {
        Cabecalho(if(p.papel==ADMIN)"Plataforma Lume" else "Olá, ${p.me.texto("nome").substringBefore(' ')}.",
            when{semCondominio->"Sua conta está pronta. Entre num condomínio ou cadastre o seu."
                p.papel==PORTARIA->"Acompanhe o movimento da portaria."
                p.papel==MORADOR->"Sua vida no condomínio, num só lugar."
                p.papel==ADMIN->"Condomínios, contas e equipamentos da plataforma."
                else->"Acompanhe a gestão do condomínio."},p.papel?.titulo)
        SeletorCondominioAtivo()
        if(ativo?.texto("statusVerificacao")=="PENDENTE")Aviso("Condomínio cadastrado e aguardando verificação da plataforma: ainda não aparece na busca nem recebe pedidos.",TipoAviso.ATENCAO)
        if(semCondominio) {
            val pedido=links.any{it.texto("status")=="Aguardando"}
            val recusado=!pedido && links.any{it.texto("status")=="Recusado"}
            Destaque(if(pedido)"Solicitação enviada" else if(recusado)"Solicitação recusada" else "Primeiros passos",
                if(pedido)"Aguardando aprovação" else if(recusado)"Pedido não aprovado" else "Encontre o seu condomínio",
                if(pedido || recusado)"Acompanhar solicitações" else "Encontrar condomínio"){ir(Destino(PRIMEIRO_ACESSO))}
            Linha("Cadastrar meu condomínio","Você passa a ser o síndico; a plataforma verifica o cadastro","building"){ir(Destino(FORMULARIO,"condominios"))}
            Linha("Atualizar situação","Consultar a decisão sobre o pedido","refresh"){p.versao++}
            LinhasDeEquipamentos(ir)
            return@Pagina
        }
        when(p.papel){
            MORADOR -> if(unidade!=null) Destaque("Minha unidade",unidade.texto("unidade"),"Ver detalhes") {ir(Destino(DETALHE,"apartamentos",unidade.id("apartamentoId")))}
                else Destaque("Primeiro acesso",if(links.any{it.texto("status")=="Aguardando"})"Vínculo em análise" else "Vincule sua unidade","Consultar vínculo"){ir(Destino(PRIMEIRO_ACESSO))}
            PORTARIA -> if(p.acessaPortaria) Destaque("Controle de acesso","Central de portaria","Abrir a central"){ir(Destino(CENTRAL_PORTARIA))}
                else Destaque("Portaria","Encomendas do condomínio","Abrir encomendas"){ir(Destino(LISTA,"encomendas"))}
            SINDICO -> Destaque("Gestão local","Solicitações de ingresso","Abrir aprovações"){ir(Destino(APROVACOES))}
            else -> Destaque("Administração global","Condomínios e verificações","Consultar condomínios"){ir(Destino(LISTA,"condominios"))}
        }
        if(p.papel==MORADOR) {
            val acoes=listOfNotNull(
                Triple("Autorizar visita","pass","visitas").takeIf { p.modulo("visitas")?.texto("criar")=="true" },
                Triple("Cadastrar visitante","person","visitantes").takeIf { p.modulo("visitantes")?.texto("criar")=="true" },
                Triple("Relatar ocorrência","flag","ocorrencias").takeIf { p.modulo("ocorrencias")?.texto("criar")=="true" })
            if(acoes.isNotEmpty()) { Secao("O que você precisa agora?");Grade(acoes,230){ (titulo,icone,id)->AcaoRapida(titulo,icone){ir(Destino(FORMULARIO,id))} } }
        }
        if(p.papel!=PORTARIA && p.acessaPortaria) Linha("Central de portaria","Visitantes esperados, movimentações e portão","gate"){ir(Destino(CENTRAL_PORTARIA))}
        if(p.papel==PORTARIA && p.modulo("visitas")!=null) Linha("Validar credencial","Registrar a entrada pelo código da visita","pass"){ir(Destino(CREDENCIAL))}
        if(p.papel==ADMIN) Linha("Verificações","Condomínios e pedidos aguardando decisão","check"){ir(Destino(APROVACOES))}
        LinhasDeEquipamentos(ir)
        if(p.papel==ADMIN) FiltroCondominio()
        Remoto("/api/indicadores"+p.filtro()) { dados ->
            // O total de unidades do condomínio não diz nada ao morador.
            val numeros=dados.jsonObject.entries.filter { p.papel!=MORADOR || it.key!="Unidades" }
            if(numeros.isNotEmpty()) Secao("Agora")
            Grade(numeros,200){ (k,v)->
                val destino=when(k){"Contas ativas"->Destino(LISTA,"membros");"Condomínios"->Destino(LISTA,"condominios");"Unidades"->Destino(LISTA,"apartamentos")
                    "Aprovações pendentes"->Destino(APROVACOES);"Visitas autorizadas"->Destino(LISTA,"visitas");"Encomendas na portaria"->Destino(LISTA,"encomendas")
                    "Ocorrências abertas"->Destino(LISTA,"ocorrencias");else->Destino(FINANCAS)}
                val icone=when(destino.pagina){FINANCAS->"wallet";APROVACOES->"check";else->p.modulo(destino.servicoId)?.texto("icone") ?: if(destino.servicoId=="ocorrencias")"flag" else "grid"}
                Indicador(apresentar(k,v.jsonPrimitive.content),k,icone){ir(destino)}
            }
        }
        gruposDoPainel(p.papel).forEach { (titulo,ids)->
            val itens=ids.mapNotNull(p::modulo)
            if(itens.isNotEmpty()) { Secao(titulo);Grade(itens){ m->Atalho(m.texto("titulo"),m.texto("icone"),{ir(Destino(LISTA,m.texto("id")))}) } }
        }
        if(p.me.texto("avisosAtivos")!="false")Linha("Notificações","Atividades recentes do seu perfil","bell"){ir(Destino(ATIVIDADES))}
        BotaoSecundario("Ver todos os serviços",{ir(Destino(SERVICOS))},Modifier.widthIn(max=360.dp))
    }
}

/** Atalhos do início, agrupados pelas responsabilidades de cada perfil. O menu do servidor filtra o que aparece. */
private fun gruposDoPainel(papel:org.example.condominio.data.session.Papel?):List<Pair<String,List<String>>> = when(papel){
    MORADOR->listOf("Meu dia a dia" to listOf("visitas","visitantes","reservas","encomendas"),"Condomínio e conta" to listOf("areascomuns","ocorrencias","cobrancas","condominios"))
    PORTARIA->listOf("Operação" to listOf("visitas","visitantes","encomendas","ocorrencias"),"Consulta" to listOf("apartamentos","membros"))
    SINDICO->listOf("Pessoas e unidades" to listOf("vinculos","membros","ocupacoes","apartamentos","usuarios"),"Convivência" to listOf("areascomuns","reservas","ocorrencias"),
        "Portaria" to listOf("visitas","visitantes","encomendas"),"Financeiro" to listOf("cobrancas","pagamentos","despesas"))
    else->listOf("Plataforma" to listOf("condominios","usuarios","vinculos","membros","apartamentos"))
}

@Composable
private fun LinhasDeEquipamentos(ir:(Destino)->Unit){
    val p=LocalPortal.current
    if(p.gerenciaEquipamentos)Linha("Equipamentos","Ativar e configurar o Lume Access","camera"){ir(Destino(EQUIPAMENTOS))}
    if(p.administraPlataforma)Linha("Equipamentos da plataforma","Registrar, liberar e diagnosticar","camera"){ir(Destino(PLATAFORMA_IOT))}
}

/** Quem participa de mais de um condomínio escolhe qual está usando. */
@Composable
fun SeletorCondominioAtivo(){
    val p=LocalPortal.current;val lista=p.condominios;val ativo=p.condominioAtivo ?: return
    if(lista.size>1)CampoSelecao("Condomínio em uso",ativo.texto("id"),lista.map { it.texto("id") to it.texto("nome") },{ it.toLongOrNull()?.let(p::usarCondominio) })
    else Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
        Icone("building",CorTerracota,Modifier.size(18.dp));Text(ativo.texto("nome"),color=CorTexto,fontWeight=androidx.compose.ui.text.font.FontWeight.SemiBold)
    }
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
