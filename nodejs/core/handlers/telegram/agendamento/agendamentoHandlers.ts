import {
    listarAgendamentosByBot,
    listarPessoaAgendamentosByBot,
    listarPessoaAgendamentosByBotJSON,
    marcarAgendamentosByBot,
    remarcarAgendamentosByBot
} from "../../../webhooks/agendamento/agendamentoWebhooks.js";

import {montarDataAgendamento, montarHorarioAgendamento} from "./dataAgendamentoHandlers.js";
import {formatCelular, formatDate, formatTime} from "../../../utils/formatters.js";
import {montarPreferenciaProfissional, montarProfissionaisByAgendamento} from "../pessoa/profissionalHandlers.js";
import {montarOrganizacoesByAgendamento} from "../organizacao/organizacaoHandlers.js";
import {montarTiposAgendamentoByOrganizacao} from "./tipoAgendamentoHandlers.js";


export async function listarAgendamentoByPessoa(
    msg,
    bot,
    pessoa,
    listaOpcoesComandos,
    reagendar
) {
    const response = await listarPessoaAgendamentosByBot(
        pessoa,
        reagendar,
        bot
    );

    const agendamentos = response?.data;

    if (
        typeof agendamentos !== "string" ||
        agendamentos.trim().length === 0
    ) {
        await bot.sendMessage(
            msg.chat.id,
            "Você não possui agendamentos."
        );

        return listaOpcoesComandos(
            msg,
            bot,
            listaOpcoesComandos,
            pessoa
        );
    }

    await bot.sendMessage(msg.chat.id, agendamentos);

    return listaOpcoesComandos(
        msg,
        bot,
        listaOpcoesComandos,
        pessoa
    );
}

export async function listarAgendamento(pAgendamento, reagendar, bot) {
    const response = await listarAgendamentosByBot(pAgendamento, reagendar, bot);
    return response;
}

export async function marcarAgendamento(pAgendamento, bot, msg) {
    const response = await marcarAgendamentosByBot(
        pAgendamento.newAgendamento,
        bot
    );

    await bot.sendMessage(msg.chat.id, response.message);

    return response;
}

export async function remarcarAgendamento(
    pOldAgendamento,
    pNewAgendamento,
    bot,
    msg
) {
    if (!pOldAgendamento?.id || !pNewAgendamento?.newAgendamento) {
        throw new Error(
            "Não foi possível montar os dados necessários para o reagendamento."
        );
    }

    const agendamentos = [
        pOldAgendamento,
        pNewAgendamento.newAgendamento
    ];

    const response = await remarcarAgendamentosByBot(agendamentos, bot);

    if (response.success) {
        bot.removeTextListener(/^(.*)$/);
    }

    await bot.sendMessage(msg.chat.id, response.message);

    return response;
}

export async function montarAgendamento(
    msg,
    bot,
    pessoa: { nome: string },
    listaOpcoesComandos,
    reagendar
) {
    let agendamento = {};

    const organizacao = await montarOrganizacoesByAgendamento(
        msg,
        bot,
        pessoa,
        listaOpcoesComandos
    );

    if (!organizacao) {
        return await listaOpcoesComandos(msg, bot, listaOpcoesComandos, pessoa);
    }

    const tipoAgendamento: { tipoAgendamento: string } = await montarTiposAgendamentoByOrganizacao(
        msg,
        bot,
        organizacao,
        listaOpcoesComandos,
        pessoa
    );

    if (organizacao && !tipoAgendamento) {
        return await listaOpcoesComandos(msg, bot, listaOpcoesComandos, pessoa);
    }

    const dataAgendamento = await montarDataAgendamento(
        msg,
        bot,
        organizacao,
        listaOpcoesComandos,
        pessoa,
        tipoAgendamento,
        reagendar
    );

    if (tipoAgendamento && !dataAgendamento) {
        return listaOpcoesComandos(msg, bot, listaOpcoesComandos, pessoa);
    }

    const comPreferencia = await montarPreferenciaProfissional(
        msg,
        bot,
        listaOpcoesComandos,
        pessoa
    );

    let profissional = {};
    let horarioAgendamento: any = {};

    if (comPreferencia) {
        profissional = await montarProfissionaisByAgendamento(
            msg,
            bot,
            organizacao,
            dataAgendamento,
            tipoAgendamento,
            comPreferencia,
            listaOpcoesComandos,
            pessoa
        );
    }

    horarioAgendamento = await montarHorarioAgendamento(
        msg,
        bot,
        organizacao,
        dataAgendamento,
        tipoAgendamento,
        comPreferencia,
        listaOpcoesComandos,
        pessoa,
        profissional,
        reagendar
    );

    if ((!profissional && horarioAgendamento) || !horarioAgendamento) {
        return listaOpcoesComandos(msg, bot, listaOpcoesComandos, pessoa);
    }

    agendamento = {
        pessoaAgendamento: pessoa,
        organizacaoAgendamento: organizacao,
        tipoAgendamento: tipoAgendamento,
        dataAgendamento: dataAgendamento,
        horarioAgendamento: horarioAgendamento?.horarioAgendamento,
        profissionalAgendamento: horarioAgendamento.profissionalAgendamento,
        comPreferencia: comPreferencia,
        statusAgendamento: {
            id: 1,
        },
    };

    let labelAgendamento = {
        organizacaoNome: organizacao.nome,
        dataAgendamento: dataAgendamento,
        tipoAgendamento: tipoAgendamento.tipoAgendamento,
        pessoaNome: pessoa.nome,
        profissionalNome:
        horarioAgendamento.profissionalAgendamento.nomeProfissional,
        horarioAgendamento: horarioAgendamento.horarioAgendamento,
        celularOrganizacao: horarioAgendamento.organizacaoAgendamento.celular,
        endereco: horarioAgendamento.endereco,
    };

    return {
        newAgendamento: agendamento,
        labelAgendamento: labelAgendamento,
    };
}

