package org.example.condominio.presentation.config

import org.example.condominio.data.session.Papel
import org.example.condominio.data.session.Papel.*

enum class Servico(val id: String, val titulo: String, val singular: String, val icone: String, val guia: String) {
    AREAS("areascomuns", "Áreas comuns", "área comum", "sun", "Consulte a capacidade de cada espaço e os horários das reservas."),
    RESERVAS("reservas", "Reservas", "reserva", "cal", "Escolha o espaço e consulte a agenda antes de reservar."),
    VISITANTES("visitantes", "Visitantes", "visitante", "pass", "Confira o documento e a autorização antes de registrar uma visita."),
    ENCOMENDAS("encomendas", "Encomendas", "encomenda", "box", "O código acompanha a encomenda do recebimento até a retirada."),
    OCORRENCIAS("ocorrencias", "Ocorrências", "ocorrência", "flag", "Abra um relato para acompanhar o andamento da ocorrência."),
    COBRANCAS("cobrancas", "Cobranças", "cobrança", "wallet", "Confira a unidade, a competência e o vencimento."),
    PAGAMENTOS("pagamentos", "Pagamentos", "pagamento", "wallet", "Cada pagamento identifica a cobrança de origem e quem o confirmou."),
    DESPESAS("despesas", "Despesas", "despesa", "chart", "Consulte a categoria, o vencimento e a data de pagamento."),
    USUARIOS("usuarios", "Usuários", "usuário", "person", "Consulte os dados de contato e o perfil das contas cadastradas."),
    APARTAMENTOS("apartamentos", "Apartamentos", "apartamento", "home", "Identifique cada unidade pelo condomínio, bloco e número."),
    CONDOMINIOS("condominios", "Condomínios", "condomínio", "building", "Consulte o endereço e os apartamentos de cada condomínio.");

    fun acesso(papel: Papel): Acesso {
        val gestor = papel == ADMIN || papel == SINDICO
        val gravar = when (this) {
            CONDOMINIOS -> papel == ADMIN
            AREAS, APARTAMENTOS, COBRANCAS, DESPESAS, PAGAMENTOS, USUARIOS -> gestor
            VISITANTES -> papel != SINDICO
            RESERVAS -> papel != PORTARIA
            ENCOMENDAS -> papel == ADMIN || papel == PORTARIA
            OCORRENCIAS -> true
        }
        val consultar = when (this) {
            USUARIOS -> papel != MORADOR
            DESPESAS, PAGAMENTOS -> gestor
            COBRANCAS -> papel != PORTARIA
            else -> true
        }
        val editar = when (this) {
            CONDOMINIOS, OCORRENCIAS -> gestor
            else -> gravar
        }
        val excluir = when (this) {
            USUARIOS, CONDOMINIOS, ENCOMENDAS -> papel == ADMIN
            VISITANTES -> papel == ADMIN || papel == MORADOR
            else -> editar
        }
        return Acesso(consultar, gravar, editar, excluir)
    }
}

data class Acesso(val consultar: Boolean, val criar: Boolean, val editar: Boolean, val excluir: Boolean)

fun Papel.atalhos() = when (this) {
    MORADOR -> listOf(Servico.AREAS, Servico.VISITANTES, Servico.ENCOMENDAS, Servico.OCORRENCIAS)
    PORTARIA -> listOf(Servico.VISITANTES, Servico.ENCOMENDAS)
    SINDICO -> listOf(Servico.USUARIOS, Servico.RESERVAS, Servico.OCORRENCIAS, Servico.DESPESAS)
    ADMIN -> listOf(Servico.CONDOMINIOS, Servico.USUARIOS, Servico.APARTAMENTOS, Servico.AREAS)
}
