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
        Cabecalho("Olá, ${p.me.texto("nome").substringBefore(' ')}.",
            "Sua conta está pronta. Entre num condomínio ou cadastre o seu.".takeIf { semCondominio })
        SeletorCondominioAtivo()
        if(semCondominio) {
            val pedido=links.any{it.texto("status")=="Aguardando"}
            val recusado=!pedido && links.any{it.texto("status")=="Recusado"}
            Destaque(if(pedido)"Aguardando aprovação" else if(recusado)"Pedido não aprovado" else "Encontre o seu condomínio",
                if(pedido || recusado)"Acompanhar solicitações" else "Encontrar condomínio",
                if(pedido)"Solicitação enviada" else if(recusado)"Solicitação recusada" else null){ir(Destino(PRIMEIRO_ACESSO))}
            Linha("Cadastrar meu condomínio","Você passa a ser o síndico e já pode organizar unidades e moradores","building"){ir(Destino(FORMULARIO,"condominios"))}
            Linha("Atualizar situação","Consultar a decisão sobre o pedido","refresh"){p.versao++}
            LinhasDeEquipamentos(ir)
            return@Pagina
        }
        when(p.papel){
            MORADOR -> if(unidade!=null) Destaque(unidade.texto("unidade"),"Ver detalhes","Minha unidade") {ir(Destino(DETALHE,"apartamentos",unidade.id("apartamentoId")))}
                else Destaque(if(links.any{it.texto("status")=="Aguardando"})"Vínculo em análise" else "Vincule sua unidade","Consultar vínculo"){ir(Destino(PRIMEIRO_ACESSO))}
            PORTARIA -> Destaque("Central de portaria","Abrir a central"){ir(Destino(CENTRAL_PORTARIA))}
            SINDICO -> Destaque("Solicitações de ingresso","Abrir aprovações"){ir(Destino(APROVACOES))}
            null -> {}
        }
        if(p.papel==MORADOR) {
            val acoes=listOfNotNull(
                Triple("Autorizar visita","pass","visitas").takeIf { p.modulo("visitas")?.texto("criar")=="true" },
                Triple("Cadastrar visitante","person","visitantes").takeIf { p.modulo("visitantes")?.texto("criar")=="true" },
                Triple("Relatar ocorrência","flag","ocorrencias").takeIf { p.modulo("ocorrencias")?.texto("criar")=="true" })
            if(acoes.isNotEmpty()) { Secao("Ações rápidas");Grade(acoes,230){ (titulo,icone,id)->AcaoRapida(titulo,icone){ir(Destino(FORMULARIO,id))} } }
        }
        if(p.papel!=PORTARIA && p.acessaPortaria) Linha("Central de portaria","Visitantes esperados, movimentações e portão","gate"){ir(Destino(CENTRAL_PORTARIA))}
        if(p.papel==PORTARIA && p.modulo("visitas")!=null) Linha("Validar credencial","Registrar a entrada pelo código da visita","pass"){ir(Destino(CREDENCIAL))}
        LinhasDeEquipamentos(ir)
        Remoto("/api/indicadores"+p.filtro()) { dados ->
            // O total de unidades do condomínio não diz nada ao morador.
            val numeros=dados.jsonObject.entries.filter { p.papel!=MORADOR || it.key!="Unidades" }
            if(numeros.isNotEmpty()) Secao("Resumo")
            Grade(numeros,200){ (k,v)->
                val destino=when(k){"Unidades"->Destino(LISTA,"apartamentos");"Aprovações pendentes"->Destino(APROVACOES)
                    "Encomendas na portaria"->Destino(LISTA,"encomendas");else->Destino(LISTA,"ocorrencias")}
                val icone=if(destino.pagina==APROVACOES)"check" else p.modulo(destino.servicoId)?.texto("icone") ?: "grid"
                Indicador(apresentar(k,v.jsonPrimitive.content),k,icone){ir(destino)}
            }
        }
        gruposDoPainel(p.papel).forEach { (titulo,ids)->
            val itens=ids.mapNotNull(p::modulo)
            if(itens.isNotEmpty()) { Secao(titulo);Grade(itens){ m->Atalho(m.texto("titulo"),m.texto("icone"),{ir(Destino(LISTA,m.texto("id")))}) } }
        }
        BotaoSecundario("Ver todos os serviços",{ir(Destino(SERVICOS))},Modifier.widthIn(max=360.dp))
    }
}

