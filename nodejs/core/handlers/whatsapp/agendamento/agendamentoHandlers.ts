import {
    listarAgendamentosByBot,
    listarPessoaAgendamentosByBot,
    listarPessoaAgendamentosByBotJSON,
    marcarAgendamentosByBot,
    remarcarAgendamentosByBot
} from "../../../webhooks/agendamento/agendamentoWebhooks.js";

import {formatCelular, formatDate} from "../../../utils/formatters.js";
import {setState} from "../../../whatsapp/config/objetos/setState.js";
import {setAgendamentoConfirmado} from "../../../whatsapp/config/objetos/setAgendamentoConfirmado.js";
import {setAgendamentosReagendar} from "../../../whatsapp/config/objetos/setAgendamentosReagendar.js";
import {limparAgedamentoById} from "../../../whatsapp/config/objetos/limparObjetos.js";
import {listaOpcoes} from "../../../whatsapp/commands/opcoes.js";

function formatEndereco(endereco) {
    if (typeof endereco === "string") {
        return endereco;
    }

    return endereco?.enderecoCompleto ?? "";
}

function formatCelularOpcional(celular) {
    if (
        celular === null ||
        celular === undefined ||
        String(celular).trim() === ""
    ) {
        return "";
    }

    return formatCelular(String(celular));
}


export async function listarAgendamentoByPessoa(msg, bot, pessoa, reagendar) {
    const response = reagendar
        ? await listarPessoaAgendamentosByBotJSON(pessoa, true, bot)
        : await listarPessoaAgendamentosByBot(pessoa, false, bot);

    const dados = response?.data;

    const semAgendamentos = reagendar
        ? !Array.isArray(dados) || dados.length === 0
        : typeof dados !== "string" || dados.trim().length === 0;

    if (semAgendamentos) {
        await bot.sendText(
            msg.from,
            reagendar
                ? "Você não possui agendamentos para realizar a remarcação."
                : "Você não possui agendamentos."
        );

        await limparAgedamentoById(msg.from);
        return listaOpcoes(msg, bot, true);
    }

    // A consulta normal recebe o texto já formatado pelo backend.
    if (!reagendar) {
        await bot.sendText(msg.from, dados);
        return listaOpcoes(msg, bot, true);
    }

    // A remarcação recebe os agendamentos estruturados em JSON.
    const opcoes = dados.flatMap((payload) =>
        (payload.profissionaisDisponiveis ?? []).flatMap((profissional) =>
            (profissional.horarios ?? []).map((horario) => ({
                id: horario.id,
                pessoaAgendamento: payload.pessoaAgendamento ?? pessoa,
                organizacaoAgendamento: payload.organizacaoAgendamento,
                tipoAgendamento: payload.tipoAgendamento,
                profissionalAgendamento: profissional.profissionalAgendamento,
                endereco: payload.endereco,
                dataAgendamento: payload.dataAgendamento,
                horarioAgendamento: horario.horario
            }))
        )
    );

    if (opcoes.length === 0) {
        await bot.sendText(
            msg.from,
            "Você não possui agendamentos para realizar a remarcação."
        );

        await limparAgedamentoById(msg.from);
        return listaOpcoes(msg, bot, true);
    }

    const opcoesNumeradas = opcoes.map((agendamento, index) => ({
        ...agendamento,
        idLabel: index + 1
    }));

    const listaAgendamentosFormatada = opcoesNumeradas
        .map(
            (agendamento) =>
                `*${agendamento.idLabel}* - ${formatDate(agendamento.dataAgendamento)} às ${agendamento.horarioAgendamento}\n` +
                `Organização: ${agendamento.organizacaoAgendamento?.nome ?? ""}\n` +
                `Profissional: ${agendamento.profissionalAgendamento?.nomeProfissional ?? ""}\n\n`
        )
        .join("");

    const message =
        "Aqui estão os seus agendamentos disponíveis.\n" +
        "Selecione qual você deseja reagendar:\n\n" +
        listaAgendamentosFormatada +
        "```digite o número de uma das opções```";

    await setAgendamentosReagendar(msg.from, opcoesNumeradas);
    await setState(msg.from, "aguardando_oldAgendamento");

    return bot.sendText(msg.from, message);
}


export async function listarAgendamento(pAgendamento, reagendar, bot) {
    return listarAgendamentosByBot(pAgendamento, reagendar, bot);
}

export async function marcarAgendamento(pAgendamento, bot, msg) {
    const response = await marcarAgendamentosByBot(pAgendamento, bot);

    await bot.sendText(msg.from, response.message);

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

    // O webhook recebe o agendamento antigo e o novo DTO diretamente.
    const agendamentos = [
        pOldAgendamento,
        pNewAgendamento.newAgendamento
    ];

    const response = await remarcarAgendamentosByBot(agendamentos, bot);

    await bot.sendText(msg.from, response.message);

    return response;
}

