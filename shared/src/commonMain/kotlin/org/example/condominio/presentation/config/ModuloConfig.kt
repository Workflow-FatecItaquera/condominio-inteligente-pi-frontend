package org.example.condominio.presentation.config

data class ModuloConfig(
    val id: String,
    val titulo: String,
    val camposCriacao: List<CampoFormulario>,
    val camposEdicao: List<CampoFormulario> = camposCriacao,
    val camposLista: List<CampoLista>,
    val apoio: Boolean = false
)
