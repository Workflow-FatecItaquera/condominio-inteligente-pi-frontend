package org.example.condominio.portal

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.ktor.http.HttpMethod
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.*
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.data.session.Papel
import org.example.condominio.domain.model.referenciaDeFoto
import org.example.condominio.navigation.*
import org.example.condominio.navigation.PaginaLume.*
import org.example.condominio.presentation.components.*
import org.example.condominio.presentation.screens.auth.*

@Composable
fun PerfilPortal(ir:(Destino)->Unit){
    val p=LocalPortal.current;val me=p.me;val s=p.app.sessao
    var nome by remember(me){mutableStateOf(me.texto("nome"))};var tel by remember(me){mutableStateOf(me.texto("telefone"))}
    var salvo by remember {mutableStateOf(false)}
    Pagina {
        Cabecalho("Meu perfil",me.texto("email"))
        Painel(Modifier.fillMaxWidth()){
            CampoTexto("Nome",nome,{nome=it;salvo=false});CampoTexto("Telefone",tel,{tel=it;salvo=false})
            Enviar("Salvar perfil"){p.enviar(HttpMethod.Put,"/api/usuarios/me",mapOf("nome" to nome,"telefone" to tel));p.versao++;salvo=true}
            if(salvo)Text("Perfil atualizado.")
        }
        Painel(Modifier.fillMaxWidth()){
            FotoDoCadastro("/api/usuarios/me/foto",referenciaDeFoto(me.texto("fotoUrl").ifBlank{null},me.texto("fotoVersao")),me.texto("nome"),"Foto de perfil"){p.versao++}
        }
        SeletorCondominioAtivo()
        if(s.conta?.papeis.orEmpty().size>1)CampoSelecao("Perfil em uso",p.papel?.name.orEmpty(),s.conta!!.papeis.map { it.name to it.titulo },{s.selecionar(Papel.valueOf(it))})
        if(p.condominios.isNotEmpty())Linha("Meus condomínios","Trocar de condomínio ou adicionar outro","building"){ir(Destino(PRIMEIRO_ACESSO,perfil="MEUS"))}
        Linha("Vínculos e unidades","Consultar ou solicitar acesso","home"){ir(Destino(PRIMEIRO_ACESSO))}
        Linha("Segurança","Alterar minha senha","lock"){ir(Destino(SEGURANCA))}
        BotaoSecundario("Sair da conta",s::encerrar)
    }
}

private enum class Etapa { COMECAR, MEUS, ACOMPANHAR, FORMULARIO }

/**
 * Jornada de ingresso, escolhida por [perfil] (campo do Destino, só uma intenção de tela):
 * "COMECAR" = Como deseja começar?; "MEUS" = Meus condomínios; "MORADOR"/"PORTARIA" = pedido direto;
 * nulo = acompanhamento, ou Como deseja começar? quando a conta ainda não tem pedido algum.
 * Nada aqui concede acesso: só o servidor aprova, e só um acesso aprovado abre o condomínio.
 */