export async function montarAgendamento(
    msg,
    bot,
    organizacao,
    dataAgendamento,
    tipoAgendamento,
    horarioAgendamento,
    profissional,
    comPreferencia,
    pessoa,
    reagendar,
    oldAgendamento?
) {
    if (!reagendar) {
        const agendamento = {
            pessoaAgendamento: pessoa,
            organizacaoAgendamento: organizacao,
            tipoAgendamento: tipoAgendamento,
            dataAgendamento: dataAgendamento,
            horarioAgendamento: horarioAgendamento?.horarioAgendamento,
            profissionalAgendamento: horarioAgendamento?.profissionalAgendamento,
            comPreferencia: comPreferencia,
            statusAgendamento: {
                id: 1,
            },
        };

        const labelAgendamento = {
            organizacaoNome: organizacao.nome,
            dataAgendamento: dataAgendamento,
            tipoAgendamento: tipoAgendamento.tipoAgendamento,
            pessoaNome: pessoa.nome,
            profissionalNome:
            horarioAgendamento?.profissionalAgendamento?.nomeProfissional,
            horarioAgendamento: horarioAgendamento?.horarioAgendamento,
            celularOrganizacao: organizacao.celular,
            endereco: horarioAgendamento?.endereco,
        };

        return {
            newAgendamento: agendamento,
            labelAgendamento: labelAgendamento,
        };
    }

    if (!oldAgendamento) {
        throw new Error("Agendamento anterior não informado.");
    }

    const organizacaoAnterior =
        oldAgendamento.organizacaoAgendamento ??
        oldAgendamento.organizacao ??
        organizacao;

    const profissionalAnterior =
        oldAgendamento.profissionalAgendamento ??
        oldAgendamento.profissional ??
        profissional;

    return {
        id: oldAgendamento.id,
        pessoaAgendamento: oldAgendamento.pessoaAgendamento ?? pessoa,
        organizacaoAgendamento: organizacaoAnterior,
        tipoAgendamento: oldAgendamento.tipoAgendamento ?? tipoAgendamento,
        dataAgendamento: oldAgendamento.dataAgendamento,
        horarioAgendamento: oldAgendamento.horarioAgendamento,
        profissionalAgendamento: profissionalAnterior,
        endereco: formatEndereco(oldAgendamento.endereco),
    };
}

