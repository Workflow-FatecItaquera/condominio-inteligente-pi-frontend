package org.example.condominio.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.data.repository.RepositorioRemotoDispositivo
import org.example.condominio.domain.model.*
import org.example.condominio.presentation.portaria.Carga
import org.example.condominio.presentation.portaria.Historico
import org.example.condominio.presentation.portaria.paraHistorico
import org.example.condominio.presentation.portaria.valorOuNull

/**
 * Gestão dos equipamentos de UM condomínio pelo síndico: o repositório recebido deve estar preso a ele.
 * O identificador físico nunca é editado; ativação, configuração e desativação são decididas no servidor.
 */
class EquipamentosViewModel(
    private val repositorio: RepositorioRemotoDispositivo,
    private val listarAreas: suspend () -> List<AreaComum>,
    private val intervaloMs: Long = INTERVALO_MS
) : ViewModel() {

    var dispositivos by mutableStateOf<Carga<List<Dispositivo>>>(Carga.Carregando)
        private set
    var produtos by mutableStateOf<Carga<List<ProdutoIot>>>(Carga.Carregando)
        private set
    var areas by mutableStateOf<List<AreaComum>>(emptyList())
        private set
    var selecionadoId by mutableStateOf<Long?>(null)
        private set
    var situacao by mutableStateOf<Carga<SituacaoDoDispositivo>>(Carga.Carregando)
        private set
    var eventos by mutableStateOf<Carga<Historico>>(Carga.Carregando)
        private set
    private var quantidadeDeEventos = PAGINA

    // ----- Ativação -----
    var identificador by mutableStateOf("")
    var codigo by mutableStateOf("")
    var novoNome by mutableStateOf("")
    var novaLocalizacao by mutableStateOf("")

    // ----- Configuração do selecionado -----
    var nome by mutableStateOf("")
    var localizacao by mutableStateOf("")
    var areaId by mutableStateOf("")

    var ocupado by mutableStateOf(false)
        private set
    var mensagem by mutableStateOf<String?>(null)
        private set

    val selecionado: Dispositivo? get() = dispositivos.valorOuNull?.firstOrNull { it.id == selecionadoId }

    fun dispensarMensagem() {
        mensagem = null
    }

    /** Mantém lista, situação e eventos atualizados até ser cancelada. Não sobrescreve o que está sendo digitado. */
    suspend fun acompanhar() {
        carregarCatalogo()
        while (true) {
            atualizar()
            delay(intervaloMs)
        }
    }

    suspend fun carregarCatalogo() {
        produtos = try {
            Carga.Dados(repositorio.produtos())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Carga.Falha(e.mensagemAmigavel())
        }
        areas = try {
            listarAreas()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun atualizar() {
        try {
            val lista = repositorio.listar()
            dispositivos = Carga.Dados(lista)
            if (lista.none { it.id == selecionadoId }) aplicarSelecao(lista.firstOrNull())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (dispositivos !is Carga.Dados) dispositivos = Carga.Falha(e.mensagemAmigavel())
        }
        atualizarSelecionado()
    }

    private suspend fun atualizarSelecionado() {
        val id = selecionadoId ?: return
        try {
            val atual = repositorio.situacao(id)
            if (selecionadoId == id) situacao = Carga.Dados(atual)
            val pagina = repositorio.eventos(id, quantidadeDeEventos)
            if (selecionadoId == id) eventos = Carga.Dados(Historico(pagina.content.map { it.paraHistorico() }, pagina.total))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (selecionadoId == id) {
                if (situacao !is Carga.Dados) situacao = Carga.Falha(e.mensagemAmigavel())
                if (eventos !is Carga.Dados) eventos = Carga.Falha(e.mensagemAmigavel())
            }
        }
    }

    fun selecionar(id: Long) {
        if (id == selecionadoId) return
        aplicarSelecao(dispositivos.valorOuNull?.firstOrNull { it.id == id } ?: return)
        viewModelScope.launch { atualizarSelecionado() }
    }

    private fun aplicarSelecao(dispositivo: Dispositivo?) {
        selecionadoId = dispositivo?.id
        situacao = Carga.Carregando
        eventos = Carga.Carregando
        quantidadeDeEventos = PAGINA
        preencher(dispositivo)
    }

    private fun preencher(dispositivo: Dispositivo?) {
        nome = dispositivo?.nome.orEmpty()
        localizacao = dispositivo?.localizacao.orEmpty()
        areaId = dispositivo?.areaComumId?.toString().orEmpty()
    }

    fun carregarMaisEventos() {
        if (quantidadeDeEventos >= MAXIMO) return
        quantidadeDeEventos = (quantidadeDeEventos + PAGINA).coerceAtMost(MAXIMO)
        viewModelScope.launch { atualizarSelecionado() }
    }

    fun recarregar() {
        viewModelScope.launch { atualizar() }
    }

    fun ativar() {
        val id = identificador.trim()
        if (!FORMATO_IDENTIFICADOR.matches(id)) {
            mensagem = "O identificador tem de 3 a 50 letras, números, hífen ou sublinhado."
            return
        }
        if (codigo.isBlank()) {
            mensagem = "Informe o código de ativação entregue com o equipamento."
            return
        }
        executar {
            val ativado = repositorio.ativar(
                AtivacaoDeDispositivo(id, codigo.trim(), novoNome.trim().ifBlank { null }, novaLocalizacao.trim().ifBlank { null })
            )
            identificador = ""
            codigo = ""
            novoNome = ""
            novaLocalizacao = ""
            atualizar()
            aplicarSelecao(ativado)
            atualizarSelecionado()
            "Equipamento ${ativado.deviceId} ativado neste condomínio."
        }
    }

    fun salvar() {
        val id = selecionadoId ?: return
        if (nome.isBlank()) {
            mensagem = "Informe o nome de exibição."
            return
        }
        executar {
            preencher(
                repositorio.configurar(id, ConfiguracaoDoDispositivo(nome.trim(), localizacao.trim().ifBlank { null }, areaId.toLongOrNull()))
            )
            atualizar()
            "Configuração gravada."
        }
    }

    fun desativar() {
        val id = selecionadoId ?: return
        executar {
            repositorio.desativar(id)
            atualizar()
            "Equipamento desativado. Visitantes e cadastros continuam disponíveis."
        }
    }

    private fun executar(acao: suspend () -> String) {
        if (ocupado) return
        ocupado = true
        viewModelScope.launch {
            mensagem = try {
                acao()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.mensagemAmigavel()
            } finally {
                ocupado = false
            }
        }
    }

    companion object {
        const val INTERVALO_MS = 10_000L
        private const val PAGINA = 20
        private const val MAXIMO = 100
        val FORMATO_IDENTIFICADOR = Regex("^[A-Za-z0-9_-]{3,50}$")
    }
}
