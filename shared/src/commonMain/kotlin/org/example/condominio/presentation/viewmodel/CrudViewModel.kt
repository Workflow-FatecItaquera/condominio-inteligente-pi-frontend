package org.example.condominio.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.domain.model.Entidade

/**
 * Base dos ViewModels de CRUD: guarda o estado da listagem. Cada subclasse acrescenta o estado dos
 * campos do formulário e diz como buscar e excluir os registros no seu repositório remoto.
 */
abstract class CrudViewModel<T : Entidade> : ViewModel() {

    var itens by mutableStateOf<List<T>>(emptyList())
        private set
    var carregandoLista by mutableStateOf(true)
        private set
    var erroLista by mutableStateOf<String?>(null)
        private set
    private var versao = 0

    protected abstract suspend fun buscar(): List<T>

    protected abstract suspend fun remover(id: Long)

    /** GET: recarrega a listagem. Uma resposta atrasada não substitui a mais nova. */
    suspend fun recarregar() {
        val atual = ++versao
        carregandoLista = true
        erroLista = null
        try {
            val resposta = buscar()
            if (atual == versao) itens = resposta
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (atual == versao) erroLista = e.mensagemAmigavel()
        } finally {
            if (atual == versao) carregandoLista = false
        }
    }

    /** Recarrega sem depender da tela que pediu: usado depois de gravar. */
    fun atualizarLista() {
        viewModelScope.launch { recarregar() }
    }

    /** DELETE seguido da atualização da listagem. */
    suspend fun excluir(id: Long) {
        remover(id)
        recarregar()
    }
}