export async function selecionarAgendamentoRemarcacao(
    msg,
    bot,
    pessoa,
    listaOpcoesComandos,
    reagendar
) {
    const response = await listarPessoaAgendamentosByBotJSON(
        pessoa,
        reagendar,
        bot
    );

    if (!response) {
        let message = `Você não possui agendamentos para realizar a remarcação.`;
        await bot.sendMessage(msg.chat.id, message);
        return null;
    }

    const agendamentos = response.data;

    if (!agendamentos || agendamentos?.length === 0) {
        let message = `Você não possui agendamentos para realizar a remarcação.`;
        await bot.sendMessage(msg.chat.id, message);
        return null;
    }

    if (agendamentos || agendamentos?.data.length > 0) {
        bot.removeTextListener(/^(.*)$/);

        let message = `Aqui estão os seus agendamentos disponíveis.\n Selecione qual você deseja reagendar:\n\n`;

        const opcoes = agendamentos.flatMap((agendamento) => {
            const dataFormatada = formatDate(agendamento.dataAgendamento);

            return agendamento.profissionaisDisponiveis.flatMap((horarioObj) => {
                const profissional = horarioObj.profissionalAgendamento;
                const status = horarioObj.statusAgendamento;
                const tipo = agendamento.tipoAgendamento;
                const organizacao = agendamento.organizacaoAgendamento;
                const endereco = agendamento.endereco;
                const celularOrganizacao = organizacao.celular;

                return horarioObj.horarios.map((agendamentoHorario) => {
                    const horaFormatada = formatTime(agendamentoHorario.horario);

                    return {
                        id: agendamentoHorario.id,
                        tipoAgendamento: tipo,
                        profissional,
                        organizacao,
                        endereco,
                        celularOrganizacao,
                        dataAgendamento: agendamento.dataAgendamento,
                        horarioAgendamento: agendamentoHorario.horario,
                        status,
                        label: `${organizacao.nome} - ${profissional.nomeProfissional} - ${dataFormatada} às ${horaFormatada}`,
                    };
                });
            });
        });

        const keyboard = opcoes.map((opcao) => [opcao.label]);

        const replyMarkup = {
            keyboard,
            one_time_keyboard: true,
            resize_keyboard: true,
        };

        const opcoesMarkup = {
            reply_markup: JSON.stringify(replyMarkup),
        };

        bot.sendMessage(msg.chat.id, message, opcoesMarkup);

        return new Promise((resolve) => {
            bot.onText(/^(.*)$/, async (msg, match) => {
                const selectedOptionLabel = match[1];

                const selectedOption = opcoes.find(
                    (opcao) => opcao.label === selectedOptionLabel
                );

                if (selectedOption) {
                    resolve(selectedOption);
                }

                resolve(null);
            });
        });
    }
}

