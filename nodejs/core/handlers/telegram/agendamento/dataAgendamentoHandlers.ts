import {formatDate, formatDateReverse} from "../../../utils/formatters.js";

import {checkDataAgendamento} from "../../../webhooks/agendamento/dataAgendamentoWebhooks.js";
import {reportError} from "../../../telemetry.js";
import {listarAgendamentosByBot} from "../../../webhooks/agendamento/agendamentoWebhooks.js";
import moment from "moment";


export async function validarDataAgendamento(
    agendamentoVerificar,
    bot,
    reagendar = false
) {
    return checkDataAgendamento(
        agendamentoVerificar,
        bot,
        reagendar
    );
}

export async function montarDataAgendamento(
    msg,
    bot,
    organizacao,
    listaOpcoesComandos,
    pessoa,
    tipoAgendamento,
    reagendar = false
) {
    let dataAgendamento;

    let diasDisponiveis = [];

    async function generateDateOptions() {
        let next6Days = [];

        let i = 0;

        let hoje = {
            dataAgendamento: moment()
                .utcOffset(organizacao.timeZoneOffset)
                .format("YYYY-MM-DD"),
            organizacaoAgendamento: organizacao,
            tipoAgendamento: tipoAgendamento,
            pessoaAgendamento: pessoa,
        };

        const dataAgendamentoDisponivel = await validarDataAgendamento(
            hoje,
            bot,
            reagendar
        );

        while (i <= 7) {
            let numWeekDay = moment()
                .utcOffset(organizacao.timeZoneOffset)
                .add(i, "days")
                .weekday();
            let dia = moment()
                .utcOffset(organizacao.timeZoneOffset)
                .add(i, "days")
                .format("DD/MM/YYYY");
            let diaSemana = moment()
                .utcOffset(organizacao.timeZoneOffset)
                .weekday(numWeekDay)
                .format("dddd");
            let label = dia + " - (" + diaSemana + ")";

            const dataAgenda = {
                dia: dia,
                diaSemana: diaSemana,
                label: label,
            };

            if (
                dataAgenda.dia ===
                moment().utcOffset(organizacao.timeZoneOffset).format("DD/MM/YYYY")
            ) {
                dataAgenda.label = "" + dataAgenda.dia + " - (Hoje)";
            }

            if (numWeekDay >= 1 && numWeekDay <= 5) {
                next6Days.push(dataAgenda);
            }
            i++;
        }

        const todayDate = moment()
            .utcOffset(organizacao.timeZoneOffset)
            .format("DD/MM/YYYY");

        if (!dataAgendamentoDisponivel) {
            next6Days = next6Days.filter(
                (dataAgenda) => dataAgenda.dia !== todayDate
            );
        }

        const options = [
            ...next6Days.map((dataAgenda) => [dataAgenda.label]),
            ["Inserir data específica"],
            ["Voltar ao menu"],
        ];

        diasDisponiveis = next6Days;

        return options;
    }

    async function listenForDateSelection(bot) {
        let step = 0;
        let selectedDate = null;

        return new Promise((resolve) => {
            bot.onText(/^(.*)$/, (msg, match) => {
                const selectedOptionLabel = match[1];

                if (step === 0) {
                    const selectedOption = diasDisponiveis.find(
                        (opcao) => opcao.label === selectedOptionLabel
                    );

                    if (selectedOption) {
                        selectedDate = selectedOption.dia;
                        step = 1;
                    } else if (selectedOptionLabel === "Inserir data específica") {
                        step = 2;
                    } else if (selectedOptionLabel === "Voltar ao menu") {
                        bot.removeTextListener(/^(.*)$/);
                        listaOpcoesComandos(msg, bot, listaOpcoesComandos, pessoa);
                    }
                } else if (step === 2) {
                    selectedDate = selectedOptionLabel;
                    step = 1;
                }

                if (step === 1) {
                    resolve(selectedDate);
                } else {
                    if (step === 0) {
                        bot.sendMessage(
                            msg.chat.id,
                            "Selecione uma data para o agendamento:"
                        );
                    } else if (step === 2) {
                        bot.sendMessage(
                            msg.chat.id,
                            "Insira a data no formato DD/MM/YYYY:"
                        );
                    }
                }
            });
        });
    }

    const options = await generateDateOptions();

    const replyMarkup = {
        keyboard: options,
        one_time_keyboard: true,
        resize_keyboard: true,
    };

    const opcoesMarkup = {
        reply_markup: JSON.stringify(replyMarkup),
    };

    let message = "";
    bot.removeTextListener(/^(.*)$/);
    message = "Selecione uma data para o agendamento:\n\n";
    bot.sendMessage(msg.chat.id, message, opcoesMarkup);

    const selectedOption = await listenForDateSelection(bot);

    dataAgendamento = formatDateReverse(selectedOption);
    const parametros = {
        dataAgendamento: dataAgendamento,
        organizacaoAgendamento: organizacao,
        tipoAgendamento: tipoAgendamento,
        pessoaAgendamento: pessoa,
    };

    try {
        if (
            !moment(dataAgendamento, "YYYY-MM-DD").isValid() ||
            dataAgendamento <
            moment().utcOffset(organizacao.timeZoneOffset).format("YYYY-MM-DD")
        ) {
            bot.sendMessage(
                msg.chat.id,
                "Data inválida.\n\nPor favor, selecione ou informe outra data válida:"
            );
            return montarDataAgendamento(
                msg,
                bot,
                organizacao,
                listaOpcoesComandos,
                pessoa,
                tipoAgendamento,
                reagendar
            );
        } else if (
            dataAgendamento >
            moment()
                .utcOffset(organizacao.timeZoneOffset)
                .add(1, "year")
                .format("YYYY-MM-DD")
        ) {
            bot.sendMessage(
                msg.chat.id,
                "Só é permitido fazer agendamentos com até um ano de intervalo a partir da data atual.\n\nPor favor, selecione outra data:"
            );
            return montarDataAgendamento(
                msg,
                bot,
                organizacao,
                listaOpcoesComandos,
                pessoa,
                tipoAgendamento,
                reagendar
            );
        } else {
            const dataAgendamentoDisponivel = await validarDataAgendamento(
                parametros, bot,
                reagendar
            );

            if (dataAgendamentoDisponivel) {
                return dataAgendamento;
            } else {
                bot.sendMessage(
                    msg.chat.id,
                    "Data indisponível, selecione outra data:\n"
                );
                return montarDataAgendamento(
                    msg,
                    bot,
                    organizacao,
                    listaOpcoesComandos,
                    pessoa,
                    tipoAgendamento,
                    reagendar
                );
            }
        }
    } catch (error) {
        reportError(error, "build-telegram-date-options");
    }
}

