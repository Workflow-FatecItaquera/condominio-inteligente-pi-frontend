package org.example.condominio.portal

import org.example.condominio.presentation.components.mao
import org.example.condominio.presentation.screens.auth.AcessoLume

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
import org.example.condominio.domain.model.referenciaDeFoto

@Composable
fun PerfilPortal(ir:(Destino)->Unit){
    val p=LocalPortal.current;val me=p.me;val s=p.app.sessao
    var nome by remember(me){mutableStateOf(me.texto("nome"))};var tel by remember(me){mutableStateOf(me.texto("telefone"))}
    var foto by remember(me){mutableStateOf(me.texto("foto"))};var avisos by remember(me){mutableStateOf(me.texto("avisosAtivos")!="false")}
    var salvo by remember {mutableStateOf(false)}
    Pagina {
        Cabecalho("Meu perfil",me.texto("email"),p.papel?.titulo)
        Painel(Modifier.fillMaxWidth()){
            CampoTexto("Nome",nome,{nome=it;salvo=false});CampoTexto("Telefone",tel,{tel=it;salvo=false})
            if(me.texto("foto").isNotBlank())CampoTexto("Referência antiga de foto (texto)",foto,{foto=it;salvo=false})
            Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) { Checkbox(avisos,{avisos=it;salvo=false}, modifier = Modifier.mao());Text("Exibir avisos na tela inicial") }
            Enviar("Salvar perfil"){p.enviar(HttpMethod.Put,"/api/usuarios/me",mapOf("nome" to nome,"telefone" to tel,"foto" to foto,"avisosAtivos" to avisos.toString()));p.versao++;salvo=true}
            if(salvo)Text("Perfil atualizado.")
        }
        Painel(Modifier.fillMaxWidth()){
            FotoDoCadastro("/api/usuarios/me/foto",referenciaDeFoto(me.texto("fotoUrl").ifBlank{null},me.texto("fotoVersao")),me.texto("nome"),"Foto de perfil"){p.versao++}
        }
        SeletorCondominioAtivo()
        if(s.conta?.papeis.orEmpty().size>1)CampoSelecao("Perfil em uso",p.papel?.name.orEmpty(),s.conta!!.papeis.map { it.name to it.titulo },{s.selecionar(Papel.valueOf(it))})
        if(p.papel!=Papel.ADMIN)Linha("Vínculos e unidades","Consultar ou solicitar acesso","home"){ir(Destino(PRIMEIRO_ACESSO))}
        Linha("Segurança","Alterar minha senha","lock"){ir(Destino(SEGURANCA))}
        BotaoSecundario("Sair da conta",s::encerrar)
    }
}