export async function confirmarAgendamento(
    msg,
    bot,
    listaOpcoesComandos,
    agendamento,
    pessoa
) {
    if (agendamento?.labelAgendamento) {
        const opcoes = [
            {id: 1, nome: "Confirmar"},
            {id: 2, nome: "Voltar ao menu"},
            {id: 3, nome: "Cancelar"},
        ];

        let message = `Por favor, verifique as seguintes informações antes de confirmar o agendamento:\n\n`;

        let dataFormatada = formatDate(
            agendamento.labelAgendamento.dataAgendamento
        );

        message +=
            `Cliente: ${agendamento.labelAgendamento.pessoaNome}\n` +
            `Tipo de Agendamento: ${agendamento.labelAgendamento.tipoAgendamento}\n` +
            `Profissional: ${agendamento.labelAgendamento.profissionalNome}\n` +
            `Organização:  ${agendamento.labelAgendamento.organizacaoNome}\n` +
            `Endereço: ${agendamento.labelAgendamento.endereco}\n` +
            `Celular da Organização: ${formatCelular(
                agendamento.labelAgendamento.celularOrganizacao
            )}\n` +
            `Data do Agendamento: ${dataFormatada}\n` +
            `Horário do Agendamento: ${agendamento.labelAgendamento.horarioAgendamento}\n`;

        const keyboard = opcoes.map((opcao) => [opcao.nome]);

        const replyMarkup = {
            keyboard,
            one_time_keyboard: true,
            resize_keyboard: true,
        };

        const opcoesMarkup = {
            reply_markup: JSON.stringify(replyMarkup),
        };

        bot.sendMessage(msg.chat.id, message, opcoesMarkup);
        bot.removeTextListener(/^(.*)$/);

        return new Promise((resolve) => {
            bot.onText(/^(.*)$/, async (msg, match) => {
                const selectedOptionLabel = match[1];

                switch (selectedOptionLabel) {
                    case "Confirmar":
                        bot.removeTextListener(/^(.*)$/);
                        return resolve(true);

                    case "Voltar ao menu":
                        bot.removeTextListener(/^(.*)$/);
                        return listaOpcoesComandos(msg, bot, listaOpcoesComandos, pessoa);

                    case "Cancelar":
                        bot.sendMessage(
                            msg.chat.id,
                            "O Agenda Fácil agradece ao contato e a preferência!"
                        );
                        return;

                    default:
                        break;
                }
            });
        });
    }
}

export async function confirmarReagendamento(
    msg,
    bot,
    listaOpcoesComandos,
    oldAgendamento,
    newAgendamento,
    pessoa
) {
    if (oldAgendamento) {
        const opcoes = [
            {id: 1, nome: "Confirmar"},
            {id: 2, nome: "Voltar ao menu"},
            {id: 3, nome: "Cancelar"},
        ];

        let message = `Por favor, verifique as seguintes informações antes de confirmar o reagendamento:\n\n`;

        let newDataFormatada = formatDate(
            newAgendamento.newAgendamento.dataAgendamento
        );

        let oldDataFormatada = formatDate(oldAgendamento.dataAgendamento);

        message +=
            `Agendamento Anterior:\n\n` +
            `Cliente: ${pessoa.nome}\n` +
            `Tipo de Agendamento: ${oldAgendamento.tipoAgendamento.tipoAgendamento}\n` +
            `Profissional: ${oldAgendamento.profissional.nomeProfissional}\n` +
            `Organização:  ${oldAgendamento.organizacao.nome}\n` +
            `Endereço: ${oldAgendamento.endereco}\n` +
            `Celular da Organização: ${formatCelular(
                oldAgendamento.organizacao.celular
            )}\n` +
            `Data do Agendamento: ${oldDataFormatada}\n` +
            `Horário do Agendamento: ${oldAgendamento.horarioAgendamento}\n`;

        message +=
            `Agendamento a remarcar:\n\n` +
            `Cliente: ${newAgendamento.labelAgendamento.pessoaNome}\n` +
            `Tipo de Agendamento: ${newAgendamento.labelAgendamento.tipoAgendamento}\n` +
            `Profissional: ${newAgendamento.labelAgendamento.profissionalNome}\n` +
            `Organização:  ${newAgendamento.labelAgendamento.organizacaoNome}\n` +
            `Endereço: ${newAgendamento.labelAgendamento.endereco}\n` +
            `Celular da Organização: ${formatCelular(
                newAgendamento.labelAgendamento.celularOrganizacao
            )}\n` +
            `Data do Agendamento: ${newDataFormatada}\n` +
            `Horário do Agendamento: ${newAgendamento.labelAgendamento.horarioAgendamento}\n`;

        const keyboard = opcoes.map((opcao) => [opcao.nome]);

        const replyMarkup = {
            keyboard,
            one_time_keyboard: true,
            resize_keyboard: true,
        };

        const opcoesMarkup = {
            reply_markup: JSON.stringify(replyMarkup),
        };

        bot.sendMessage(msg.chat.id, message, opcoesMarkup);
        bot.removeTextListener(/^(.*)$/);

        return new Promise((resolve) => {
            bot.onText(/^(.*)$/, async (msg, match) => {
                const selectedOptionLabel = match[1];

                switch (selectedOptionLabel) {
                    case "Confirmar":
                        bot.removeTextListener(/^(.*)$/);
                        return resolve(true);

                    case "Voltar ao menu":
                        bot.removeTextListener(/^(.*)$/);
                        return listaOpcoesComandos(msg, bot, listaOpcoesComandos, pessoa);

                    case "Cancelar":
                        bot.sendMessage(
                            msg.chat.id,
                            "O Agenda Fácil agradece ao contato e a preferência!"
                        );
                        return;

                    default:
                        break;
                }
            });
        });
    }
}
