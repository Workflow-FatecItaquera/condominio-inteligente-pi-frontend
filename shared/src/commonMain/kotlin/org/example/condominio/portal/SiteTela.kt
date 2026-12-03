package org.example.condominio.portal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.serialization.json.*
import org.example.condominio.presentation.components.*
import org.example.condominio.resources.*

@Composable
fun SiteTela(entrar:()->Unit,cadastrar:()->Unit){
    val logado=LocalPortal.current.app.sessao.autenticado
    var slug by remember{mutableStateOf("inicio")}
    Pagina{
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
            Marca();Button(onClick=entrar){Text(if(logado)"Voltar ao painel" else "Acessar minha conta")}
        }
        HorizontalDivider(color=CorBorda)
        Remoto("/public/site"){v->
            val site=v.jsonObject;val paginas=site.lista("paginas");val pagina=paginas.find{it.texto("slug")==slug}
            BoxWithConstraints(Modifier.fillMaxWidth()){
                val arte:@Composable ()->Unit={
                    Box(Modifier.fillMaxWidth().height(200.dp).background(CorAreia,RoundedCornerShape(22.dp))){
                        Predios(Modifier.fillMaxWidth().height(105.dp).align(Alignment.BottomCenter))
                        MascoteLume(Expressao.FELIZ,Modifier.size(110.dp,140.dp).align(Alignment.Center))
                    }
                }
                val chamada:@Composable ()->Unit={Column(verticalArrangement=Arrangement.spacedBy(12.dp)){
                    Cabecalho(pagina?.texto("titulo") ?: site.texto("nome"),pagina?.texto("conteudo") ?: site.texto("resumo"),"Condomínio inteligente")
                    if(!logado)BotaoPrimario("Criar conta de morador",cadastrar)
                }}
                if(maxWidth>680.dp)Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(32.dp)){Box(Modifier.weight(1f)){chamada()};Box(Modifier.weight(1f)){arte()}}
                else Column(verticalArrangement=Arrangement.spacedBy(14.dp)){arte();chamada()}
            }
            if(paginas.size>1){Secao("Conheça o condomínio");Grade(paginas){item->Atalho(item.texto("titulo"),"building",{slug=item.texto("slug")})}}
            val avisos=site.lista("comunicados")
            if(avisos.isNotEmpty()){Secao("Comunicados");avisos.forEach{e->Painel(Modifier.fillMaxWidth()){Legenda(e.texto("condominio"));Secao(e.texto("titulo"));Text(e.texto("mensagem"))}}}
            Secao("Serviços do condomínio")
            Grade(listOf("Reserve um espaço" to "cal","Receba suas visitas" to "pass","Acompanhe suas encomendas" to "box")){Atalho(it.first,it.second,entrar)}
            HorizontalDivider(color=CorBorda);Text(site.texto("nome")+" · "+site.texto("contato"),color=CorTextoSecundario)
        }
    }
}
