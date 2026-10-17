package org.example.condominio.presentation.config.modules

import org.example.condominio.presentation.config.CampoFormulario
import org.example.condominio.presentation.config.OpcaoCampo
import org.example.condominio.presentation.config.TipoCampo

internal fun campoTexto(
    chave: String,
    rotulo: String,
    obrigatorio: Boolean = true,
    dica: String = ""
) = CampoFormulario(chave, rotulo, TipoCampo.TEXTO, obrigatorio, dica)

internal fun campoDataHora(
    chave: String,
    rotulo: String,
    obrigatorio: Boolean = true,
    somenteLeitura: Boolean = false
) = CampoFormulario(
    chave,
    rotulo,
    TipoCampo.DATA_HORA,
    obrigatorio,
    "AAAA-MM-DDTHH:mm:ss",
    somenteLeitura = somenteLeitura
)

internal fun campoEscolha(
    chave: String,
    rotulo: String,
    opcoes: List<String>,
    obrigatorio: Boolean = true
) = CampoFormulario(
    chave,
    rotulo,
    TipoCampo.OPCAO,
    obrigatorio,
    "Selecione",
    opcoes.map { OpcaoCampo(it, it) }
)

internal fun campoRelacionamento(
    chave: String,
    rotulo: String
) = CampoFormulario(
    chave,
    rotulo,
    TipoCampo.RELACIONAMENTO,
    true,
    "Informe o número de referência"
)

internal fun campoSenha(
    chave: String,
    rotulo: String
) = CampoFormulario(
    chave,
    rotulo,
    TipoCampo.SENHA,
    true,
    "Informe uma senha"
)
