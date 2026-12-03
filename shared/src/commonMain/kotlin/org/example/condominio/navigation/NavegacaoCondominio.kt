package org.example.condominio.navigation

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.*
import androidx.navigation3.ui.NavDisplay
import kotlinx.coroutines.CancellationException
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.di.AppContainer
import org.example.condominio.navigation.PaginaLume.*
import org.example.condominio.portal.*
import org.example.condominio.presentation.config.Catalogo
import org.example.condominio.presentation.config.Servico
import org.example.condominio.presentation.config.Servico.*
import org.example.condominio.presentation.config.LocalCatalogo
import org.example.condominio.presentation.config.lembrarCatalogo
import org.example.condominio.presentation.components.*
import org.example.condominio.presentation.portaria.CentralPortariaTela
import org.example.condominio.presentation.screens.auth.*
import org.example.condominio.presentation.screens.equipamento.*
import org.example.condominio.presentation.viewmodel.AuthViewModel

@Composable
fun NavegacaoCondominio(container:AppContainer) {
    val sessao=container.sessao
    // Fica acima da chave da sessão: quem pediu "Cadastrar meu condomínio" chega ao formulário depois de entrar.
    val querCadastrarCondominio=remember { mutableStateOf(false) }
    key(sessao.token,sessao.condominio,sessao.papel) {
        SessaoCondominio(container,querCadastrarCondominio)
    }
}

@Composable
private fun SessaoCondominio(container: AppContainer, querCadastrarCondominio: MutableState<Boolean>) {
    val sessao=container.sessao
    val portal=remember { Portal(container) }
    val autenticado=sessao.autenticado
    val pilha=rememberNavBackStack(configuracaoNavegacao,Destino(if(autenticado) INICIO else BOAS_VINDAS))
    val atual=pilha.last() as Destino
    fun voltar(){if(pilha.size>1)pilha.removeAt(pilha.lastIndex)}
    fun ir(d:Destino){
        if(pilha.last()==d)return
        if(d.pagina in listOf(INICIO,SERVICOS,ATIVIDADES,PERFIL)){
            while(pilha.size>1)pilha.removeAt(pilha.lastIndex)
            if(d.pagina==INICIO)return
        }
        pilha.add(d)
    }
    if(autenticado) {
        var erro by remember { mutableStateOf<String?>(null) }
        var tentativa by remember { mutableIntStateOf(0) }
        LaunchedEffect(portal.versao,tentativa){
            try{portal.carregar();erro=null}catch(e:CancellationException){throw e}catch(e:Exception){erro=e.mensagemAmigavel()}
        }
        if(erro!=null || portal.me.isEmpty()){
            Pagina { Marca();if(erro!=null){EstadoVazio("Não foi possível carregar o seu acesso",erro.orEmpty(),Expressao.TRISTE,"Tentar novamente",{tentativa++});BotaoSecundario("Sair",sessao::encerrar)}else Carregamento("Preparando o seu acesso…") }
            return
        }
    }
    val catalogo = if (autenticado) lembrarCatalogo(container, portal) else null
    LaunchedEffect(autenticado,querCadastrarCondominio.value) {
        if(autenticado && querCadastrarCondominio.value){
            querCadastrarCondominio.value=false
            ir(Destino(FORMULARIO,CONDOMINIOS.id))
        }
    }
    fun entrarPeloSite(){querCadastrarCondominio.value=false;ir(Destino(LOGIN))}
    fun criarConta(paraCondominio:Boolean){querCadastrarCondominio.value=paraCondominio;ir(Destino(CADASTRO))}
    @Composable
    fun PaginaComercial()=SiteTela({entrarPeloSite()},{criarConta(false)},aoCadastrarCondominio={criarConta(true)})
    CompositionLocalProvider(LocalPortal provides portal) {
        val telas:@Composable ()->Unit = {
            NavDisplay(backStack=pilha,onBack=::voltar,entryProvider=entryProvider { entry<Destino> { d ->
                if(!autenticado){
                    val vm=viewModel { AuthViewModel(container.autenticacao,sessao) }
                    when(d.pagina){
                        LOGIN -> LoginScreen(vm,{}, {ir(Destino(CADASTRO))},{ir(Destino(RECUPERAR))})
                        CADASTRO -> CadastroPublicoScreen(vm,{}, {ir(Destino(LOGIN))},querCadastrarCondominio.value)
                        RECUPERAR -> RecuperarTela {ir(Destino(LOGIN))}
                        INTRO -> Introducao({ir(Destino(LOGIN))},{ir(Destino(CADASTRO))})
                        SITE_PUBLICO -> PaginaComercial()
                        // A Web começa na página comercial; os aplicativos, na entrada.
                        else -> if(LocalPlataforma.current==Plataforma.WEB) PaginaComercial()
                            else BoasVindas({ir(Destino(LOGIN))},{criarConta(false)},{ir(Destino(INTRO))})
                    }
                }else if(d.pagina==CREDENCIAL) TelaDeCadastro(catalogo!!,lista(VISITAS),::ir,::voltar)
                else if(d.pagina in listOf(LISTA,DETALHE,FORMULARIO,AGENDA) && d.servico in CADASTROS) TelaDeCadastro(catalogo!!,d,::ir,::voltar)
                else when(d.pagina){
                    REGRAS -> RegrasPortal(::ir)
                    CENTRAL_PORTARIA -> CentralPortariaTela(::ir)
                    EQUIPAMENTOS -> EquipamentosTela(::ir)
                    PLATAFORMA_IOT -> PlataformaIotTela()
                    INICIO -> InicioPortal(::ir)
                    SERVICOS -> ServicosPortal(::ir)
                    LISTA -> ListaPortal(d,::ir)
                    DETALHE -> DetalhePortal(d,::ir,::voltar)
                    FORMULARIO -> FormularioPortal(d,::voltar)
                    PERFIL -> PerfilPortal(::ir)
                    PRIMEIRO_ACESSO -> VinculoPortal(::ir,::voltar)
                    SEGURANCA -> SenhaPortal()
                    APROVACOES,ATIVIDADES,HISTORICO,PERMISSOES,FINANCAS -> GestaoPortal(d,::ir)
                    SITE_PUBLICO -> SiteTela({ir(Destino(INICIO))},{ir(Destino(INICIO))})
                    else -> InicioPortal(::ir)
                }
            } })
        }
        if(autenticado)Moldura(atual,::ir,::voltar,conteudo=telas) else telas()
    }
}

/** Cadastros com telas próprias (repositório, ViewModel, formulário e listagem). */
private val CADASTROS: Set<Servico> = Servico.entries.toSet()

/** Primeiro nível: troca de cadastro pelo menu. Segundo nível: listagem, detalhe e formulário. */
@Composable
private fun TelaDeCadastro(catalogo: Catalogo, d: Destino, ir: (Destino) -> Unit, voltar: () -> Unit) {
    val s = d.servico ?: return
    val portal = LocalPortal.current
    // Também recarrega depois de uma ação de fluxo, que muda a versão do portal.
    LaunchedEffect(s, d.pagina, portal.versao) { catalogo.carregarCom(s) }
    CompositionLocalProvider(LocalCatalogo provides catalogo, LocalServico provides s) {
        when (d.pagina) {
            DETALHE -> DetalheScreen(s, d.id, ir, voltar)
            FORMULARIO -> FormularioModulo(d, voltar) { portal.confirmar("Registro gravado."); voltar() }
            AGENDA -> AgendaScreen(d.areaId, ir)
            else -> ListaScreen(s, ir)
        }
    }
}