@Composable
fun VinculoPortal(ir:(Destino)->Unit,voltar:()->Unit){
    val p=LocalPortal.current;var funcao by remember{mutableStateOf("MORADOR")};var busca by remember{mutableStateOf("")}
    var cond by remember{mutableStateOf("")};var unidade by remember(cond){mutableStateOf("")}
    val meus=p.me.lista("vinculos");val morador=funcao=="MORADOR"
    // Sem escolha explícita: quem tem pedido pendente ou recusado vê o acompanhamento; os demais, a busca.
    var buscando by remember{mutableStateOf<Boolean?>(null)};var avisar by remember{mutableStateOf(false)}
    val formulario=buscando ?: meus.all { it.texto("status")=="Aprovado" }
    Pagina{
        if(formulario) Cabecalho("Encontrar meu condomínio","Escolha o condomínio e peça para entrar como morador ou porteiro. O responsável analisa cada pedido.","Participar")
        else Cabecalho("Minhas solicitações","Acompanhe a situação dos seus pedidos e dos seus acessos.","Participar")
        if(!formulario){
            if(meus.isEmpty())Carregamento("Atualizando as suas solicitações…")
            meus.forEach { AcompanhamentoDoPedido(it){id->p.usarCondominio(id);ir(Destino(INICIO))} }
            BotaoSecundario("Atualizar situação",{buscando=false;p.versao++},Modifier.widthIn(max=360.dp))
            BotaoPrimario("Participar de outro condomínio",{cond="";busca="";buscando=true},modificador=Modifier.widthIn(max=360.dp))
        }else{
            if(meus.isNotEmpty())BotaoSecundario("Ver meus acessos e solicitações",{buscando=false},Modifier.widthIn(max=360.dp))
            CampoTexto("Buscar condomínio",busca,{busca=it;cond=""},"Nome, bairro ou cidade")
            Remoto("/api/primeiro-acesso/condominios?q=${busca.url()}"){d->
                val achados=d.objetos()
                if(achados.isEmpty())Text("Nenhum condomínio verificado encontrado.")
                else CampoSelecao("Condomínio",cond,achados.map{it.texto("id") to listOf(it.texto("nome"),it.texto("bairro"),it.texto("cidade")).filter(String::isNotBlank).joinToString(" · ")},{cond=it})
            }
            if(cond.isNotBlank()){
                CampoSelecao("Participar como",funcao,listOf("MORADOR" to "Morador","PORTARIA" to "Porteiro"),{funcao=it;unidade=""})
                if(morador)Remoto("/api/primeiro-acesso/condominios/$cond/apartamentos"){d->CampoSelecao("Apartamento",unidade,d.objetos().filterNot { item -> meus.any { it.texto("apartamentoId")==item.texto("id") && it.texto("status") in listOf("Aguardando","Aprovado") } }.map { it.texto("id") to it.texto("nome") },{unidade=it})}
            }
            Enviar("Enviar solicitação",cond.isNotBlank() && (!morador || unidade.isNotBlank())){
                p.enviar(HttpMethod.Post,"/api/vinculos",if(morador)mapOf("apartamentoId" to unidade) else mapOf("condominioId" to cond,"papel" to funcao))
                buscando=false;avisar=true;cond="";busca="";p.versao++
            }
            if(p.modulo("condominios")?.texto("criar")=="true")BotaoSecundario("Não encontrou? Cadastrar meu condomínio",{ir(Destino(FORMULARIO,"condominios"))},Modifier.widthIn(max=360.dp))
        }
    }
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
    Pagina { Cabecalho("Alterar senha","Após salvar, entre novamente com a nova senha.","Segurança")
        CampoTexto("Senha atual",atual,{atual=it},senha=true);CampoTexto("Nova senha",nova,{nova=it},"Pelo menos 8 caracteres",senha=true);CampoTexto("Confirmar senha",repetir,{repetir=it},senha=true)
        Enviar("Salvar nova senha",nova.length>=8 && nova==repetir && atual.isNotBlank()){
            p.enviar(HttpMethod.Put,"/api/usuarios/me/senha",mapOf("atual" to atual,"nova" to nova));p.app.sessao.encerrar()
        }
    }
}
@Composable
fun RecuperarTela(login:()->Unit){
    val p=LocalPortal.current;var email by remember{mutableStateOf("")};var codigo by remember{mutableStateOf("")};var senha by remember{mutableStateOf("")}
    var redefinir by remember{mutableStateOf(false)};var mensagem by remember{mutableStateOf("")}
    AcessoLume("Recuperar senha",if(redefinir)"Informe o código recebido por e-mail." else "Use o e-mail da sua conta.",false){
        if(mensagem.isNotBlank())Text(mensagem,color=CorFundo)
        if(redefinir){
            CampoTexto("Código",codigo,{codigo=it});CampoTexto("Nova senha",senha,{senha=it},"Pelo menos 8 caracteres",senha=true)
            Enviar("Redefinir senha",senha.length>=8 && codigo.isNotBlank()){p.enviar(HttpMethod.Post,"/auth/redefinir",mapOf("codigo" to codigo,"senha" to senha));login()}
        }else{
            CampoTexto("E-mail",email,{email=it})
            Enviar("Enviar código",email.isNotBlank()){mensagem=p.enviar(HttpMethod.Post,"/auth/recuperar",mapOf("email" to email)).jsonObject.texto("mensagem");redefinir=true}
            BotaoSecundario("Já recebi o código",{redefinir=true})
        }
        BotaoSecundario("Voltar ao login",login)
    }
}
@Composable
fun AgendaPortal(d:Destino,ir:(Destino)->Unit){
    var area by remember{mutableStateOf(d.areaId?.toString().orEmpty())}
    var data by remember{mutableStateOf(agora().date.toString())}
    Pagina{
        Cabecalho("Agenda dos espaços","Consulte os horários disponíveis antes de reservar.","Reservas")
        SeletorRemoto("Área comum",rota("areascomuns"),area,{area=it})
        CampoData("Dia da reserva",data,{data=it})
        if(area.isNotBlank() && runCatching{kotlinx.datetime.LocalDate.parse(data)}.isSuccess)
            Remoto("/api/areascomuns/$area/disponibilidade?data=${data.url()}"){dado->
                val obj=dado.jsonObject
                Text("Até ${obj.texto("duracaoMaxima")} h por reserva · ${obj.texto("antecedencia")} dia(s) de antecedência · ${obj.texto("limiteAtivas")} reserva(s) ativa(s).")
                Grade(obj.lista("horarios"),165){ h->
                    val livre=h.texto("livre")=="true";val i=h.texto("inicio");val f=h.texto("fim")
                    OutlinedButton(onClick={ir(Destino(FORMULARIO,"reservas",areaId=area.toLong(),inicio=i,fim=f))},enabled=livre, modifier = Modifier.mao(livre)){
                        Text(i.substringAfter('T').take(5)+" – "+f.substringAfter('T').take(5)+(if(livre)"" else " · "+h.texto("motivo")))
                    }
                }
                BotaoSecundario("Escolher outro período",{ir(Destino(FORMULARIO,"reservas",areaId=area.toLong()))})
            }
    }
}
