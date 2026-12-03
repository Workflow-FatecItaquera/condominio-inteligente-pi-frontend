package org.example.condominio.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.example.condominio.data.remote.ApiException
import org.example.condominio.data.repository.RepositorioRemotoImagem
import org.example.condominio.presentation.imagem.ImagemSelecionada
import org.example.condominio.presentation.imagem.ResultadoSelecao

/**
 * Fotografia de um formulário: a já gravada no servidor, a escolhida e ainda não enviada e o pedido
 * de remoção. Nada é enviado antes de [aplicar].
 */
class EdicaoDeFoto(private val imagens: RepositorioRemotoImagem) {

    var gravada by mutableStateOf<String?>(null)
        private set
    var selecionada by mutableStateOf<ImagemSelecionada?>(null)
        private set
    var remover by mutableStateOf(false)
        private set
    var aviso by mutableStateOf<String?>(null)
        private set
    var enviando by mutableStateOf(false)
        private set

    val pendente get() = selecionada != null || remover

    /** Começa a editar um registro cuja fotografia gravada é [referencia]. */
    fun abrir(referencia: String?) {
        gravada = referencia
        limpar()
    }

    /** Descarta o que ainda não foi enviado. */
    fun limpar() {
        selecionada = null
        remover = false
        aviso = null
    }

    fun escolher(resultado: ResultadoSelecao) {
        when (resultado) {
            is ResultadoSelecao.Selecionada -> {
                selecionada = resultado.imagem
                remover = false
                aviso = null
            }
            ResultadoSelecao.Cancelada -> Unit
            is ResultadoSelecao.Falha -> aviso = resultado.mensagem
        }
    }

    fun pedirRemocao() {
        selecionada = null
        remover = true
    }

    fun desfazerRemocao() {
        remover = false
    }

    /** Envia ou remove em [rota]. Se falhar, a pendência continua disponível para nova tentativa. */
    suspend fun aplicar(rota: String) {
        val nova = selecionada
        enviando = true
        try {
            if (nova != null) {
                imagens.enviar(rota, nova)
                gravada = "$rota#local-${imagens.alteracoes}"
                selecionada = null
            } else if (remover) {
                try {
                    imagens.remover(rota)
                } catch (e: ApiException) {
                    if (e.status != 404) throw e
                }
                gravada = null
                remover = false
            }
        } finally {
            enviando = false
        }
    }
}
