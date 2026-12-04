package org.example.condominio.portal

import org.example.condominio.presentation.components.mao
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.ktor.http.HttpMethod
import kotlinx.serialization.json.*
import org.example.condominio.navigation.*
import org.example.condominio.navigation.PaginaLume.*
import org.example.condominio.presentation.components.*
import org.example.condominio.data.session.Papel
import org.example.condominio.util.*

@Composable
fun Paginador(pagina:Int,mais:Boolean,ir:(Int)->Unit) {
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
        TextButton(onClick={ir(pagina-1)},enabled=pagina>0, modifier = Modifier.mao(pagina>0)){Text("Anterior")}
        Text("Página ${pagina+1}")
        TextButton(onClick={ir(pagina+1)},enabled=mais, modifier = Modifier.mao(mais)){Text("Próxima")}
    }
}

@Composable
fun SeletorRemoto(titulo:String,base:String,valor:String,alterar:(String)->Unit,limpar:Boolean=false,inicial:Pair<String,String> = "" to ""){
    var aberto by remember { mutableStateOf(false) };var escolhido by remember(base){mutableStateOf(inicial)}
    val etiqueta=escolhido.second.takeIf { escolhido.first==valor }.orEmpty()
    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
        RotuloDoCampo(titulo)
        Row(Modifier.fillMaxWidth().superficieClicavel(FormaCampo,CorCampo,CorBordaCampo){aberto=true}.heightIn(min=48.dp).padding(horizontal=14.dp,vertical=10.dp),
            verticalAlignment=androidx.compose.ui.Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){
            Text(etiqueta.ifBlank { if(valor.isBlank()) if(limpar)"Todos" else "Selecionar" else "Registro #$valor" },Modifier.weight(1f),color=CorTexto)
            Icone("arrow",CorTerracota,Modifier.size(16.dp))
        }
    }
    if(aberto){
        var busca by remember { mutableStateOf("") };var pagina by remember { mutableIntStateOf(0) }
        val p=LocalPortal.current
        AlertDialog(onDismissRequest={aberto=false},title={Text(titulo)},text={
            Column(Modifier.heightIn(max=420.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(6.dp)){
                CampoTexto("Buscar",busca,{busca=it;pagina=0})
                if(limpar)TextButton(onClick={alterar("");escolhido="" to "";aberto=false}, modifier = Modifier.mao()){Text("Todos")}
                val filtro=if(base==rota("condominios"))"" else p.filtro("&")
                Remoto("$base?pagina=$pagina&tamanho=15&q=${busca.url()}$filtro"){d->
                    val linhas=d.jsonObject.lista("content")
                    if(linhas.isEmpty())Text("Nenhum registro encontrado.")
                    linhas.forEach { item->val nome=item.texto("tituloExibicao");TextButton(onClick={alterar(item.texto("id"));escolhido=item.texto("id") to nome;aberto=false}, modifier = Modifier.mao()){Text("$nome · #${item.texto("id")}")} }
                    Paginador(pagina,(pagina+1)*15<d.jsonObject.texto("total").toLong(),{pagina=it})
                }
            }
        },confirmButton={TextButton(onClick={aberto=false}, modifier = Modifier.mao()){Text("Fechar")}})
    }
}

@Composable
fun ListaPortal(d:Destino,ir:(Destino)->Unit){
    val p=LocalPortal.current;val m=p.modulo(d.servicoId) ?: return
    val k=m.texto("id")
    var busca by rememberSaveable(k){mutableStateOf("")};var filtro by rememberSaveable(k){mutableStateOf("")}
    var pagina by rememberSaveable(k,p.cond){mutableIntStateOf(0)}
    Pagina {
        Cabecalho(m.texto("titulo"))
        if(m.texto("criar")=="true")BotaoPrimario("Adicionar registro",{
            ir(if(k=="vinculos")Destino(PRIMEIRO_ACESSO) else Destino(FORMULARIO,k))
        })
        // Ainda não há convites no servidor: a opção aparece desativada, sem simular envio.
        if(k=="membros" && p.papel!=Papel.PORTARIA)OutlinedButton(onClick={},enabled=false,shape=FormaBotao,colors=ButtonDefaults.outlinedButtonColors(disabledContentColor=CorTextoSecundario)){Text("Convidar por link ou e-mail · Em breve")}
        CampoTexto("Buscar",busca,{busca=it;pagina=0},"Nome, descrição ou código")
        val estados=when(k){
            "membros"->listOf("Ativo","Suspenso","Encerrado");"ocupacoes"->listOf("Vigente","Encerrada")
            "vinculos"->listOf("Aguardando","Aprovado","Recusado","Encerrado");else->emptyList()
        }
        if(estados.isNotEmpty())CampoSelecao("Status",filtro,listOf("" to "Todos")+estados.map { it to it },{filtro=it;pagina=0})
        Remoto(rota(k)+"?pagina=$pagina&tamanho=12&q=${busca.url()}&status=${filtro.url()}"+p.filtro("&")){v->
            val rows=v.jsonObject.lista("content");val total=v.jsonObject.texto("total").toLong()
            ResultadosPortal(rows,m.texto("icone")){ id->ir(Destino(DETALHE,k,id)) }
            if(total>12 || pagina>0)Paginador(pagina,(pagina+1)*12<total,{pagina=it})
        }
    }
}

