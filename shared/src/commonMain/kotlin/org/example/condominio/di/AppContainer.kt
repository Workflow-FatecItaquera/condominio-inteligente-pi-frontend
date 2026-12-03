package org.example.condominio.di

import androidx.lifecycle.ViewModel
import kotlinx.serialization.json.JsonObject
import org.example.condominio.data.remote.ApiClient
import org.example.condominio.data.repository.RepositorioRemotoApartamento
import org.example.condominio.data.repository.RepositorioRemotoAreaComum
import org.example.condominio.data.repository.RepositorioRemotoAutenticacao
import org.example.condominio.data.repository.RepositorioRemotoCobranca
import org.example.condominio.data.repository.RepositorioRemotoCondominio
import org.example.condominio.data.repository.RepositorioRemotoDespesa
import org.example.condominio.data.repository.RepositorioRemotoEncomenda
import org.example.condominio.data.repository.RepositorioRemotoImagem
import org.example.condominio.data.repository.RepositorioRemotoOcorrencia
import org.example.condominio.data.repository.RepositorioRemotoPagamento
import org.example.condominio.data.repository.RepositorioRemotoReserva
import org.example.condominio.data.repository.RepositorioRemotoUsuario
import org.example.condominio.data.repository.RepositorioRemotoVisita
import org.example.condominio.data.repository.RepositorioRemotoVisitante
import org.example.condominio.data.session.SessaoAuth

/**
 * Contêiner de dependências da aplicação. É um ViewModel para sobreviver a rotações de tela no Android.
 * Mantém a sessão de autenticação (token JWT) e os repositórios remotos compartilhados.
 */
class AppContainer : ViewModel() {
    val sessao = SessaoAuth()
    val api = ApiClient(sessao)

    val autenticacao = RepositorioRemotoAutenticacao(api)
    val usuarios = RepositorioRemotoUsuario(api)
    val condominios = RepositorioRemotoCondominio(api)
    val apartamentos = RepositorioRemotoApartamento(api)
    val visitantes = RepositorioRemotoVisitante(api) { sessao.condominio }
    val visitas = RepositorioRemotoVisita(api) { sessao.condominio }
    val reservas = RepositorioRemotoReserva(api)
    val areasComuns = RepositorioRemotoAreaComum(api)
    val pagamentos = RepositorioRemotoPagamento(api)
    val cobrancas = RepositorioRemotoCobranca(api)
    val despesas = RepositorioRemotoDespesa(api)
    val ocorrencias = RepositorioRemotoOcorrencia(api)
    val encomendas = RepositorioRemotoEncomenda(api)
    val imagens = RepositorioRemotoImagem(api, sessao)

    /** Identidade (token e dados) entregue de uma carga do portal à seguinte; vale uma única vez. */
    var identidadeEmTransito: Pair<String, JsonObject>? = null

    override fun onCleared() {
        api.fechar()
    }
}