export async function selecionarAgendamentoRemarcacao(
    msg,
    bot,
    pessoa,
    reagendar
) {
    const agendamentos = await listarPessoaAgendamentosByBot(
        pessoa,
        true,
        bot
    );

    if (!agendamentos || agendamentos.data.length === 0) {
        const message =
            "Você não possui agendamentos para realizar a remarcação.";

        await bot.sendText(msg.from, message);

        return null;
    }

    if (agendamentos || agendamentos.data.length > 0) {
        const message =
            "Aqui estão os seus agendamentos disponíveis.\n Selecione qual você deseja reagendar:\n\n";

        const opcoes = agendamentos.data.datas.flat().map((agendamento) => {
            const dataFormatada = formatDate(agendamento.dataAgendamento);

            return {
                id: agendamento.id,
                tipoAgendamento: agendamento.tipoAgendamento,
                profissional: agendamento.profissionalAgendamento,
                organizacao: agendamento.organizacaoAgendamento,
                endereco: formatEndereco(agendamento.endereco),
                celularOrganizacao: agendamento.organizacaoAgendamento.celular,
                dataAgendamento: agendamento.dataAgendamento,
                horarioAgendamento: agendamento.horarioAgendamento,
                status: agendamento.statusAgendamento.status,
                label: `${agendamento.organizacaoAgendamento.nome} - ${agendamento.profissionalAgendamento.nomeProfissional} - ${dataFormatada} às ${agendamento.horarioAgendamento}`,
            };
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

        await bot.sendText(msg.from, message, opcoesMarkup);
    }
}

export async function confirmarAgendamento(msg, bot, agendamento, pessoa) {
    if (agendamento?.labelAgendamento) {
        const opcoes = [
            {id: 1, nome: "Confirmar"},
            {id: 2, nome: "Voltar ao menu"},
            {id: 3, nome: "Cancelar"},
        ];

        opcoes.sort((x, y) => x.id - y.id);

        let listaOpcoes = "";

        for (let i = 0; i < opcoes.length; i++) {
            listaOpcoes += "*" + opcoes[i].id + "* - " + opcoes[i].nome + "\n";
        }

        const dataFormatada = formatDate(
            agendamento.labelAgendamento.dataAgendamento
        );

        let message =
            "Por favor, verifique as seguintes informações antes de confirmar o agendamento:\n\n";

        message +=
            `Cliente: ${pessoa.nome}\n` +
            `Tipo de Agendamento: ${agendamento.newAgendamento.tipoAgendamento.tipoAgendamento}\n` +
            `Profissional: ${agendamento.newAgendamento.profissionalAgendamento.nomeProfissional}\n` +
            `Organização: ${agendamento.newAgendamento.organizacaoAgendamento.nome}\n` +
            `Endereço: ${formatEndereco(agendamento.labelAgendamento.endereco)}\n` +
            `Data do Agendamento: ${dataFormatada}\n` +
            `Horário do Agendamento: ${agendamento.labelAgendamento.horarioAgendamento}\n`;

        const messageOpcoes =
            listaOpcoes + "\n```digite o número de uma das opções```";

        setAgendamentoConfirmado(msg.from, agendamento);
        setState(msg.from, "aguardando_confirmação");

        await bot.sendText(msg.from, message);
        await bot.sendText(msg.from, messageOpcoes);
    }
}

export async function confirmarReagendamento(
    msg,
    bot,
    oldAgendamento,
    newAgendamento,
    pessoa
) {
    if (
        !oldAgendamento?.id ||
        !newAgendamento?.newAgendamento ||
        !newAgendamento?.labelAgendamento
    ) {
        throw new Error(
            "Não foi possível montar os dados necessários para confirmar o reagendamento."
        );
    }

    const opcoes = [
        {id: 1, nome: "Confirmar"},
        {id: 2, nome: "Alterar"},
        {id: 3, nome: "Cancelar"},
    ];

    opcoes.sort((x, y) => x.id - y.id);

    let listaOpcoes = "";

    for (let i = 0; i < opcoes.length; i++) {
        listaOpcoes += "*" + opcoes[i].id + "* - " + opcoes[i].nome + "\n";
    }

    const newDataFormatada = formatDate(
        newAgendamento.newAgendamento.dataAgendamento
    );

    const oldDataFormatada = formatDate(oldAgendamento.dataAgendamento);

    const organizacaoAnterior = oldAgendamento.organizacaoAgendamento;
    const profissionalAnterior = oldAgendamento.profissionalAgendamento;

    const celularOrganizacaoAnterior = formatCelularOpcional(
        organizacaoAnterior?.celular
    );

    const celularOrganizacaoNova = formatCelularOpcional(
        newAgendamento.labelAgendamento.celularOrganizacao
    );

    let message =
        "Por favor, verifique as seguintes informações antes de confirmar o reagendamento:\n\n";

    message +=
        `*Agendamento Anterior:*\n\n` +
        `Cliente: ${pessoa.nome}\n` +
        `Tipo de Agendamento: ${oldAgendamento.tipoAgendamento?.tipoAgendamento ?? ""}\n` +
        `Profissional: ${profissionalAnterior?.nomeProfissional ?? ""}\n` +
        `Organização: ${organizacaoAnterior?.nome ?? ""}\n` +
        `Endereço: ${formatEndereco(oldAgendamento.endereco)}\n` +
        (celularOrganizacaoAnterior
            ? `Celular da Organização: ${celularOrganizacaoAnterior}\n`
            : "") +
        `Data do Agendamento: ${oldDataFormatada}\n` +
        `Horário do Agendamento: ${oldAgendamento.horarioAgendamento}\n\n`;

    message +=
        `*Agendamento novo:*\n` +
        `Cliente: ${newAgendamento.labelAgendamento.pessoaNome}\n` +
        `Tipo de Agendamento: ${newAgendamento.labelAgendamento.tipoAgendamento}\n` +
        `Profissional: ${newAgendamento.labelAgendamento.profissionalNome}\n` +
        `Organização: ${newAgendamento.labelAgendamento.organizacaoNome}\n` +
        `Endereço: ${formatEndereco(newAgendamento.labelAgendamento.endereco)}\n` +
        (celularOrganizacaoNova
            ? `Celular da Organização: ${celularOrganizacaoNova}\n`
            : "") +
        `Data do Agendamento: ${newDataFormatada}\n` +
        `Horário do Agendamento: ${newAgendamento.labelAgendamento.horarioAgendamento}\n`;

    const messageOpcoes =
        listaOpcoes + "\n```digite o número de uma das opções```";

    setAgendamentoConfirmado(msg.from, newAgendamento, oldAgendamento);
    setState(msg.from, "aguardando_confirmaçãoReagendar");

    await bot.sendText(msg.from, message);
    await bot.sendText(msg.from, messageOpcoes);
}
