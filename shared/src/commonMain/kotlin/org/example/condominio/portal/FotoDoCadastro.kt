package org.example.condominio.portal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import org.example.condominio.presentation.components.CampoFotografia
import org.example.condominio.presentation.components.CorTextoSecundario
import org.example.condominio.presentation.viewmodel.EdicaoDeFoto

/**
 * Fotografia de um cadastro já existente (perfil, condomínio ou área comum), gravada à parte dos
 * demais campos. [rota] é o endereço da fotografia na API; quem autoriza é o servidor.
 */
@Composable
fun FotoDoCadastro(rota: String, referencia: String?, nome: String, rotulo: String = "Fotografia", aoMudar: () -> Unit = {}) {
    val imagens = LocalPortal.current.app.imagens
    val edicao = remember(rota) { EdicaoDeFoto(imagens) }
    // A referência do servidor muda depois de gravar ou ao recarregar; uma escolha pendente é preservada.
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