private fun gruposDoPainel(papel:org.example.condominio.data.session.Papel?):List<Pair<String,List<String>>> = when(papel){
    MORADOR->listOf("Meu dia a dia" to listOf("visitas","visitantes","reservas","encomendas"),"Condomínio e conta" to listOf("areascomuns","ocorrencias","cobrancas","condominios"))
    PORTARIA->listOf("Operação" to listOf("visitas","visitantes","encomendas","ocorrencias"),"Consulta" to listOf("apartamentos","membros"))
    SINDICO->listOf("Condomínio e pessoas" to listOf("condominios","apartamentos","vinculos","usuarios","membros","ocupacoes"),"Convivência" to listOf("areascomuns","reservas","ocorrencias"),
        "Portaria" to listOf("visitas","visitantes","encomendas"),"Financeiro" to listOf("cobrancas","pagamentos","despesas"))
    null->emptyList()
}

@Composable
private fun LinhasDeEquipamentos(ir:(Destino)->Unit){
    val p=LocalPortal.current
    if(p.gerenciaEquipamentos)Linha("Equipamentos","Associar e configurar o Lume Access","camera"){ir(Destino(EQUIPAMENTOS))}
}

@Composable
fun SeletorCondominioAtivo(){
    val p=LocalPortal.current;val lista=p.condominios;val ativo=p.condominioAtivo ?: return
    if(lista.size>1)CampoSelecao("Condomínio em uso",ativo.texto("id"),lista.map { it.texto("id") to it.texto("nome") },{ it.toLongOrNull()?.let(p::usarCondominio) })
    else Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
        Icone("building",CorTerracota,Modifier.size(18.dp));Text(ativo.texto("nome"),color=CorTexto,fontWeight=androidx.compose.ui.text.font.FontWeight.SemiBold)
    }
}

@Composable
fun ServicosPortal(ir:(Destino)->Unit){
    val p=LocalPortal.current
    val grupos=listOf("Convivência" to listOf("areascomuns","reservas","ocorrencias"),
        "Portaria" to listOf("visitantes","visitas","encomendas"),"Financeiro" to listOf("cobrancas","pagamentos","despesas"),
        "Cadastros" to listOf("condominios","apartamentos","usuarios","membros","ocupacoes","vinculos"))
    Pagina {
        Cabecalho("Central de serviços")
        if(p.acessaPortaria)Linha("Central de portaria","Visitantes esperados, movimentações e portão","gate"){ir(Destino(CENTRAL_PORTARIA))}
        LinhasDeEquipamentos(ir)
        grupos.forEach { (titulo,ids)->val itens=ids.mapNotNull(p::modulo)
            if(itens.isNotEmpty()){Secao(titulo);Grade(itens){m->Atalho(m.texto("titulo"),m.texto("icone"),{ir(Destino(LISTA,m.texto("id")))})}}
        }
        Linha("Participar de um condomínio","Solicitar e acompanhar pedidos","home"){ir(Destino(PRIMEIRO_ACESSO))}
        if(p.papel==SINDICO)Linha("Aprovações","Pedidos de moradores e porteiros","check"){ir(Destino(APROVACOES))}
        if(p.papel==PORTARIA && p.modulo("visitas")!=null)Linha("Validar credencial","Registrar entrada pelo código da visita","pass"){ir(Destino(CREDENCIAL))}
        if(p.modulo("cobrancas")!=null)Linha("Finanças","Cobranças, pagamentos e despesas","chart"){ir(Destino(FINANCAS))}
    }
}
