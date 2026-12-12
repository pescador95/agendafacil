export const agendamentoConfirmado = {};

export async function setAgendamentoConfirmado(
    chatId,
    newAgendamentoConfirmado,
    oldAgendamentoConfirmado?
) {
    if (!agendamentoConfirmado[chatId]) {
        agendamentoConfirmado[chatId] = {};
    }

    if (newAgendamentoConfirmado) {
        agendamentoConfirmado[chatId].newAgendamento = newAgendamentoConfirmado;
    }
    if (oldAgendamentoConfirmado) {
        agendamentoConfirmado[chatId].oldAgendamento = oldAgendamentoConfirmado;
    }
}

export async function getAgendamentoConfirmado(chatId) {
    if (!agendamentoConfirmado[chatId]) {
        agendamentoConfirmado[chatId] = {};
    }

    const listaAgendamento = agendamentoConfirmado[chatId]?.newAgendamento;
    if (listaAgendamento) {
        return listaAgendamento || null;
    }
    return null;
}