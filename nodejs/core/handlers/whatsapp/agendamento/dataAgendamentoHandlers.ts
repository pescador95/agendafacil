import {formatDate, formatDateReverse} from "../../../utils/formatters.js";

import moment from "moment-business-days";

import {listarAgendamentosByBot} from "../../../webhooks/agendamento/agendamentoWebhooks.js";

import {setState} from "../../../whatsapp/config/objetos/setState.js";

import {setDataDisponivel} from "../../../whatsapp/config/objetos/setData.js";

import {setHorarioDisponivel} from "../../../whatsapp/config/objetos/setHorario.js";

import {checkDataAgendamento} from "../../../webhooks/agendamento/dataAgendamentoWebhooks.js";

import {reportError} from "../../../telemetry.js";


async function validarDataAgendamento(agendamentoVerificar, bot) {
    return checkDataAgendamento(agendamentoVerificar, bot);
}


export async function montarDataAgendamento(
    msg,
    bot,
    organizacao,
    pessoa,
    tipoAgendamento,
    reincidente?
) {
    async function generateDateOptions() {
        let next6Days = [];

        let i = 0;

        const hoje = {
            dataAgendamento: moment()
                .utcOffset(organizacao.timeZoneOffset)
                .format("YYYY-MM-DD"),
            organizacaoAgendamento: organizacao,
            tipoAgendamento: tipoAgendamento,
            pessoaAgendamento: pessoa,
        };

        const dataAgendamentoDisponivel = await validarDataAgendamento(hoje, bot);

        while (i <= 7) {
            const numWeekDay = moment()
                .utcOffset(organizacao.timeZoneOffset)
                .add(i, "days")
                .weekday();

            const dia = moment()
                .utcOffset(organizacao.timeZoneOffset)
                .add(i, "days")
                .format("DD/MM/YYYY");

            const diaSemana = moment()
                .utcOffset(organizacao.timeZoneOffset)
                .weekday(numWeekDay)
                .format("dddd");

            const label = dia + " - (" + diaSemana + ")";

            const dataAgenda = {
                id: i,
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

        const novoObjeto = {
            id: 7,
            label: "Inserir data específica",
        };

        next6Days.push(novoObjeto);

        const todayDate = moment()
            .utcOffset(organizacao.timeZoneOffset)
            .format("DD/MM/YYYY");

        if (!dataAgendamentoDisponivel) {
            next6Days = next6Days.filter(
                (dataAgenda) => dataAgenda.dia !== todayDate
            );
        }

        let contagem = 0;

        const opcoes = next6Days.map((dataAgenda) => {
            contagem++;

            return {
                id: contagem,
                dia: dataAgenda.dia,
                label: dataAgenda.label
            };
        });

        let listaOpcoes = "";

        for (let i = 0; i < opcoes.length; i++) {
            listaOpcoes += "*" + opcoes[i].id + "* - " + opcoes[i].label + "\n";
        }

        setDataDisponivel(msg.from, opcoes);

        return listaOpcoes;
    }

    const options = await generateDateOptions();

    let message = "Selecione uma ";

    if (reincidente) {
        message += "*nova* ";
    }

    message +=
        "*data* para o atendimento:\n\n" +
        options +
        "\n```digite o número de uma das opções```";

    setState(msg.from, "aguardando_data");

    await bot.sendText(msg.from, message);
}


export async function listenForDateSelection(
    msg,
    bot,
    selectedOption,
    isPersonalizada,
    organizacao,
    pessoa,
    tipoAgendamento
) {
    let dataAgendamento = moment()
        .utcOffset(organizacao.timeZoneOffset)
        .format("YYYY-MM-DD");

    let selectedDate;

    if (!isPersonalizada) {
        selectedDate = selectedOption.dia;
    }

    if (isPersonalizada) {
        selectedDate = selectedOption;
    }

    dataAgendamento = formatDateReverse(selectedDate);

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
            await bot.sendText(
                msg.from,
                "Data inválida.\n\nPor favor, selecione ou informe outra data."
            );

            return montarDataAgendamento(
                msg,
                bot,
                organizacao,
                pessoa,
                tipoAgendamento
            );
        }

        if (
            dataAgendamento >
            moment()
                .utcOffset(organizacao.timeZoneOffset)
                .add(1, "year")
                .format("YYYY-MM-DD")
        ) {
            await bot.sendText(
                msg.from,
                "Só é permitido fazer agendamentos com até um ano de antecedência.\n\nPor favor, selecione outra data."
            );

            return montarDataAgendamento(
                msg,
                bot,
                organizacao,
                pessoa,
                tipoAgendamento
            );
        }

        if (
            dataAgendamento <=
            moment()
                .utcOffset(organizacao.timeZoneOffset)
                .add(1, "year")
                .format("YYYY-MM-DD")
        ) {
            const dataAgendamentoDisponivel = await validarDataAgendamento(
                parametros,
                bot
            );

            if (dataAgendamentoDisponivel) {
                return dataAgendamento;
            }

            if (!dataAgendamentoDisponivel) {
                await bot.sendText(
                    msg.from,
                    "Data indisponível, selecione outra data:\n"
                );

                return montarDataAgendamento(
                    msg,
                    bot,
                    organizacao,
                    pessoa,
                    tipoAgendamento
                );
            }
        }
    } catch (error) {
        reportError(error, "build-whatsapp-date-options");
    }
}


