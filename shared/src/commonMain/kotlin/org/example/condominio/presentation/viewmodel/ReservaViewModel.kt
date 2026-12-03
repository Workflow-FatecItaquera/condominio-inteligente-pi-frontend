package org.example.condominio.presentation.viewmodel

import org.example.condominio.navigation.ocupado
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.data.repository.RepositorioRemotoReserva
import org.example.condominio.domain.model.Reserva
import org.example.condominio.util.paraDataHoraOuNull
import org.example.condominio.util.paraTextoIso

/**
 * ViewModel do CRUD de reserva: guarda os campos do formulário e grava as alterações na API.
 */
class ReservaViewModel(private val repositorio: RepositorioRemotoReserva) : CrudViewModel<Reserva>() {

    override suspend fun buscar() = repositorio.listar()

    override suspend fun remover(id: Long) = repositorio.excluir(id)

    // ----- Estado dos campos do formulário -----
    var usuarioId by mutableStateOf("")
    var areaComumId by mutableStateOf("")
    var inicio by mutableStateOf("")
    var fim by mutableStateOf("")
    var motivo by mutableStateOf("")
    var recorrencia by mutableStateOf("")

    // ----- Estado do formulário -----
    var carregando by mutableStateOf(false)
        private set
    var mensagem by mutableStateOf<String?>(null)
        private set
    var idEmEdicao by mutableStateOf<Long?>(null)
        private set

    val editando: Boolean
        get() = idEmEdicao != null

    fun dispensarMensagem() {
        mensagem = null
    }

    /** Prepara o formulário para um novo cadastro. */
    fun novo() {
        limparCampos()
        idEmEdicao = null
    }

    /** Preenche o formulário com os dados do item escolhido na listagem. */
    fun editar(item: Reserva) {
        limparCampos()
        idEmEdicao = item.id
        usuarioId = item.usuarioId.toString()
        areaComumId = item.areaComumId.toString()
        inicio = item.inicio?.paraTextoIso().orEmpty()
        fim = item.fim?.paraTextoIso().orEmpty()
        motivo = item.motivo.orEmpty()
        recorrencia = item.recorrencia.orEmpty()
    }

    fun limparCampos() {
        usuarioId = ""
        areaComumId = ""
        inicio = ""
        fim = ""
        motivo = ""
        recorrencia = ""
    }

    /** POST (novo) ou PUT (edição). */
    fun gravar(aoConcluir: () -> Unit) {
        if (carregando) return
        val edicao = idEmEdicao != null
        val erro = validar(edicao)
        if (erro != null) {
            mensagem = erro
            return
        }
        val entidade = montarEntidade(edicao)
        viewModelScope.launch {
            carregando = true
            try {
                val id = idEmEdicao
                val inicioReserva = requireNotNull(entidade.inicio)
                val fimReserva = requireNotNull(entidade.fim)
                if (repositorio.listar().ocupado(entidade.areaComumId, inicioReserva, fimReserva, id)) {
                    mensagem = "Este período já está reservado. Escolha outro horário."
                    return@launch
                }
                if (id == null) repositorio.criar(entidade) else repositorio.atualizar(id, entidade)
                limparCampos()
                idEmEdicao = null
                carregando = false
                aoConcluir()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensagem = e.mensagemAmigavel()
            } finally {
                carregando = false
            }
        }
    }

    private fun validar(edicao: Boolean): String? {
        if (usuarioId.trim().toLongOrNull() == null) return "Informe um número válido em Usuário."
        if (areaComumId.trim().toLongOrNull() == null) return "Informe um número válido em Área comum."
        if (inicio.paraDataHoraOuNull() == null) return "Informe Data e hora de início no formato AAAA-MM-DDTHH:mm:ss."
        if (fim.paraDataHoraOuNull() == null) return "Informe Data e hora de término no formato AAAA-MM-DDTHH:mm:ss."
        if (fim.paraDataHoraOuNull()!! <= inicio.paraDataHoraOuNull()!!) return "O término precisa ser posterior ao início."
        if (motivo.isBlank()) return "Informe Motivo."
        if (motivo.trim().length > 30) return "Motivo deve ter no máximo 30 caracteres."
        if (recorrencia.trim().length > 30) return "Recorrência deve ter no máximo 30 caracteres."
        return null
    }

    private fun montarEntidade(edicao: Boolean): Reserva = Reserva(
        id = idEmEdicao,
        usuarioId = usuarioId.trim().toLong(),
        areaComumId = areaComumId.trim().toLong(),
        inicio = inicio.paraDataHoraOuNull(),
        fim = fim.paraDataHoraOuNull(),
        motivo = motivo.trim(),
        recorrencia = recorrencia.trim().ifBlank { null }
    )
}