@Composable
fun DetalhePortal(d:Destino,ir:(Destino)->Unit,voltar:()->Unit){
    val p=LocalPortal.current;val k=d.servicoId ?: return;val m=p.modulo(k) ?: return
    val path=rota(k)+"/${d.id}"
    Pagina { Remoto(path){v->
        val obj=v.jsonObject;Cabecalho(obj.texto("tituloExibicao"),obj.texto("status"),m.texto("titulo"))
        // Identificadores internos só aparecem quando o servidor informa o nome correspondente.
        val referencias=obj["referenciasExibicao"] as? JsonObject
        val dados=obj.mapNotNull { (campo,raw)->
            if(campo in setOf("id","tituloExibicao","status","acoes","podeEditar","podeExcluir","active","visitaAutorizada") || raw !is JsonPrimitive || raw.contentOrNull.isNullOrBlank()) return@mapNotNull null
            val referencia=referencias?.texto(campo)?.takeIf(String::isNotBlank)
            if(referencia==null && campo.endsWith("Id")) null else nome(campo) to (referencia ?: apresentar(campo,raw.content))
        }
        DuasColunas(principal={ GrupoDeDados("Informações",dados) },lateral={ AcoesDoRegistro(k,d.id,obj,{ir(Destino(FORMULARIO,k,d.id))},voltar) })
    }}
}

@Composable
fun AcoesDoRegistro(k:String,id:Long?,obj:JsonObject,editar:(()->Unit)?=null,arquivado:(()->Unit)?=null){
    val p=LocalPortal.current;val path=rota(k)+"/$id"
    var acao by remember { mutableStateOf<String?>(null) }
    obj.strings("acoes").forEach { id->if(id in listOf("aprovar","retirar","resolver"))BotaoPrimario(nome(id),{acao=id}) else BotaoSecundario(nome(id),{acao=id}) }
    if(editar!=null && obj.texto("podeEditar")=="true")BotaoSecundario("Editar registro",editar)
    if(arquivado!=null && obj.texto("podeExcluir")=="true")TextButton(onClick={acao="arquivar"}, modifier = Modifier.mao()){Text("Arquivar registro",color=CorVermelho)}
    acao?.let { op->
        var valor by remember(op){mutableStateOf("")}
        AlertDialog(onDismissRequest={acao=null},title={Text(nome(op))},text={
            Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
                Text(obj.texto("tituloExibicao"))
                when(op){
                    "atender","resolver" -> CampoTexto("Resposta da administração",valor,{valor=it},if(op=="resolver")"Obrigatória" else "Opcional")
                    "recusar","encerrar" -> if(k in listOf("vinculos","membros"))CampoTexto("Motivo",valor,{valor=it},"Opcional")
                }
            }
        },confirmButton={Enviar("Confirmar",op!="resolver" || valor.isNotBlank() || obj.texto("resposta").isNotBlank()){
            if(op=="arquivar")p.enviar(HttpMethod.Delete,path) else p.enviar(HttpMethod.Post,"$path/acoes/$op",mapOf("resposta" to valor))
            acao=null
            p.confirmar(when(op){"arquivar"->"Registro arquivado.";"aprovar"->"Solicitação aprovada.";"recusar"->"Solicitação recusada.";else->"Situação atualizada."})
            // Um pedido decidido sai da fila: a tela de detalhe não tem mais o que mostrar.
            if(op=="arquivar" || (k=="vinculos" && op in listOf("aprovar","recusar")))arquivado?.invoke()
        }},dismissButton={TextButton(onClick={acao=null}, modifier = Modifier.mao()){Text("Cancelar")}})
    }
}

@Composable
fun AcoesDoServidor(k:String,id:Long){
    Remoto(rota(k)+"/$id"){v->Column(verticalArrangement=Arrangement.spacedBy(8.dp)){AcoesDoRegistro(k,id,v.jsonObject)}}
}

@Composable
fun FormularioPortal(d:Destino,voltar:()->Unit){
    val p=LocalPortal.current;val k=d.servicoId ?: return;val m=p.modulo(k) ?: return
    Pagina {
        Cabecalho(if(d.id==null)"Novo registro" else "Editar registro",contexto=m.texto("titulo"))
        if(d.id!=null)Remoto(rota(k)+"/${d.id}"){Editor(d,m,it.jsonObject,voltar)}else Editor(d,m,JsonObject(emptyMap()),voltar)
    }
}
@Composable
private fun Editor(d:Destino,m:JsonObject,obj:JsonObject,voltar:()->Unit){
    val p=LocalPortal.current;val k=m.texto("id");val mapa=remember(d,obj){mutableStateMapOf<String,String>().apply{
        obj.forEach { (k,v)->if(v is JsonPrimitive && v.contentOrNull!=null)put(k,v.content) }
    }}
    val campos=m.lista("campos")
    Painel(Modifier.fillMaxWidth()){
        campos.forEach { campo->
            val n=campo.texto("nome");val v=mapa[n].orEmpty();val label=nome(n)+(if(campo.texto("obrigatorio")=="true")" *" else "")
            val set:(String)->Unit={mapa[n]=it}
            val op=campo.strings("opcoes");val ref=campo.texto("referencia")
            when{
                ref.isNotBlank()->SeletorRemoto(label,rota(ref),v,set,inicial=obj.texto(n) to ((obj["referenciasExibicao"] as? JsonObject)?.texto(n).orEmpty()))
                op.isNotEmpty()->CampoSelecao(label,v,op.map { it to apresentar(n,it) },set)
                else->CampoTexto(label,v,set)
            }
        }
        Enviar("Salvar",campos.all { it.texto("obrigatorio")!="true" || !mapa[it.texto("nome")].isNullOrBlank() }){
            val dados=campos.associate { it.texto("nome") to mapa[it.texto("nome")].orEmpty() }
            p.enviar(if(d.id==null)HttpMethod.Post else HttpMethod.Put,rota(k)+(d.id?.let { "/$it" } ?: ""),dados)
            p.confirmar("Registro salvo.");voltar()
        }
        BotaoSecundario("Cancelar",voltar)
    }
}
