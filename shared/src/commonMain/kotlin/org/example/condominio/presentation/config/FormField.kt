package org.example.condominio.presentation.config

enum class TipoCampo {
    TEXTO, SENHA, NUMERO, DECIMAL, DATA, DATA_HORA, BOOLEANO, OPCAO, RELACIONAMENTO
}

data class OpcaoCampo(val valor: String, val texto: String)

data class CampoFormulario(
    val chave: String,
    val rotulo: String,
    val tipo: TipoCampo = TipoCampo.TEXTO,
    val obrigatorio: Boolean = true,
    val dica: String = "",
    val opcoes: List<OpcaoCampo> = emptyList(),
    val somenteLeitura: Boolean = false
)

data class CampoLista(val chave: String, val rotulo: String)
