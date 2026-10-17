package org.example.condominio.presentation.screens.crud

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.condominio.presentation.components.BotaoExcluir
import org.example.condominio.presentation.components.BotaoPrimario
import org.example.condominio.presentation.components.BotaoSecundario
import org.example.condominio.presentation.components.CampoBooleano
import org.example.condominio.presentation.components.CampoSelecao
import org.example.condominio.presentation.components.CampoTexto
import org.example.condominio.presentation.components.ConfirmarDialogo
import org.example.condominio.presentation.components.CorCampo
import org.example.condominio.presentation.components.CorTexto
import org.example.condominio.presentation.components.CorTextoSecundario
import org.example.condominio.presentation.components.MensagemDialogo
import org.example.condominio.presentation.components.TelaBase
import org.example.condominio.presentation.config.ModuloConfig
import org.example.condominio.presentation.config.TipoCampo

private enum class ModoFormulario { CADASTRO, EDICAO }

@Composable
fun CrudScreen(modulo: ModuloConfig, aoVoltar: () -> Unit) {
    var mostrarFormulario by remember(modulo.id) { mutableStateOf(false) }
    var modoFormulario by remember(modulo.id) { mutableStateOf(ModoFormulario.CADASTRO) }
    var confirmarCancelar by remember(modulo.id) { mutableStateOf(false) }
    var confirmarExcluir by remember(modulo.id) { mutableStateOf(false) }
    var mostrarAviso by remember(modulo.id) { mutableStateOf(false) }

    if (!mostrarFormulario) {
        TelaBase(modulo.titulo, "Gerenciamento de ${modulo.titulo.lowercase()}") {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BotaoSecundario(
                        "Voltar à Home",
                        aoClicar = aoVoltar,
                        modificador = Modifier.weight(1f)
                    )
                    BotaoPrimario(
                        "+ Criar",
                        aoClicar = {
                            modoFormulario = ModoFormulario.CADASTRO
                            mostrarFormulario = true
                        },
                        modificador = Modifier.weight(1f)
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp))
                        .background(CorCampo).padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Nenhum registro para exibir", fontWeight = FontWeight.SemiBold, color = CorTexto)
                    Text(
                        "Esta versão contém somente as telas. A listagem não possui dados de exemplo.",
                        fontSize = 13.sp,
                        color = CorTextoSecundario
                    )
                }

                BotaoSecundario(
                    "Visualizar formulário de edição",
                    aoClicar = {
                        modoFormulario = ModoFormulario.EDICAO
                        mostrarFormulario = true
                    }
                )
                Text(
                    "A edição e a exclusão estão disponíveis apenas como demonstração visual; não existem registros carregados.",
                    fontSize = 12.sp,
                    color = CorTextoSecundario
                )
            }
        }
    } else {
        FormularioModulo(
            modulo = modulo,
            modo = modoFormulario,
            aoVoltar = { confirmarCancelar = true },
            aoSalvar = { mostrarAviso = true },
            aoExcluir = { confirmarExcluir = true }
        )
    }

    if (confirmarCancelar) {
        ConfirmarDialogo(
            titulo = "Descartar preenchimento?",
            mensagem = "Os campos preenchidos nesta tela serão limpos.",
            aoCancelar = { confirmarCancelar = false },
            aoConfirmar = {
                confirmarCancelar = false
                mostrarFormulario = false
            },
            textoConfirmar = "Descartar",
            perigo = true
        )
    }

    if (confirmarExcluir) {
        ConfirmarDialogo(
            titulo = "Excluir registro?",
            mensagem = "Esta é apenas uma demonstração visual. Nenhum registro será excluído.",
            aoCancelar = { confirmarExcluir = false },
            aoConfirmar = {
                confirmarExcluir = false
                mostrarAviso = true
            },
            textoConfirmar = "Confirmar",
            perigo = true
        )
    }

    if (mostrarAviso) {
        MensagemDialogo(
            titulo = "Somente interface",
            mensagem = "As telas estão implementadas em Compose, mas não existe conexão com servidor nem armazenamento de dados nesta versão.",
            aoFechar = { mostrarAviso = false }
        )
    }
}

@Composable
private fun FormularioModulo(
    modulo: ModuloConfig,
    modo: ModoFormulario,
    aoVoltar: () -> Unit,
    aoSalvar: () -> Unit,
    aoExcluir: () -> Unit
) {
    val campos = if (modo == ModoFormulario.CADASTRO) modulo.camposCriacao else modulo.camposEdicao
    val valores = remember(modulo.id, modo) {
        mutableStateMapOf<String, String>().apply {
            campos.forEach { campo ->
                put(campo.chave, if (campo.tipo == TipoCampo.BOOLEANO) "false" else "")
            }
        }
    }

    val limparCampos = {
        campos.forEach { campo ->
            valores[campo.chave] = if (campo.tipo == TipoCampo.BOOLEANO) "false" else ""
        }
    }

    TelaBase(
        if (modo == ModoFormulario.CADASTRO) "Cadastrar ${modulo.titulo.lowercase()}" else "Editar ${modulo.titulo.lowercase()}",
        "Preencha os campos para visualizar o formulário"
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            campos.forEach { campo ->
                val valor = valores[campo.chave].orEmpty()
                when (campo.tipo) {
                    TipoCampo.OPCAO -> CampoSelecao(
                        campo.rotulo,
                        valor,
                        campo.opcoes.map { it.valor to it.texto },
                        { valores[campo.chave] = it },
                        campo.dica.ifBlank { "Selecione" }
                    )
                    TipoCampo.BOOLEANO -> CampoBooleano(campo.rotulo, valor, { valores[campo.chave] = it })
                    TipoCampo.RELACIONAMENTO, TipoCampo.NUMERO -> CampoTexto(
                        campo.rotulo,
                        valor,
                        { entrada -> valores[campo.chave] = entrada.filter { it.isDigit() } },
                        campo.dica.ifBlank { "Informe o número" },
                        habilitado = !campo.somenteLeitura
                    )
                    else -> CampoTexto(
                        campo.rotulo,
                        valor,
                        { valores[campo.chave] = it },
                        campo.dica,
                        senha = campo.tipo == TipoCampo.SENHA,
                        habilitado = !campo.somenteLeitura
                    )
                }
                if (campo.somenteLeitura) {
                    Text("Campo apenas para visualização.", fontSize = 11.sp, color = CorTextoSecundario)
                }
            }

            BotaoPrimario("Gravar", aoClicar = aoSalvar)
            BotaoSecundario("Limpar Campos", aoClicar = limparCampos)
            if (modo == ModoFormulario.EDICAO) {
                BotaoExcluir("Excluir", aoClicar = aoExcluir, modificador = Modifier.fillMaxWidth())
            }
            Text(
                "← Voltar",
                fontSize = 13.sp,
                color = CorTextoSecundario,
                modifier = Modifier.clickable { aoVoltar() }.padding(vertical = 6.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Modo de interface: os dados não são gravados, enviados ou mantidos ao sair desta tela.",
                fontSize = 12.sp,
                color = CorTextoSecundario
            )
        }
    }
}
