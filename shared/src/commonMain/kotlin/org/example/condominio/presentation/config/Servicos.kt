package org.example.condominio.presentation.config

enum class Servico(val id: String, val titulo: String, val singular: String, val icone: String, val guia: String) {
    AREAS("areascomuns", "Áreas comuns", "área comum", "sun", "Consulte a capacidade de cada espaço e os horários das reservas."),
    RESERVAS("reservas", "Reservas", "reserva", "cal", "Escolha o espaço e consulte a agenda antes de reservar."),
    VISITANTES("visitantes", "Visitantes", "visitante", "pass", "Guarde o nome, o documento e a foto de quem costuma visitar a unidade."),
    VISITAS("visitas", "Visitas", "visita", "clock", "Agende a visita com antecedência; a portaria confere a foto na chegada."),
    ENCOMENDAS("encomendas", "Encomendas", "encomenda", "box", "A portaria registra o recebimento e a retirada de cada encomenda."),
    OCORRENCIAS("ocorrencias", "Ocorrências", "ocorrência", "flag", "Abra um relato para acompanhar o andamento da ocorrência."),
    COBRANCAS("cobrancas", "Cobranças", "cobrança", "wallet", "Confira a unidade, a competência e o vencimento."),
    PAGAMENTOS("pagamentos", "Pagamentos", "pagamento", "wallet", "Cada pagamento identifica a cobrança de origem e quem o confirmou."),
    DESPESAS("despesas", "Despesas", "despesa", "chart", "Consulte a categoria, o vencimento e a data de pagamento."),
    USUARIOS("usuarios", "Usuários", "usuário", "person", "Moradores e porteiros do condomínio. O síndico pode cadastrar novas pessoas."),
    APARTAMENTOS("apartamentos", "Apartamentos", "apartamento", "home", "Identifique cada unidade pelo condomínio, bloco e número."),
    CONDOMINIOS("condominios", "Condomínios", "condomínio", "building", "Consulte o endereço e os apartamentos de cada condomínio.");

    val dependencias: List<Servico>
        get() = when (this) {
            AREAS, OCORRENCIAS, DESPESAS, APARTAMENTOS -> listOf(CONDOMINIOS)
            RESERVAS -> listOf(AREAS, USUARIOS)
            VISITAS -> listOf(VISITANTES, APARTAMENTOS)
            VISITANTES -> listOf(VISITAS)
            ENCOMENDAS, COBRANCAS -> listOf(APARTAMENTOS)
            PAGAMENTOS -> listOf(COBRANCAS, USUARIOS)
            CONDOMINIOS -> listOf(APARTAMENTOS)
            USUARIOS -> listOf(APARTAMENTOS)
        }
}

/** O que a conta pode fazer com um cadastro, conforme o menu enviado pelo servidor. */
data class Acesso(val consultar: Boolean, val criar: Boolean, val editar: Boolean, val excluir: Boolean)
