package org.example.condominio.presentation.config

import org.example.condominio.domain.model.*
import org.example.condominio.presentation.config.Servico.*
import org.example.condominio.util.*

data class Vinculo(val servico: Servico, val id: Long)
data class Ficha(val titulo: String, val grupo: String, val campos: List<Pair<String,String>>, val vinculos: List<Vinculo> = emptyList())

fun Entidade.ficha(): Ficha = when (this) {
    is Condominio -> Ficha(nome, cidade, listOf("Endereço" to "$rua, $numero", "Bairro" to bairro, "Cidade" to cidade, "CNPJ" to cnpj, "Foto" to foto.textoOuTraco()))
    is Apartamento -> Ficha("Bloco $bloco · Apto $numero", bloco, listOf("Andar" to andar, "Interfone" to interfone.textoOuTraco()), listOf(Vinculo(CONDOMINIOS, condominioId)))
    is AreaComum -> Ficha(nome, tipo, listOf("Tipo" to tipo, "Capacidade" to "$capacidade pessoas", "Foto" to foto.textoOuTraco()), listOf(Vinculo(CONDOMINIOS, condominioId)))
    is Reserva -> Ficha(motivo, inicio?.date.dataFormatada(), listOf("Início" to inicio.dataHoraFormatada(), "Término" to fim.dataHoraFormatada(), "Recorrência" to recorrencia.textoOuTraco()), listOf(Vinculo(AREAS, areaComumId), Vinculo(USUARIOS, usuarioId)))
    is Visitante -> Ficha(nome, if (visitaAutorizada) "Autorizado" else "Sem autorização", listOf("Documento" to documento, "Última visita" to ultimaVisita.dataHoraFormatada(), "Telefone" to telefone.textoOuTraco(), "E-mail" to email.textoOuTraco(), "Cadastro" to dataRegistro.dataHoraFormatada(), "Foto" to foto.textoOuTraco()))
    is Encomenda -> Ficha(descricao, status, listOf("Código" to codigo, "Recebida em" to recebidaEm.dataHoraFormatada(), "Retirada em" to retiradaEm.dataHoraFormatada()), listOf(Vinculo(APARTAMENTOS, apartamentoId)))
    is Ocorrencia -> Ficha(descricao, status, listOf("Categoria" to categoria, "Abertura" to criadaEm.dataHoraFormatada()), listOf(Vinculo(CONDOMINIOS, condominioId)))
    is Cobranca -> Ficha(descricao, competencia, listOf("Valor" to valor.moeda(), "Vencimento" to vencimento.dataFormatada(), "Competência" to competencia), listOf(Vinculo(APARTAMENTOS, apartamentoId)))
    is Pagamento -> Ficha(valor.moeda(), formaPagamento, listOf("Data" to dataPagamento.dataFormatada(), "Forma" to formaPagamento), listOf(Vinculo(COBRANCAS, cobrancaId), Vinculo(USUARIOS, confirmadoPorId)))
    is Despesa -> Ficha(descricao, categoria, listOf("Valor" to valor.moeda(), "Vencimento" to vencimento.dataFormatada(), "Pagamento" to dataPagamento.dataFormatada()), listOf(Vinculo(CONDOMINIOS, condominioId)))
    is Usuario -> Ficha(nome, papeis.textoOuTraco(), listOf("E-mail" to email.textoOuTraco(), "Telefone" to telefone.textoOuTraco(), "CPF" to cpf, "Cadastro" to dataCadastro.dataHoraFormatada(), "Foto" to foto.textoOuTraco()))
}
