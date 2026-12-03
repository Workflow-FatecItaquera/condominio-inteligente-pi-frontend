package org.example.condominio.portal

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.serialization.json.*
import org.example.condominio.presentation.components.*

@Composable
internal fun Situacao(texto:String) {
    if(texto.isBlank()) return
    val (fundo,tinta)=when(texto) {
        "Aprovada","Aprovado","Autorizado","Autorizada","Ativado","Paga","Conferido","Resolvida","Ativa","Publicado" -> Color(0xFFE3EAD8) to Color(0xFF415B39)
        "Vencida","Recusada","Recusado","Cancelada","Desativado","Indisponível" -> Color(0xFFF5DDD1) to CorVermelho
        else -> Color(0xFFF5E6D0) to CorTexto
    }
    Text(texto,Modifier.background(fundo,RoundedCornerShape(20.dp)).padding(horizontal=9.dp,vertical=4.dp),fontSize=12.sp,color=tinta,fontWeight=FontWeight.SemiBold)
}

@Composable
fun ResultadosPortal(registros:List<JsonObject>,icone:String,abrir:(Long)->Unit) {
    if(registros.isEmpty()) {
        Row(Modifier.fillMaxWidth().padding(vertical=18.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)){
            MascoteLume(Expressao.DUVIDA,Modifier.size(42.dp,56.dp))
            Text("Nenhum registro encontrado.",color=CorTextoSecundario)
        }
        return
    }
    val plataforma=LocalPlataforma.current
    BoxWithConstraints(Modifier.fillMaxWidth()){
        val tabela=plataforma==Plataforma.DESKTOP && maxWidth>=610.dp
        val cartoes=plataforma==Plataforma.WEB && maxWidth>=570.dp
        val temStatus=registros.any { it.texto("status").isNotBlank() }
        @Composable fun item(r:JsonObject){
            val refs=r["referenciasExibicao"] as? JsonObject
            val contexto=listOf("apartamentoId","areaComumId","cobrancaId","condominioId").firstNotNullOfOrNull { k -> refs?.texto(k)?.takeIf { it.isNotBlank() } }
                ?: listOf("email","tipo","cidade","placa","competencia").firstNotNullOfOrNull { k -> r.texto(k).takeIf { it.isNotBlank() } }.orEmpty()
            val acao={ r.id()?.let(abrir); Unit }
            val clicavel=Modifier.fillMaxWidth().pointerHoverIcon(PointerIcon.Hand).clickable(onClickLabel="Abrir registro",onClick=acao)
            if(tabela) {
                Row(clicavel.heightIn(min=50.dp).padding(horizontal=14.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
                    Text(r.texto("tituloExibicao"),Modifier.weight(1.35f),fontWeight=FontWeight.SemiBold,color=CorTexto)
                    Text(contexto,Modifier.weight(1f),fontSize=14.sp,color=CorTextoSecundario)
                    if(temStatus)Box(Modifier.width(124.dp)){Situacao(r.texto("status"))}
                    Icone("arrow",modifier=Modifier.size(16.dp))
                }
                HorizontalDivider(color=CorBorda)
            } else {
                val forma=RoundedCornerShape(if(cartoes)18.dp else 12.dp)
                Row(Modifier.fillMaxWidth().clip(forma).background(CorCampo).border(1.dp,CorBorda,forma).then(clicavel).padding(if(cartoes)18.dp else 13.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
                    Box(Modifier.size(38.dp).background(Color(0xFFF5E6D0),RoundedCornerShape(11.dp)),contentAlignment=Alignment.Center){Icone(icone)}
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)){
                        Text(r.texto("tituloExibicao"),fontWeight=FontWeight.SemiBold,color=CorTexto)
                        if(contexto.isNotBlank())Text(contexto,color=CorTextoSecundario,fontSize=13.sp,maxLines=2,overflow=TextOverflow.Ellipsis)
                        Situacao(r.texto("status"))
                    }
                    Icone("arrow",modifier=Modifier.size(16.dp))
                }
            }
        }
        if(tabela) Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(CorCampo)){
            Row(Modifier.fillMaxWidth().background(Color(0xFFF5E6D0)).padding(horizontal=14.dp,vertical=10.dp),horizontalArrangement=Arrangement.spacedBy(12.dp)){
                Text("Registro",Modifier.weight(1.35f),fontWeight=FontWeight.Bold)
                Text("Referência",Modifier.weight(1f),fontWeight=FontWeight.Bold)
                if(temStatus)Text("Situação",Modifier.width(124.dp),fontWeight=FontWeight.Bold)
                Spacer(Modifier.width(16.dp))
            }
            registros.forEach { item(it) }
        } else if(cartoes) Grade(registros,275){item(it)}
        else Column(verticalArrangement=Arrangement.spacedBy(8.dp)){registros.forEach{item(it)}}
    }
}
