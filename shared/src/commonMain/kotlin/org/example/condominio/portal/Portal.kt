package org.example.condominio.portal

import org.example.condominio.presentation.components.mao
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import org.example.condominio.util.moeda
import io.ktor.http.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import kotlinx.coroutines.*
import kotlinx.serialization.json.*
import org.example.condominio.data.remote.*
import org.example.condominio.data.session.Papel
import org.example.condominio.di.AppContainer
import org.example.condominio.presentation.components.*

typealias LinhaJson = JsonObject
fun JsonObject.texto(k:String)=(get(k) as? JsonPrimitive)?.contentOrNull.orEmpty()
fun JsonObject.id(k:String="id")=texto(k).toLongOrNull()
fun JsonElement?.objetos()=(this as? JsonArray)?.mapNotNull { it as? JsonObject }.orEmpty()
fun JsonObject.lista(k:String)=this[k].objetos()
fun JsonObject.strings(k:String)=(get(k) as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }.orEmpty()
fun String.url()=encodeURLParameter()

class Portal(val app:AppContainer) {
    var menu by mutableStateOf<List<JsonObject>>(emptyList())
    var me by mutableStateOf(JsonObject(emptyMap()))
    var versao by mutableIntStateOf(0)
    var confirmacao by mutableStateOf<String?>(null)
    fun confirmar(mensagem:String) { confirmacao=mensagem; versao++ }
    var cond by mutableStateOf<Long?>(null)
    val papel get()=app.sessao.papel
    fun modulo(k:String?)=menu.find { it.texto("id")==k }
    fun filtro(separador:String="?")=cond?.let { "${separador}condominioId=$it" }.orEmpty()
    suspend fun enviar(m:HttpMethod,path:String,d:Map<String,String>?=null):JsonElement {
        val resp=app.api.enviar(m,path) {
            if(d!=null) { contentType(ContentType.Application.Json); setBody(JsonObject(d.mapValues { JsonPrimitive(it.value) })) }
        }.bodyAsText()
        return if(resp.isBlank()) JsonNull else Json.parseToJsonElement(resp)
    }
    suspend fun get(path:String)=enviar(HttpMethod.Get,path)
    val condominios get()=me.lista("condominios")
    val condominioAtivo get()=condominios.firstOrNull { it.id()==app.sessao.condominio }
    /** Portaria ou síndico do condomínio em uso, já verificado. O servidor confere de novo cada operação. */
    val acessaPortaria get()=condominioAtivo?.let { c->c.texto("statusVerificacao")!="PENDENTE" &&
        papeisEm(c).any { it==Papel.PORTARIA || it==Papel.SINDICO } } == true
    /** Ativar e configurar equipamentos é do síndico do condomínio em uso. */
    val gerenciaEquipamentos get()=condominioAtivo?.let { c->c.texto("statusVerificacao")!="PENDENTE" && Papel.SINDICO in papeisEm(c) } == true
    val administraPlataforma get()=me.texto("papelGlobal")=="ADMIN"
    fun papeisEm(condominio:JsonObject?,identidade:JsonObject=me):List<Papel> =
        condominio?.strings("papeis").orEmpty().mapNotNull { nome->Papel.entries.find { it.name==nome } }+
            listOfNotNull(Papel.ADMIN.takeIf { identidade.texto("papelGlobal")=="ADMIN" })
    fun usarCondominio(id:Long) { condominios.firstOrNull { it.id()==id }?.let { app.sessao.usarCondominio(id,papeisEm(it)) } }
    private var carregado=false
    suspend fun carregar() {
        val sessao=app.sessao
        val token=sessao.token
        val herdada=app.identidadeEmTransito?.takeIf { it.first==token }?.second
        app.identidadeEmTransito=null
        val identidade=herdada ?: get("/api/usuarios/me").jsonObject
        val disponiveis=identidade.lista("condominios")
        val ativo=disponiveis.firstOrNull { it.id()==sessao.condominio } ?: disponiveis.firstOrNull()
        val antes=sessao.condominio to sessao.papel
        sessao.usarCondominio(ativo?.id(),papeisEm(ativo,identidade))
        // Mudar condomínio ou papel faz a navegação recriar o portal: a carga seguinte aproveita, uma
        // única vez, a identidade recém-lida em vez de pedi-la de novo ao servidor.
        if(token!=null && antes!=(sessao.condominio to sessao.papel)) app.identidadeEmTransito=token to identidade
        val perfil=sessao.papel
        val admin=perfil==Papel.ADMIN
        val parametros=listOfNotNull(ativo?.id()?.takeUnless { admin }?.let { "condominioId=$it" },perfil?.let { "perfil=${it.name}" })
        val modulos=get("/api/menu"+parametros.joinToString("&").let { if(it.isEmpty())"" else "?$it" }).objetos()
        // O administrador escolhe o filtro na tela; os demais ficam presos ao condomínio em uso.
        if(!admin) cond=ativo?.id() else if(!carregado) cond=null
        carregado=true
        me=identidade;menu=modulos
    }
}
/** Rota dos recursos genéricos do portal. */
fun rota(recurso:String)="/api/portal/$recurso"
val LocalPortal=staticCompositionLocalOf<Portal> { error("Portal indisponível") }

