import {agendamento} from "./setAgendamento.js";

import {agendamentoConfirmado} from "./setAgendamentoConfirmado.js";

import {listaAgendamentosReagendar} from "./setAgendamentosReagendar.js";

import {dataDisponivel, dataEscolhida} from "./setData.js";

import {horarioDisponivel} from "./setHorario.js";

import {organizacaoDisponivel} from "./setOrganizacao.js";

import {pessoa} from "./setPessoa.js";

import {profissionalDisponivel} from "./setProfissional.js";

import {reagendamentoConfirmado} from "./setReagendamentoConfirmado.js";

import {botStates} from "./setState.js";

import {tipoDisponivel} from "./setTipo.js";


export async function limparAgedamentoById(chatId) {
    if (agendamento[chatId]) {
        delete agendamento[chatId];
    }
    if (agendamentoConfirmado[chatId]) {
        delete agendamentoConfirmado[chatId];
    }
    if (dataDisponivel[chatId]) {
        delete dataDisponivel[chatId];
    }
    if (dataEscolhida[chatId]) {
        delete dataEscolhida[chatId];
    }
    if (horarioDisponivel[chatId]) {
        delete horarioDisponivel[chatId];
    }
    if (organizacaoDisponivel[chatId]) {
        delete organizacaoDisponivel[chatId];
    }
    if (profissionalDisponivel[chatId]) {
        delete profissionalDisponivel[chatId];
    }
    if (tipoDisponivel[chatId]) {
        delete tipoDisponivel[chatId];
    }
    if (listaAgendamentosReagendar[chatId]) {
        delete listaAgendamentosReagendar[chatId];
    }
    if (reagendamentoConfirmado[chatId]) {
        delete reagendamentoConfirmado[chatId];
    }
    if (pessoa[chatId]) {
        delete pessoa[chatId];
    }
    if (botStates[chatId]) {
        delete botStates[chatId].reagendar;
        delete botStates[chatId].comPreferencia;
    }
}

export async function limparBotStateById(chatId) {
    if (botStates[chatId]) {
        delete botStates[chatId];
    }
    limparAgedamentoById(chatId);
}