@Composable
fun VinculoPortal(ir:(Destino)->Unit,voltar:()->Unit,perfil:String?=null){
    val p=LocalPortal.current;val escopo=rememberCoroutineScope()
    val meus=p.me.lista("vinculos")
    var etapa by remember(perfil){mutableStateOf(when(perfil){
        "MEUS"->Etapa.MEUS;"COMECAR"->Etapa.COMECAR;"MORADOR","PORTARIA"->Etapa.FORMULARIO
        else->if(meus.isEmpty())Etapa.COMECAR else Etapa.ACOMPANHAR })}
    var funcao by remember(perfil){mutableStateOf(if(perfil=="PORTARIA")"PORTARIA" else "MORADOR")}
    var veioDaEscolha by remember{mutableStateOf(false)}
    var anterior by remember{mutableStateOf<Etapa?>(null)}
    var busca by remember{mutableStateOf("")};var termo by remember{mutableStateOf("")}
    var cond by remember{mutableStateOf("")};var unidade by remember(cond){mutableStateOf("")}
    var enviando by remember{mutableStateOf(false)};var erroEnvio by remember{mutableStateOf<String?>(null)}
    var atualizando by remember{mutableStateOf(false)};var resultado by remember{mutableStateOf<ResultadoDaAtualizacao?>(null)}
    var avisar by remember{mutableStateOf(false)}
    // A busca só vai ao servidor depois de uma pausa na digitação.
    LaunchedEffect(busca){ if(busca.isNotEmpty())delay(350);termo=busca }
    val abrir:(Long)->Unit={id->p.usarCondominio(id);ir(Destino(INICIO))}
    val morador=funcao=="MORADOR"

    fun irPara(nova:Etapa){anterior=etapa;etapa=nova}
    fun escolher(papel:String){funcao=papel;veioDaEscolha=true;cond="";busca="";termo="";etapa=Etapa.FORMULARIO}
    fun atualizar(){
        if(atualizando)return
        atualizando=true;resultado=null
        val antes=p.me.lista("vinculos")
        escopo.launch{
            try{p.carregar();resultado=resumoDaAtualizacao(antes,p.me.lista("vinculos"))}
            catch(e:CancellationException){throw e}
            catch(e:Exception){resultado=ResultadoDaAtualizacao(e.mensagemAmigavel(),TipoAviso.ERRO)}
            finally{atualizando=false}
        }
    }
    fun enviar(){
        if(enviando)return
        enviando=true
        escopo.launch{
            try{
                p.enviar(HttpMethod.Post,"/api/vinculos",if(morador)mapOf("apartamentoId" to unidade) else mapOf("condominioId" to cond,"papel" to "PORTARIA"))
                // O pedido já foi aceito: se só a releitura falhar, a navegação principal tenta de novo.
                try{p.carregar()}catch(e:CancellationException){throw e}catch(e:Exception){p.versao++}
                cond="";busca="";termo="";resultado=null;etapa=Etapa.ACOMPANHAR;avisar=true
            }catch(e:CancellationException){throw e}
            catch(e:Exception){erroEnvio=e.mensagemDoIngresso()}
            finally{enviando=false}
        }
    }

    when(etapa){
        Etapa.COMECAR->{
            val retorno=anterior
            ComoDesejaComecar({escolher("MORADOR")},{escolher("PORTARIA")},{ir(Destino(FORMULARIO,"condominios"))},
                aoVoltar=retorno?.let { destino->{etapa=destino} })
        }
        Etapa.MEUS->{
            val itens=condominiosDoAcesso(p.me)
            if(itens.isEmpty())ComoDesejaComecar({escolher("MORADOR")},{escolher("PORTARIA")},{ir(Destino(FORMULARIO,"condominios"))})
            else MeusCondominios(itens,p.app.sessao.condominio,abrir,{irPara(Etapa.COMECAR)},{irPara(Etapa.ACOMPANHAR)})
        }
        Etapa.ACOMPANHAR->Pagina{
            Cabecalho("Minhas solicitações","Acompanhe os pedidos de ingresso e abra os condomínios já aprovados.")
            if(meus.isEmpty())Aviso("Você ainda não enviou nenhuma solicitação.",TipoAviso.INFORMACAO)
            meus.forEach { AcompanhamentoDoPedido(it,abrir) }
            resultado?.let { Aviso(it.texto,it.tipo) }
            BotaoSecundario(if(atualizando)"Atualizando…" else "Atualizar situação",{atualizar()},Modifier.widthIn(max=360.dp))
            BotaoPrimario("Participar de outro condomínio",{irPara(Etapa.COMECAR)},modificador=Modifier.widthIn(max=360.dp))
        }
        Etapa.FORMULARIO->Pagina{
            Cabecalho(if(morador)"Participar como morador" else "Participar como porteiro",
                if(morador)"Busque o condomínio, escolha a sua unidade e envie o pedido. O responsável analisa cada solicitação."
                else "Busque o condomínio onde trabalha e envie o pedido. Porteiros não informam apartamento.")
            CampoTexto("Buscar condomínio",busca,{busca=it;cond=""},"Nome, bairro ou cidade")
            Remoto("/api/primeiro-acesso/condominios?q=${termo.url()}"){d->
                val achados=d.objetos()
                if(achados.isEmpty())Text("Nenhum condomínio encontrado com esse nome.")
                else CampoSelecao("Condomínio",cond,achados.map{it.texto("id") to listOf(it.texto("nome"),it.texto("bairro"),it.texto("cidade")).filter(String::isNotBlank).joinToString(" · ")},{cond=it})
            }
            if(cond.isNotBlank()){
                if(!veioDaEscolha&&perfil!="MORADOR"&&perfil!="PORTARIA")CampoSelecao("Participar como",funcao,listOf("MORADOR" to "Morador","PORTARIA" to "Porteiro"),{funcao=it;unidade=""})
                if(morador)Remoto("/api/primeiro-acesso/condominios/$cond/apartamentos"){d->CampoSelecao("Apartamento",unidade,d.objetos().filterNot { item -> meus.any { it.texto("apartamentoId")==item.texto("id") && it.texto("status") in listOf("Aguardando","Aprovado") } }.map { it.texto("id") to it.texto("nome") },{unidade=it})}
            }
            BotaoPrimario(if(enviando)"Enviando…" else "Solicitar ingresso",{enviar()},cond.isNotBlank() && (!morador || unidade.isNotBlank()) && !enviando,Modifier.widthIn(max=360.dp))
            BotaoSecundario("Voltar",{if(veioDaEscolha)etapa=Etapa.COMECAR else voltar()},Modifier.widthIn(max=360.dp))
        }
    }
    erroEnvio?.let { MensagemDialogo("Não foi possível enviar o pedido",it,{erroEnvio=null}) }
    if(avisar)MensagemDialogo("Solicitação enviada!","O responsável pelo condomínio analisará seu pedido de ingresso. Você poderá acessar os recursos do condomínio após a aprovação.",{avisar=false},"Acompanhar solicitação")
}

