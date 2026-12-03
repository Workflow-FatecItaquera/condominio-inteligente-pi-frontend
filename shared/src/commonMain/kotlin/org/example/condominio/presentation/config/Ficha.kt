package org.example.condominio.presentation.config

import org.example.condominio.domain.model.*
import org.example.condominio.presentation.config.Servico.*
import org.example.condominio.util.*

data class Vinculo(val servico: Servico, val id: Long)
data class Ficha(val titulo: String, val grupo: String, val campos: List<Pair<String,String>>, val vinculos: List<Vinculo> = emptyList())

private fun situacaoDoCondominio(status: String?) = when (status) {
    "PENDENTE" -> "Aguardando verificação"
    "VERIFICADO" -> "Verificado"
    "REJEITADO" -> "Recusado"
    null -> "—"
    else -> "Suspenso"
}

private fun situacaoDaFoto(temFoto: Boolean, referenciaAntiga: String?) =
    if (temFoto) "Fotografia enviada" else referenciaAntiga.textoOuTraco()

/** Fotografia dos registros que a têm: referência (nula quando não há) e nome para o espaço reservado. */
fun Entidade.fotografia(): Pair<String?, String>? = when (this) {
    is Visitante -> referenciaDaFoto to nome
    is Visita -> visitante.referenciaDaFoto to nome
    // Nos demais cadastros o quadro só aparece quando há fotografia.
    is AreaComum -> referenciaDaFoto?.let { it to nome }
    is Condominio -> referenciaDaFoto?.let { it to nome }
    is Usuario -> referenciaDaFoto?.let { it to nome }
    else -> null
}

fun Entidade.ficha(): Ficha = when (this) {
    is Condominio -> Ficha(nome, cidade, listOf("Endereço" to "$rua, $numero", "Bairro" to bairro, "Cidade" to cidade, "CNPJ" to cnpj, "UF" to uf.textoOuTraco(), "CEP" to cep.textoOuTraco(), "Descrição" to descricao.textoOuTraco(), "Situação" to situacaoDoCondominio(statusVerificacao), "Foto" to situacaoDaFoto(temFoto, foto)))
    is Apartamento -> Ficha("Bloco $bloco · Apto $numero", bloco, listOf("Andar" to andar, "Interfone" to interfone.textoOuTraco(), "Número" to numero.toString()), listOf(Vinculo(CONDOMINIOS, condominioId)))
    is AreaComum -> Ficha(nome, tipo, listOf("Tipo" to tipo, "Capacidade" to "$capacidade pessoas", "Foto" to situacaoDaFoto(temFoto, foto)), listOf(Vinculo(CONDOMINIOS, condominioId)))
    is Reserva -> Ficha(motivo, inicio?.date.dataFormatada(), listOf("Início" to inicio.dataHoraFormatada(), "Término" to fim.dataHoraFormatada(), "Recorrência" to recorrencia.textoOuTraco()), listOf(Vinculo(AREAS, areaComumId), Vinculo(USUARIOS, usuarioId)))
    is Visitante -> Ficha(nome, situacao, listOf("Documento" to documento, "Telefone" to telefone.textoOuTraco(), "E-mail" to email.textoOuTraco(), "Cadastro" to dataRegistro.dataHoraFormatada(), "Foto" to situacaoDaFoto(temFoto, foto)))
    is Visita -> Ficha(nome, statusDaVisita(status), listOfNotNull(
        "Unidade" to unidade, "Início" to inicioPrevisto.instanteFormatado(), "Válida até" to fimPrevisto.instanteFormatado(),
        "Autorizada por" to autorizadoPor, "Documento" to visitante.documento, codigo?.takeIf { status == "AUTORIZADA" }?.let { "Código de entrada" to it },
        entradaEm?.let { "Entrada" to it.instanteFormatado() }, saidaEm?.let { "Saída" to it.instanteFormatado() },
        motivo?.let { "Motivo" to it }, "Foto" to situacaoDaFoto(visitante.temFoto, visitante.foto)
    ), listOf(Vinculo(VISITANTES, visitante.id), Vinculo(APARTAMENTOS, apartamentoId)))
    is Encomenda -> Ficha(descricao, status, listOf("Código" to codigo, "Recebida em" to recebidaEm.dataHoraFormatada(), "Retirada em" to retiradaEm.dataHoraFormatada()), listOf(Vinculo(APARTAMENTOS, apartamentoId)))
    is Ocorrencia -> Ficha(descricao, status, listOf("Categoria" to categoria, "Situação" to status, "Abertura" to criadaEm.dataHoraFormatada(), "Quem pode ver" to rotuloDaVisibilidade(visibilidade)), listOf(Vinculo(CONDOMINIOS, condominioId)))
    is Cobranca -> Ficha(descricao, competencia, listOf("Valor" to valor.moeda(), "Vencimento" to vencimento.dataFormatada(), "Competência" to competencia), listOf(Vinculo(APARTAMENTOS, apartamentoId)))
    is Pagamento -> Ficha(valor.moeda(), formaPagamento, listOf("Valor" to valor.moeda(), "Data" to dataPagamento.dataFormatada(), "Forma" to formaPagamento), listOf(Vinculo(COBRANCAS, cobrancaId), Vinculo(USUARIOS, confirmadoPorId)))
    is Despesa -> Ficha(descricao, categoria, listOf("Valor" to valor.moeda(), "Vencimento" to vencimento.dataFormatada(), "Pagamento" to dataPagamento.dataFormatada()), listOf(Vinculo(CONDOMINIOS, condominioId)))
    is Usuario -> Ficha(nome, if (papelGlobal == "ADMIN") "Administrador da plataforma" else "Conta de usuário", listOf("E-mail" to email.textoOuTraco(), "Telefone" to telefone.textoOuTraco(), "CPF" to cpf, "Cadastro" to dataCadastro.dataHoraFormatada(), "Foto" to situacaoDaFoto(temFoto, foto)))
}
