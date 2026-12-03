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
import org.example.condominio.presentation.components.*
import org.example.condominio.presentation.screens.auth.*
import org.example.condominio.presentation.viewmodel.AuthViewModel

@Composable
fun NavegacaoCondominio(container:AppContainer) {
    val sessao=container.sessao
    key(sessao.token,sessao.papel) {
        SessaoCondominio(container)
    }
}

@Composable
private fun SessaoCondominio(container: AppContainer) {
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
            Pagina { Marca();if(erro!=null){Text(erro.orEmpty());BotaoPrimario("Tentar novamente",{tentativa++});BotaoSecundario("Sair",sessao::encerrar)}else LinearProgressIndicator() }
            return
        }
    }
    CompositionLocalProvider(LocalPortal provides portal) {
        val telas:@Composable ()->Unit = {
            NavDisplay(backStack=pilha,onBack=::voltar,entryProvider=entryProvider { entry<Destino> { d ->
                if(!autenticado){
                    val vm=viewModel { AuthViewModel(container.autenticacao,sessao) }
                    when(d.pagina){
                        LOGIN -> LoginScreen(vm,{}, {ir(Destino(CADASTRO))},{ir(Destino(RECUPERAR))})
                        CADASTRO -> CadastroPublicoScreen(vm,{}, {ir(Destino(LOGIN))})
                        RECUPERAR -> RecuperarTela {ir(Destino(LOGIN))}
                        INTRO -> Introducao({ir(Destino(LOGIN))},{ir(Destino(CADASTRO))})
                        SITE_PUBLICO -> SiteTela({ir(Destino(LOGIN))},{ir(Destino(CADASTRO))})
                        else -> if(LocalPlataforma.current==Plataforma.WEB) SiteTela({ir(Destino(LOGIN))},{ir(Destino(CADASTRO))})
                                else BoasVindas({ir(Destino(LOGIN))},{ir(Destino(CADASTRO))},{ir(Destino(INTRO))})
                    }
                }else when(d.pagina){
                    REGRAS -> RegrasPortal(::ir)
                    INICIO -> InicioPortal(::ir)
                    SERVICOS -> ServicosPortal(::ir)
                    LISTA -> ListaPortal(d,::ir)
                    DETALHE -> DetalhePortal(d,::ir,::voltar)
                    FORMULARIO -> FormularioPortal(d,::voltar)
                    AGENDA -> AgendaPortal(d,::ir)
                    PERFIL -> PerfilPortal(::ir)
                    PRIMEIRO_ACESSO -> VinculoPortal(::voltar)
                    SEGURANCA -> SenhaPortal()
                    APROVACOES,ATIVIDADES,HISTORICO,PERMISSOES,CREDENCIAL,FINANCAS -> GestaoPortal(d,::ir)
                    SITE_PUBLICO -> SiteTela({ir(Destino(INICIO))},{ir(Destino(INICIO))})
                    else -> InicioPortal(::ir)
                }
            } })
        }
        if(autenticado)Moldura(atual,::ir,::voltar,conteudo=telas) else telas()
    }
}