/** Situação real informada pelo servidor; só um acesso aprovado abre o condomínio. */
@Composable
private fun AcompanhamentoDoPedido(v:LinhaJson,abrir:(Long)->Unit){
    val situacao=v.texto("status")
    val papeis=v.strings("papeis").joinToString(", "){ when(it){"PORTARIA"->"Porteiro";"MORADOR"->"Morador";"SINDICO"->"Síndico";else->it} }
    Painel(Modifier.fillMaxWidth()){
        Secao(v.texto("condominio"))
        Text(listOf(papeis,v.texto("unidade").takeIf { it!="Portaria" }.orEmpty()).filter(String::isNotBlank).joinToString(" · "),color=CorTextoSecundario)
        when(situacao){
            "Aguardando"->Aviso("Aguardando aprovação",TipoAviso.ATENCAO)
            "Aprovado"->Aviso("Aprovada",TipoAviso.CONFIRMACAO)
            "Recusado"->Aviso("Recusada",TipoAviso.ERRO)
            else->Aviso(situacao,TipoAviso.INFORMACAO)
        }
        val id=v.id("condominioId")
        val p=LocalPortal.current
        if(situacao=="Aprovado" && p.condominios.any { it.id()==id })BotaoSecundario("Abrir este condomínio",{id?.let(abrir)},Modifier.widthIn(max=360.dp))
    }
}

@Composable
fun SenhaPortal(){
    val p=LocalPortal.current;var atual by remember{mutableStateOf("")};var nova by remember{mutableStateOf("")};var repetir by remember{mutableStateOf("")}
    Pagina { Cabecalho("Alterar senha","Após salvar, entre novamente com a nova senha.")
        CampoTexto("Senha atual",atual,{atual=it},senha=true);CampoTexto("Nova senha",nova,{nova=it},"Pelo menos 8 caracteres",senha=true);CampoTexto("Confirmar senha",repetir,{repetir=it},senha=true)
        Enviar("Salvar nova senha",nova.length>=8 && nova==repetir && atual.isNotBlank()){
            p.enviar(HttpMethod.Put,"/api/usuarios/me/senha",mapOf("atual" to atual,"nova" to nova));p.app.sessao.encerrar()
        }
    }
}
