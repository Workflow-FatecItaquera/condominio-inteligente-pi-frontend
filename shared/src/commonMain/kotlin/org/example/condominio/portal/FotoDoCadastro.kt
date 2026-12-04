package org.example.condominio.portal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import org.example.condominio.presentation.components.CampoFotografia
import org.example.condominio.presentation.components.CorTextoSecundario
import org.example.condominio.presentation.viewmodel.EdicaoDeFoto

@Composable
fun FotoDoCadastro(rota: String, referencia: String?, nome: String, rotulo: String = "Fotografia", aoMudar: () -> Unit = {}) {
    val imagens = LocalPortal.current.app.imagens
    val edicao = remember(rota) { EdicaoDeFoto(imagens) }
    LaunchedEffect(rota, referencia) { if (!edicao.pendente) edicao.abrir(referencia) }
    var gravada by remember(rota) { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CampoFotografia(edicao, nome, !edicao.enviando, rotulo)
        if (edicao.pendente) Enviar(if (edicao.remover) "Remover agora" else "Gravar fotografia") {
            gravada = false
            edicao.aplicar(rota)
            gravada = true
            aoMudar()
        }
        else if (gravada) Text("Fotografia atualizada.", color = CorTextoSecundario)
    }
}
