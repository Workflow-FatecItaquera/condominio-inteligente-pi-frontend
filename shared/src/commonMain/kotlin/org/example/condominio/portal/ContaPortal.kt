package org.example.condominio.portal

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import org.example.condominio.util.nomeDePessoaValido

@Composable
fun PerfilPortal(ir:(Destino)->Unit){
    val p=LocalPortal.current;val me=p.me;val s=p.app.sessao
    var nome by remember(me){mutableStateOf(me.texto("nome"))};var tel by remember(me){mutableStateOf(me.texto("telefone").filter(Char::isDigit))}
    val erroDoNome="Informe o nome com 3 a 100 letras.".takeIf { !nomeDePessoaValido(nome) && nome!=me.texto("nome") }
    // Um telefone antigo, gravado com outro tamanho, não impede a pessoa de corrigir o nome.
    val erroDoTelefone="Informe o DDD e o número, com 10 ou 11 dígitos.".takeIf { tel.isNotEmpty() && tel.length !in 10..11 && tel!=me.texto("telefone").filter(Char::isDigit) }
    var salvo by remember {mutableStateOf(false)}
    Pagina {
        Cabecalho("Meu perfil",me.texto("email"))
        DuasColunas(principal={
            Painel(Modifier.fillMaxWidth()){
                Secao("Dados pessoais")
                CampoNomeDePessoa("Nome",nome,{nome=it;salvo=false},erro=erroDoNome)
                CampoTelefone("Telefone (opcional)",tel,{tel=it;salvo=false},erro=erroDoTelefone)
                Enviar("Salvar perfil",nome.isNotBlank() && erroDoNome==null && erroDoTelefone==null){p.enviar(HttpMethod.Put,"/api/usuarios/me",mapOf("nome" to nome.trim(),"telefone" to tel));p.versao++;salvo=true}
                if(salvo)Aviso("Perfil atualizado.",TipoAviso.CONFIRMACAO)
            }
            Painel(Modifier.fillMaxWidth()){
                Secao("Fotografia")
                FotoDoCadastro("/api/usuarios/me/foto",referenciaDeFoto(me.texto("fotoUrl").ifBlank{null},me.texto("fotoVersao")),me.texto("nome"),"Foto de perfil"){p.versao++}
            }
        },lateral={
            Painel(Modifier.fillMaxWidth()){
                Secao("Acesso em uso")
                val ativo=p.condominioAtivo
                if(ativo==null)Text("Você ainda não participa de um condomínio.",color=CorTextoSecundario,fontSize=13.sp)
                else {
                    Text(ativo.texto("nome"),color=CorTexto,fontWeight=FontWeight.Bold,fontSize=16.sp)
                    Text(listOfNotNull(p.papel?.titulo,p.unidadeAtiva).joinToString(", "),color=CorTextoSecundario,fontSize=13.sp)
                }
                if(s.conta?.papeis.orEmpty().size>1)CampoSelecao("Perfil em uso",p.papel?.name.orEmpty(),s.conta!!.papeis.map { it.name to it.titulo },{s.selecionar(Papel.valueOf(it))})
                if(p.condominios.isNotEmpty())Linha("Meus condomínios","Trocar de condomínio ou adicionar outro","building"){ir(Destino(PRIMEIRO_ACESSO,perfil="MEUS"))}
                Linha("Vínculos e unidades","Consultar ou solicitar acesso","home"){ir(Destino(PRIMEIRO_ACESSO))}
            }
            Painel(Modifier.fillMaxWidth()){
                Secao("Segurança")
                Linha("Alterar minha senha","Depois de trocar, é preciso entrar de novo","lock"){ir(Destino(SEGURANCA))}
                BotaoSecundario("Sair da conta",s::encerrar)
            }
        })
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
    val pendentes=meus.filter { it.texto("status")!="Aprovado" }
    var etapa by remember(perfil){mutableStateOf(when(perfil){
        "MEUS"->Etapa.MEUS;"COMECAR"->Etapa.COMECAR;"MORADOR","PORTARIA"->Etapa.FORMULARIO
        else->if(meus.isEmpty())Etapa.COMECAR else Etapa.ACOMPANHAR })}
    var funcao by remember(perfil){mutableStateOf(if(perfil=="PORTARIA")"PORTARIA" else "MORADOR")}
    var veioDaEscolha by remember{mutableStateOf(false)}
    var anterior by remember{mutableStateOf<Etapa?>(null)}
    var atualizando by remember{mutableStateOf(false)};var resultado by remember{mutableStateOf<ResultadoDaAtualizacao?>(null)}
    var avisar by remember{mutableStateOf(false)}
    val abrir:(Long)->Unit={id->p.usarCondominio(id);ir(Destino(INICIO))}

    fun irPara(nova:Etapa){anterior=etapa;etapa=nova}
    fun escolher(papel:String){funcao=papel;veioDaEscolha=true;etapa=Etapa.FORMULARIO}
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

    @Composable
    fun comoComecar(aoVoltar:(()->Unit)?)=ComoDesejaComecar(
        {escolher("MORADOR")},{escolher("PORTARIA")},{ir(Destino(FORMULARIO,"condominios"))},
        {ir(Destino(PERFIL))},p.app.sessao::encerrar,aoVoltar)

    @Composable
    fun pedidos(lista:List<LinhaJson>){
        lista.takeIf { it.isNotEmpty() }?.let { itens->
            Grade(itens,320){ pedido->AcompanhamentoDoPedido(pedido,abrir){ escolher(if("PORTARIA" in pedido.strings("papeis"))"PORTARIA" else "MORADOR") } }
        }
        resultado?.let { Aviso(it.texto,it.tipo) }
        BotaoSecundario(if(atualizando)"Atualizando…" else "Atualizar situação",{atualizar()},Modifier.widthIn(max=360.dp))
    }

    when(etapa){
        Etapa.COMECAR->{
            val retorno=anterior
            comoComecar(when{ retorno!=null->{ { etapa=retorno } }; p.condominios.isNotEmpty()->voltar; else->null })
        }
        Etapa.MEUS->{
            val itens=condominiosDoAcesso(p.me)
            if(itens.isEmpty() && meus.isEmpty())comoComecar(null)
            else MeusCondominios(itens,p.app.sessao.condominio,abrir,{irPara(Etapa.COMECAR)},{ir(Destino(PERFIL))},p.app.sessao::encerrar){
                if(pendentes.isNotEmpty()){
                    Secao("Solicitações sem acesso")
                    pedidos(pendentes)
                }
            }
        }
        Etapa.ACOMPANHAR->Pagina{
            Cabecalho("Minhas solicitações","Acompanhe os pedidos de ingresso e abra os condomínios já aprovados.")
            if(meus.isEmpty())Aviso("Você ainda não enviou nenhuma solicitação.",TipoAviso.INFORMACAO)
            pedidos(meus)
            BotaoPrimario("Adicionar condomínio",{irPara(Etapa.COMECAR)},modificador=Modifier.widthIn(max=360.dp))
            BotaoSecundario("Voltar para Meus condomínios",{resultado=null;irPara(Etapa.MEUS)},Modifier.widthIn(max=360.dp))
        }
        Etapa.FORMULARIO->PedidoDeIngresso(funcao=="MORADOR",
            aoEnviar={resultado=null;etapa=Etapa.ACOMPANHAR;avisar=true},
            aoVoltar={if(veioDaEscolha)etapa=Etapa.COMECAR else voltar()})
    }
    if(avisar)MensagemDialogo("Solicitação enviada!","O responsável pelo condomínio analisará seu pedido de ingresso. Você poderá acessar os recursos do condomínio após a aprovação.",{avisar=false},"Acompanhar solicitação")
}

/** Busca o condomínio, confirma o perfil pretendido e, para morador, a unidade cadastrada pelo síndico. */
@Composable
private fun PedidoDeIngresso(morador:Boolean,aoEnviar:()->Unit,aoVoltar:()->Unit){
    val p=LocalPortal.current;val escopo=rememberCoroutineScope()
    val meus=p.me.lista("vinculos")
    var busca by remember{mutableStateOf("")};var termo by remember{mutableStateOf("")}
    var escolhido by remember{mutableStateOf<LinhaJson?>(null)}
    var bloco by remember(escolhido){mutableStateOf("")};var unidade by remember(escolhido){mutableStateOf("")}
    var enviando by remember{mutableStateOf(false)};var erroEnvio by remember{mutableStateOf<String?>(null)}
    // A busca só vai ao servidor depois de uma pausa na digitação.
    LaunchedEffect(busca){ if(busca.isNotEmpty())delay(350);termo=busca }
    val condominioId=escolhido?.texto("id").orEmpty()

    fun enviar(){
        if(enviando)return
        enviando=true
        escopo.launch{
            try{
                p.enviar(HttpMethod.Post,"/api/vinculos",if(morador)mapOf("apartamentoId" to unidade) else mapOf("condominioId" to condominioId,"papel" to "PORTARIA"))
                // O pedido já foi aceito: se só a releitura falhar, a navegação principal tenta de novo.
                try{p.carregar()}catch(e:CancellationException){throw e}catch(e:Exception){p.versao++}
                aoEnviar()
            }catch(e:CancellationException){throw e}
            catch(e:Exception){erroEnvio=e.mensagemDoIngresso()}
            finally{enviando=false}
        }
    }

    Pagina{
        Cabecalho(if(morador)"Participar como morador" else "Participar como porteiro",
            if(morador)"Encontre o condomínio, indique a sua unidade e envie o pedido."
            else "Encontre o condomínio onde trabalha e envie o pedido. Porteiros não informam apartamento.")
        val condominio=escolhido
        if(condominio==null){
            CampoTexto("Buscar condomínio",busca,{busca=it},"Nome, bairro ou cidade")
            Remoto("/api/primeiro-acesso/condominios?q=${termo.url()}"){d->
                val achados=d.objetos()
                if(achados.isEmpty())EstadoVazio("Nenhum condomínio encontrado","Confira o nome ou tente pelo bairro ou pela cidade.")
                else Grade(achados,320){ c->ResultadoDaBusca(c){escolhido=c} }
            }
        }else{
            Painel(Modifier.fillMaxWidth()){
                Row(horizontalArrangement=Arrangement.spacedBy(14.dp)){
                    FotoDoCondominio(condominio.fotoDoCondominio(),condominio.texto("nome"))
                    Column(Modifier.weight(1f)){
                        Text(condominio.texto("nome"),color=CorTexto,fontSize=18.sp,fontWeight=FontWeight.Bold)
                        Text(condominio.localDoCondominio(),color=CorTextoSecundario,fontSize=13.sp)
                        Text("Perfil solicitado: "+if(morador)"Morador" else "Porteiro",color=CorTexto,fontSize=14.sp,fontWeight=FontWeight.SemiBold)
                    }
                }
                if(morador)Remoto("/api/primeiro-acesso/condominios/$condominioId/apartamentos"){d->
                    val todas=d.objetos()
                    val livres=todas.filterNot { item->meus.any { it.texto("apartamentoId")==item.texto("id") && it.texto("status") in listOf("Aguardando","Aprovado") } }
                    when{
                        todas.isEmpty()->Aviso("Este condomínio ainda não cadastrou unidades. Peça ao síndico para cadastrar a sua e tente novamente.",TipoAviso.ATENCAO)
                        livres.isEmpty()->Aviso("Você já tem pedido ou acesso em todas as unidades deste condomínio.",TipoAviso.INFORMACAO)
                        else->{
                            val blocos=livres.map { it.texto("bloco") }.distinct()
                            val blocoAtual=bloco.ifBlank { blocos.singleOrNull().orEmpty() }
                            CampoSelecao("Bloco",blocoAtual,blocos.map { it to it },{bloco=it;unidade=""})
                            if(blocoAtual.isNotBlank())CampoSelecao("Apartamento",unidade,
                                livres.filter { it.texto("bloco")==blocoAtual }.map { it.texto("id") to it.texto("numero") },{unidade=it})
                        }
                    }
                }
                BotaoSecundario("Escolher outro condomínio",{escolhido=null},Modifier.widthIn(max=360.dp))
            }
            BotaoPrimario(if(enviando)"Enviando…" else "Solicitar ingresso",{enviar()},(!morador || unidade.isNotBlank()) && !enviando,Modifier.widthIn(max=360.dp))
        }
        BotaoSecundario("Voltar",aoVoltar,Modifier.widthIn(max=360.dp))
    }
    erroEnvio?.let { MensagemDialogo("Não foi possível enviar o pedido",it,{erroEnvio=null}) }
}

/** Só identificação: nome, localização e foto. Nada sobre quem mora lá. */
@Composable
private fun ResultadoDaBusca(c:LinhaJson,escolher:()->Unit){
    Row(Modifier.fillMaxWidth().superficieClicavel(FormaCartao,CorCampo,acao=escolher).padding(14.dp),
        verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)){
        FotoDoCondominio(c.fotoDoCondominio(),c.texto("nome"),Modifier.size(60.dp))
        Column(Modifier.weight(1f)){
            Text(c.texto("nome"),color=CorTexto,fontSize=16.sp,fontWeight=FontWeight.Bold)
            Text(c.localDoCondominio(),color=CorTextoSecundario,fontSize=13.sp)
            Text("Selecionar",color=CorTerracota,fontSize=13.sp,fontWeight=FontWeight.Bold)
        }
    }
}