export async function montarHorarioAgendamento(
    msg,
    bot,
    organizacao,
    dataAgendamento,
    tipoAgendamento,
    comPreferencia,
    pessoa,
    profissional,
    reagendar
) {
    try {
        const pAgendamento = {
            pessoaAgendamento: pessoa,
            organizacaoAgendamento: organizacao,
            tipoAgendamento: tipoAgendamento,
            dataAgendamento: dataAgendamento,
            profissionalAgendamento: profissional,
            comPreferencia: comPreferencia,
        };

        const horariosAgendamentos = await listarAgendamentosByBot(
            pAgendamento,
            reagendar,
            bot
        );

        if (!horariosAgendamentos?.data) {
            return null;
        }

        const agendamentoPayload = horariosAgendamentos.data;

        const profissionaisDisponiveis =
            agendamentoPayload.profissionaisDisponiveis ?? [];

        const opcoes = profissionaisDisponiveis.flatMap((profissionalDisponivel) =>
            (profissionalDisponivel.horarios ?? []).map((horario) => {
                const profissionalAgendamento =
                    profissionalDisponivel.profissionalAgendamento;

                return {
                    id: horario.id,
                    dataAgendamento: formatDateReverse(
                        agendamentoPayload.dataAgendamento
                    ),
                    horarioAgendamento: horario.horario,
                    profissionalAgendamento: profissionalAgendamento,
                    organizacaoAgendamento:
                    agendamentoPayload.organizacaoAgendamento,
                    label: `${horario.horario} - ${profissionalAgendamento.nomeProfissional}`,
                    profissionalId: profissionalAgendamento.id,
                    organizacaoId: agendamentoPayload.organizacaoAgendamento.id,
                    endereco: {
                        enderecoCompleto: agendamentoPayload.endereco
                    },
                    celularOrganizacao:
                    agendamentoPayload.organizacaoAgendamento.celular,
                };
            })
        );

        if (opcoes.length === 0) {
            await bot.sendText(
                msg.from,
                "Não há nenhum horário para agendamento na organização, profissional e data solicitada disponível para atendimento."
            );

            return montarDataAgendamento(
                msg,
                bot,
                organizacao,
                pessoa,
                tipoAgendamento
            );
        }

        const opcoesId = opcoes.map((opcao, index) => ({
            id: index + 1,
            dataAgendamento: opcao.dataAgendamento,
            profissionalAgendamento: opcao.profissionalAgendamento,
            organizacaoAgendamento: opcao.organizacaoAgendamento,
            horarioAgendamento: opcao.horarioAgendamento,
            celularOrganizacao: opcao.celularOrganizacao,
            endereco: opcao.endereco,
            label: opcao.label,
        }));

        let listaOpcoes = "";

        for (let i = 0; i < opcoesId.length; i++) {
            listaOpcoes +=
                "*" + opcoesId[i].id + "* - " + opcoesId[i].label + "\n";
        }

        let message =
            "Aqui estão os nossos horários de agendamentos disponíveis para a data *" +
            formatDate(dataAgendamento) +
            "* na empresa *" +
            agendamentoPayload.organizacaoAgendamento.nome +
            "*";

        if (comPreferencia && profissionaisDisponiveis.length > 0) {
            message +=
                " com *" +
                profissionaisDisponiveis[0].profissionalAgendamento.nomeProfissional +
                "*";
        }

        message +=
            ".\n\nSelecione qual o melhor *horário* para o atendimento:\n\n" +
            listaOpcoes +
            "\n```digite o número de uma das opções```";

        await setHorarioDisponivel(msg.from, opcoesId);

        await setState(msg.from, "Aguardando_horario");

        await bot.sendText(msg.from, message);
    } catch (error) {
        reportError(error, "build-whatsapp-time-options");

        const message =
            "Não há nenhum horário para agendamento na organização, profissional e data solicitada disponível para atendimento.";

        await bot.sendText(msg.from, message);

        return montarDataAgendamento(
            msg,
            bot,
            organizacao,
            pessoa,
            tipoAgendamento
        );
    }
}


export async function montarDataAgendamentoIgual(msg, bot, dataAgendamento) {
    const opcoes = [
        {id: 1, nome: "Sim"},
        {id: 2, nome: "Não"},
    ];

    opcoes.sort(function (x, y) {
        return x.id - y.id;
    });

    let listaOpcoes = "";

    for (let i = 0; i < opcoes.length; i++) {
        listaOpcoes += "*" + opcoes[i].id + "* - " + opcoes[i].nome + "\n";
    }

    const message =
        "Já existe um agendamento para o dia *" +
        formatDate(dataAgendamento) +
        "*.\n\nDeseja realizar um *novo agendamento* para a *mesma data*?\n\n" +
        listaOpcoes +
        "\n```digite o número de uma das opções```";

    await setState(msg.from, "aguardando_dataAgendamentoIgual");

    await bot.sendText(msg.from, message);
}
