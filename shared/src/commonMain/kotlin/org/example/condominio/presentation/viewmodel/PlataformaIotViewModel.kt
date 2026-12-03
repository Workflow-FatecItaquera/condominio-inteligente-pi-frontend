package org.example.condominio.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.data.repository.RepositorioRemotoPlataformaIot
import org.example.condominio.domain.model.DiagnosticoIot
import org.example.condominio.domain.model.Dispositivo
import org.example.condominio.domain.model.RegistroDeDispositivo
import org.example.condominio.presentation.portaria.Carga

/** Registro, liberação e diagnóstico de equipamentos pelo administrador global. */
class PlataformaIotViewModel(private val repositorio: RepositorioRemotoPlataformaIot) : ViewModel() {

    var dispositivos by mutableStateOf<Carga<List<Dispositivo>>>(Carga.Carregando)
        private set
    var diagnostico by mutableStateOf<Carga<DiagnosticoIot>>(Carga.Carregando)
        private set
    /** Vazio mostra todos. */
    var filtro by mutableStateOf("")
        private set

    var identificador by mutableStateOf("")
    var numeroSerie by mutableStateOf("")
    var codigo by mutableStateOf("")
    var nome by mutableStateOf("")

    var ocupado by mutableStateOf(false)
        private set
    var mensagem by mutableStateOf<String?>(null)
        private set

    fun dispensarMensagem() {
        mensagem = null
    }

    suspend fun atualizar() {
        val pedido = filtro
        val lista = consultar { repositorio.listar(pedido.ifBlank { null }) }
        if (pedido == filtro) dispositivos = lista
        diagnostico = consultar { repositorio.diagnostico() }
    }

    private suspend fun <T> consultar(pedido: suspend () -> T): Carga<T> = try {
        Carga.Dados(pedido())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Carga.Falha(e.mensagemAmigavel())
    }

    fun recarregar() {
        viewModelScope.launch { atualizar() }
    }

    fun filtrar(status: String) {
        if (status == filtro) return
        filtro = status
        dispositivos = Carga.Carregando
        recarregar()
    }

    fun registrar() {
        val id = identificador.trim()
        val erro = when {
            !EquipamentosViewModel.FORMATO_IDENTIFICADOR.matches(id) ->
                "O identificador tem de 3 a 50 letras, números, hífen ou sublinhado."
            numeroSerie.isBlank() -> "Informe o número de série."
            codigo.trim().length !in TAMANHO_DO_CODIGO -> "O código de ativação precisa ter de 8 a 72 caracteres."
            else -> null
        }
        if (erro != null) {
            mensagem = erro
            return
        }
        executar {
            val registrado = repositorio.registrar(RegistroDeDispositivo(id, numeroSerie.trim(), codigo.trim(), nome.trim().ifBlank { null }))
            identificador = ""
            numeroSerie = ""
            codigo = ""
            nome = ""
            "Equipamento ${registrado.deviceId} registrado. Entregue o código ao síndico: ele não pode ser consultado depois."
        }
    }

    fun liberar(id: Long, novoCodigo: String) {
        if (novoCodigo.trim().length !in TAMANHO_DO_CODIGO) {
            mensagem = "O código de ativação precisa ter de 8 a 72 caracteres."
            return
        }
        executar {
            val liberado = repositorio.liberar(id, novoCodigo.trim())
            "Equipamento ${liberado.deviceId} liberado para uma nova ativação com o novo código."
        }
    }

    private fun executar(acao: suspend () -> String) {
        if (ocupado) return
        ocupado = true
        viewModelScope.launch {
            try {
                mensagem = acao()
                atualizar()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensagem = e.mensagemAmigavel()
            } finally {
                ocupado = false
            }
        }
    }

    private companion object {
        val TAMANHO_DO_CODIGO = 8..72
    }
}
