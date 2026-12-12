import {listaOpcoes} from "../../../whatsapp/commands/opcoes.js";

import {setState} from "../../../whatsapp/config/objetos/setState.js";

import {setTipoDisponivel} from "../../../whatsapp/config/objetos/setTipo.js";

import {listarTiposAgendamentoByOrganizacaoBot} from "../../../webhooks/agendamento/tipoAgendamentoWebhooks.js";
import {reportError} from "../../../telemetry.js";

export async function montarTiposAgendamentoByOrganizacao(msg, bot, organizacao) {
    try {
        const tiposAgendamentos = await listarTiposAgendamentoByOrganizacaoBot(
            organizacao?.id,
            bot
        );

        if (!tiposAgendamentos || !Array.isArray(tiposAgendamentos.data) || tiposAgendamentos.data.length === 0) {
            await bot.sendText(msg.from, "Não há nenhum tipo de agendamento na organização solicitada disponível para atendimento.");
            await listaOpcoes(msg, bot, true);
            return;
        }
        {
            const opcoes = tiposAgendamentos.data.map((tipoAgendamento) => {
                return {
                    id: tipoAgendamento.value ?? tipoAgendamento.id,
                    tipoAgendamento: tipoAgendamento.title ?? tipoAgendamento.tipoAgendamento,
                };
            });

            opcoes.sort(function (x, y) {
                return x.id - y.id;
            });

            let listaOpcoes = "";
            for (let i = 0; i < opcoes.length; i++) {
                listaOpcoes +=
                    "*" + opcoes[i].id + "* - " + opcoes[i].tipoAgendamento + "\n";
            }
            let message =
                "Aqui estão os nossos *tipos de agendamentos* disponíveis.\n\nSelecional qual você deseja atendimento:\n\n" +
                listaOpcoes +
                "\n```digite o número de uma das opções```";
            setTipoDisponivel(msg.from, opcoes);
            setState(msg.from, "aguardando_tipo");
            await bot.sendText(msg.from, message);
        }
    } catch (error) {
        reportError(error, "build-whatsapp-appointment-types");
    }
}