@Composable
fun Remoto(path:String,conteudo:@Composable (JsonElement)->Unit) {
    val p=LocalPortal.current
    var tentativa by remember { mutableIntStateOf(0) }
    var erro by remember(path,p.versao,tentativa) { mutableStateOf<String?>(null) }
    var dados by remember(path,p.versao,tentativa) { mutableStateOf<JsonElement?>(null) }
    LaunchedEffect(path,p.versao,tentativa) {
        try { dados=p.get(path) } catch(e:CancellationException){throw e} catch(e:Exception){erro=e.mensagemAmigavel()}
    }
    val resposta=dados
    when { resposta!=null -> conteudo(resposta)
        erro!=null -> { Aviso(erro.orEmpty(),TipoAviso.ERRO);BotaoSecundario("Tentar novamente",{tentativa++}) }
        else -> Carregamento()
    }
}

@Composable
fun Enviar(texto:String,habilitado:Boolean=true,acao:suspend ()->Unit) {
    val escopo=rememberCoroutineScope()
    var ocupado by remember { mutableStateOf(false) };var erro by remember { mutableStateOf<String?>(null) }
    BotaoPrimario(if(ocupado)"Aguarde…" else texto,{
        if(!ocupado){ocupado=true;escopo.launch {
            try { acao() } catch(e:CancellationException){throw e} catch(e:Exception){erro=e.mensagemAmigavel()} finally {ocupado=false}
        }}
    },habilitado && !ocupado)
    erro?.let { MensagemDialogo("Não foi possível concluir",it,{erro=null}) }
}

val nomes=mapOf("condominioId" to "Condomínio","apartamentoId" to "Apartamento","usuarioId" to "Morador","responsavelId" to "Morador responsável",
    "areaComumId" to "Área comum","cobrancaId" to "Cobrança","recebidaEm" to "Recebida em","retiradaEm" to "Retirada em","dataPagamento" to "Data do pagamento",
    "formaPagamento" to "Forma de pagamento","descricao" to "Descrição","inicio" to "Início","fim" to "Término","titulo" to "Título","competencia" to "Competência",
    "relatorId" to "Relator","confirmadoPorId" to "Conferido por","informadoPorId" to "Informado por","numero" to "Número","antecedencia" to "Antecedência mínima (dias)",
    "duracao" to "Duração máxima (horas)","limite" to "Limite de reservas ativas","recorrencia" to "Recorrência","aberto" to "Exibir no site público",
    "papeis" to "Perfil","slug" to "Endereço da página","conteudo" to "Conteúdo","publico" to "Público","credencial" to "Código da credencial","dataRegistro" to "Cadastro",
    "especie" to "Espécie","cnpj" to "CNPJ","cpf" to "CPF","email" to "E-mail","active" to "Ativo","ultimaVisita" to "Última visita","criadaEm" to "Abertura",
    "indisponibilizar" to "Indisponibilizar","saida" to "Registrar saída","entrada" to "Validar e registrar entrada","retirar" to "Confirmar retirada","conferir" to "Conferir pagamento",
    "aprovar" to "Aprovar","recusar" to "Recusar","suspender" to "Suspender","reativar" to "Reativar","encerrar" to "Encerrar",
    "atender" to "Atender","resolver" to "Resolver","vinculoId" to "Membro","responsavelFinanceiro" to "Responsável financeiro",
    "usuario" to "Pessoa","visibilidade" to "Quem pode ver","uf" to "UF","cep" to "CEP","codigo" to "Código","motivo" to "Motivo","unidades" to "Unidades","despublicar" to "Retirar de publicação","validade" to "Validade da autorização")
fun nome(k:String)=nomes[k] ?: k.replaceFirstChar { it.uppercase() }
fun apresentar(k:String,v:String):String=when {
    k=="visibilidade" -> org.example.condominio.domain.model.rotuloDaVisibilidade(v)
    k=="tipo" && v=="PROPRIETARIO" -> "Proprietário";k=="tipo" && v=="LOCATARIO" -> "Locatário";k=="tipo" && v=="DEPENDENTE" -> "Dependente"
    v=="true" -> "Sim";v=="false" -> "Não"
    (k=="valor" || k in listOf("Saldo a receber","Total cobrado","Total recebido","Despesas pagas")) -> v.toDoubleOrNull().moeda()
    k=="papeis" -> v.split(",").joinToString(", ") { perfil -> org.example.condominio.data.session.Papel.entries.find { it.name==perfil.trim() }?.titulo ?: perfil }
    v.length>=10 && v[4]=='-' && v[7]=='-' && v.take(4).all(Char::isDigit) ->
        v.substring(8,10)+"/"+v.substring(5,7)+"/"+v.take(4)+(if(v.length>=16 && v[10]=='T') " às "+v.substring(11,16) else "")
    else -> v
}