export async function montarHorarioAgendamento(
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
) {
    try {
        let pAgendamento = {
            pessoaAgendamento: pessoa,
            organizacaoAgendamento: organizacao,
            tipoAgendamento: tipoAgendamento,
            dataAgendamento: dataAgendamento,
            profissionalAgendamento: profissional,
            comPreferencia: comPreferencia,
        };

        let agendamentoPayload = null;

        let response = await listarAgendamentosByBot(
            pAgendamento,
            reagendar,
            bot
        );

        agendamentoPayload = response.data;

        if (!agendamentoPayload) {
            return null;
        }

        let message =
            `Aqui estão os nossos horários de agendamentos disponíveis para a data ` +
            formatDate(dataAgendamento) +
            ` na Empresa ` +
            agendamentoPayload.organizacaoAgendamento.nome +
            `.\n Selecione qual você deseja agendar o seu atendimento:\n\n`;

        const opcoes = agendamentoPayload.profissionaisDisponiveis.flatMap(horarioObj => {
            return horarioObj.horarios.map(agendamentoHorario => ({
                dataAgendamento: formatDate(agendamentoPayload.dataAgendamento),
                horarioAgendamento: agendamentoHorario.horario,
                organizacaoAgendamento: agendamentoPayload.organizacaoAgendamento,
                profissionalAgendamento: horarioObj.profissionalAgendamento,
                label: `${agendamentoHorario.horario} - ${horarioObj.profissionalAgendamento.nomeProfissional}`,
                endereco: agendamentoPayload.endereco,
                celularOrganizacao: agendamentoPayload.organizacaoAgendamento.celular,
            }));
        });

        opcoes.push({id: 0, label: "Voltar ao menu"});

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
                    if (selectedOption.label === "Voltar ao menu") {
                        bot.removeTextListener(/^(.*)$/);
                        listaOpcoesComandos(msg, bot, listaOpcoesComandos, pessoa);
                    } else {
                        resolve(selectedOption);
                    }
                } else {
                    resolve(null);
                }
            });
        });
    } catch (error) {
        reportError(error, "build-telegram-time-options");
        let message = `Não há nenhum horário para agendamento na organização e data solicitada disponível para atendimento.`;
        if (profissional) {
            message = `Não há nenhum horário para agendamento na organização, profissional e data solicitada disponível para atendimento.`;
        }
        await bot.sendMessage(msg.chat.id, message);
        return null;
    }
}
