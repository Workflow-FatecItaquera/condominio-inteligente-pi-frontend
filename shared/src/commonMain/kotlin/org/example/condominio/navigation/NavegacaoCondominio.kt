package org.example.condominio.navigation

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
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
    // Fica acima da chave da sessão: a jornada escolhida antes do cadastro continua depois de entrar.
    val jornada=rememberSaveable { mutableStateOf("") }
    key(sessao.token,sessao.condominio,sessao.papel) {
        SessaoCondominio(container,jornada)
    }
}

@Composable
private fun SessaoCondominio(container: AppContainer, jornada: MutableState<String>) {
    val sessao=container.sessao
    val portal=remember { Portal(container) }
    val autenticado=sessao.autenticado
    val pilha=rememberNavBackStack(configuracaoNavegacao,Destino(if(autenticado) INICIO else BOAS_VINDAS))
    val atual=pilha.last() as Destino
    fun voltar(){if(pilha.size>1)pilha.removeAt(pilha.lastIndex)}
    fun ir(d:Destino){
        if(pilha.last()==d)return
        // Antes de entrar, voltar a uma tela já aberta não a empilha outra vez.
        if(!autenticado && d in pilha){while(pilha.last()!=d)pilha.removeAt(pilha.lastIndex);return}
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
    // A jornada só sobrevive no caminho que leva a entrar: voltar ou sair dele a descarta.
    LaunchedEffect(atual.pagina) { if(!autenticado && atual.pagina !in listOf(CADASTRO,LOGIN,RECUPERAR)) jornada.value="" }
    // Depois de entrar, a jornada é consumida uma única vez. O servidor continua decidindo o que a conta pode.
    LaunchedEffect(autenticado) {
        if(autenticado){
            val escolhida=Jornada.entries.find { it.name==jornada.value }
            jornada.value=""
            if(escolhida==Jornada.ENCONTRAR && !portal.administraPlataforma) ir(Destino(PRIMEIRO_ACESSO))
            if(escolhida==Jornada.CADASTRAR && portal.modulo(CONDOMINIOS.id)?.texto("criar")=="true") ir(Destino(FORMULARIO,CONDOMINIOS.id))
        }
    }
    fun entrar(){jornada.value="";ir(Destino(LOGIN))}
    fun criarConta()=ir(Destino(JORNADA))
    @Composable
    fun PaginaComercial()=SiteTela({entrar()},{criarConta()})
    CompositionLocalProvider(LocalPortal provides portal) {
        val telas:@Composable ()->Unit = {
            NavDisplay(backStack=pilha,onBack=::voltar,entryProvider=entryProvider { entry<Destino> { d ->
                if(!autenticado){
                    val vm=viewModel { AuthViewModel(container.autenticacao,sessao) }
                    when(d.pagina){
                        LOGIN -> LoginScreen(vm,{}, {criarConta()},{ir(Destino(RECUPERAR))})
                        JORNADA -> EscolhaJornada({jornada.value=it.name;ir(Destino(CADASTRO))},{entrar()},::voltar)
                        CADASTRO -> CadastroPublicoScreen(vm,{}, {ir(Destino(LOGIN))},Jornada.entries.find { it.name==jornada.value },::voltar)
                        RECUPERAR -> RecuperarTela {ir(Destino(LOGIN))}
                        INTRO -> Introducao({entrar()},{criarConta()})
                        SITE_PUBLICO -> PaginaComercial()
                        // A Web começa na página comercial; os aplicativos, na entrada.
                        else -> if(LocalPlataforma.current==Plataforma.WEB) PaginaComercial()
                            else BoasVindas({entrar()},{criarConta()},{ir(Destino(INTRO))})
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
