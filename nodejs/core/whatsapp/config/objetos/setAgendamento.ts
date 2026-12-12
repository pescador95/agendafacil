export const agendamento = {};

export async function setAgendamento(
    chatId,
    pessoaAgendamento?,
    tipoAgendamento?,
    profissionalAgendamento?,
    organizacaoAgendamento?,
    endereco?,
    celularOrganizacao?,
    dataAgendamento?,
    horarioAgendamento?
) {
    if (!agendamento[chatId]) {
        agendamento[chatId] = {};
    }

    if (pessoaAgendamento) {
        agendamento[chatId].pessoaAgendamento = pessoaAgendamento;
    }
    if (tipoAgendamento) {
        agendamento[chatId].tipoAgendamento = tipoAgendamento;
    }
    if (profissionalAgendamento) {
        agendamento[chatId].profissionalAgendamento = profissionalAgendamento;
    }
    if (organizacaoAgendamento) {
        agendamento[chatId].organizacaoAgendamento = organizacaoAgendamento;
    }
    if (endereco) {
        agendamento[chatId].endereco = endereco;
    }
    if (celularOrganizacao) {
        agendamento[chatId].celularOrganizacao = celularOrganizacao;
    }
    if (dataAgendamento) {
        agendamento[chatId].dataAgendamento = dataAgendamento;
    }
    if (horarioAgendamento) {
        agendamento[chatId].horarioAgendamento = horarioAgendamento;
    }
}

export async function getAgendamentoOrganizacao(chatId) {
    if (!agendamento[chatId]) {
        agendamento[chatId] = {};
    }

    const organizacao = agendamento[chatId]?.organizacaoAgendamento;
    if (organizacao) {
        return organizacao;
    }
    return null;
}

export async function getAgendamentoData(chatId) {
    if (!agendamento[chatId]) {
        agendamento[chatId] = {};
    }

    const data = agendamento[chatId]?.dataAgendamento;
    if (data) {
        return data;
    }
    return null;
}

export async function getAgendamentoTipo(chatId) {
    if (!agendamento[chatId]) {
        agendamento[chatId] = {};
    }

    const tipo = agendamento[chatId]?.tipoAgendamento;
    if (tipo) {
        return tipo;
    }
    return null;
}

export async function getAgendamentoProfissional(chatId) {
    if (!agendamento[chatId]) {
        agendamento[chatId] = {};
    }

    const profissional = agendamento[chatId]?.profissionalAgendamento;
    if (profissional) {
        return profissional;
    }
    return null;
}

export async function getAgendamentoHorario(chatId) {
    if (!agendamento[chatId]) {
        agendamento[chatId] = {};
    }

    const horario = agendamento[chatId]?.horarioAgendamento;
    if (horario) {
        return horario;
    }
    return null;
}