/** Situação real informada pelo servidor; só um acesso aprovado abre o condomínio. */
@Composable
private fun AcompanhamentoDoPedido(v:LinhaJson,abrir:(Long)->Unit,pedirDeNovo:()->Unit){
    val p=LocalPortal.current
    val situacao=v.texto("status")
    val papeis=v.strings("papeis").joinToString(", "){ n->Papel.entries.find { it.name==n }?.titulo ?: n }
    val unidade=v.texto("unidade").takeIf { v.texto("apartamentoId").isNotBlank() }
    Painel(Modifier.fillMaxWidth()){
        Secao(v.texto("condominio"))
        Text("Perfil solicitado: $papeis",color=CorTexto,fontSize=14.sp)
        unidade?.let { Text("Unidade: $it",color=CorTexto,fontSize=14.sp) }
        val explicacao=when(situacao){
            "Aguardando"->{ Aviso("Aguardando aprovação",TipoAviso.ATENCAO);"O responsável ainda não decidiu. Os dados do condomínio só aparecem depois da aprovação." }
            "Aprovado"->{ Aviso("Aprovada",TipoAviso.CONFIRMACAO);"O acesso está liberado nesta conta." }
            "Recusado"->{ Aviso("Recusada",TipoAviso.ERRO);"O pedido não foi aceito. Confira os dados com o responsável e, se quiser, envie outro." }
            else->{ Aviso(situacao,TipoAviso.INFORMACAO);"" }
        }
        if(explicacao.isNotBlank())Text(explicacao,color=CorTextoSecundario,fontSize=13.sp,lineHeight=18.sp)
        val id=v.id("condominioId")
        if(situacao=="Aprovado" && p.condominios.any { it.id()==id })BotaoSecundario("Abrir este condomínio",{id?.let(abrir)})
        if(situacao=="Recusado")BotaoSecundario("Fazer novo pedido",pedirDeNovo)
    }
}

@Composable
fun SenhaPortal(){
    val p=LocalPortal.current;var atual by remember{mutableStateOf("")};var nova by remember{mutableStateOf("")};var repetir by remember{mutableStateOf("")}
    Pagina { Cabecalho("Alterar senha","Após salvar, entre novamente com a nova senha.")
        CampoTexto("Senha atual",atual,{atual=it},senha=true,limite=50)
        CampoTexto("Nova senha",nova,{nova=it},"De 8 a 50 caracteres",senha=true,limite=50,
            erro="A nova senha precisa ter pelo menos 8 caracteres.".takeIf { nova.isNotEmpty() && nova.length<8 })
        CampoTexto("Confirmar senha",repetir,{repetir=it},senha=true,limite=50,
            erro="As senhas ainda não são iguais.".takeIf { repetir.isNotEmpty() && repetir!=nova })
        Enviar("Salvar nova senha",nova.length>=8 && nova==repetir && atual.isNotBlank()){
            p.enviar(HttpMethod.Put,"/api/usuarios/me/senha",mapOf("atual" to atual,"nova" to nova));p.app.sessao.encerrar()
        }
    }
}
