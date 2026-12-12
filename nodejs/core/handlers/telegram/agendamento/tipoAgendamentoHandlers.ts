import {listarTiposAgendamentoByOrganizacaoBot} from "../../../webhooks/agendamento/tipoAgendamentoWebhooks.js";
import {reportError} from "../../../telemetry.js";

function normalizeSelection(value: string) {
    return value
        .normalize("NFD")
        .replace(/[\u0300-\u036f]/g, "")
        .trim()
        .toLocaleLowerCase("pt-BR");
}

export async function montarTiposAgendamentoByOrganizacao(
    msg,
    bot,
    organizacao,
    listaOpcoesComandos,
    pessoa
): Promise<{ id: number; tipoAgendamento: string } | null> {
    try {
        const tiposAgendamentos = await listarTiposAgendamentoByOrganizacaoBot(
            organizacao?.id,
            bot
        );

        if (!tiposAgendamentos || tiposAgendamentos.data.length === 0) {
            const message = "Não há nenhum tipo de agendamento na organização solicitada disponível para atendimento.";
            await bot.sendMessage(msg.chat.id, message);
            return null;
        }
        if (tiposAgendamentos.data.length > 0) {
            bot.removeTextListener(/^(.*)$/);
            let message = `Aqui estão os nossos tipos de agendamentos disponíveis.\n Selecione qual você deseja agendar o seu atendimento:\n\n`;

            const opcoes = [
                ...tiposAgendamentos.data.map((tipoAgendamento) => {
                    return {
                        id: tipoAgendamento.value,
                        tipoAgendamento: tipoAgendamento.title,
                    };
                }),
                {id: 0, tipoAgendamento: "Voltar ao menu"},
            ];

            const keyboard = opcoes.map((opcao) => [opcao.tipoAgendamento]);

            const replyMarkup = {
                keyboard,
                one_time_keyboard: true,
                resize_keyboard: true,
            };

            const opcoesMarkup = {
                reply_markup: JSON.stringify(replyMarkup),
            };

            await bot.sendMessage(msg.chat.id, message, opcoesMarkup);

            return await new Promise((resolve) => {
                const listener = async (msg, match) => {
                    try {
                        const selectedOptionLabel = match[1];

                        const normalizedLabel = normalizeSelection(selectedOptionLabel);
                        const selectedOption = opcoes.find(
                            (opcao) =>
                                normalizeSelection(opcao.tipoAgendamento) === normalizedLabel
                        );

                        if (!selectedOption) {
                            await bot.sendMessage(
                                msg.chat.id,
                                "Tipo de agendamento não encontrado. Selecione uma opção do teclado."
                            );
                            return;
                        }

                        if (selectedOption.tipoAgendamento === "Voltar ao menu") {
                            bot.removeTextListener(/^(.*)$/, listener);
                            await listaOpcoesComandos(msg, bot, listaOpcoesComandos, pessoa);
                            resolve(null);
                            return;
                        }

                        bot.removeTextListener(/^(.*)$/, listener);
                        resolve(selectedOption);
                    } catch (error) {
                        reportError(error, "select-telegram-appointment-type");
                        resolve(null);
                    }
                };
                bot.onText(/^(.*)$/, listener);
            });
        }
    } catch (error) {
        reportError(error, "build-telegram-appointment-types");
        return null;
    }
}
