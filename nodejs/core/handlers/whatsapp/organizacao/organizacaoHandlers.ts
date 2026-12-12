import {listaOpcoes} from "../../../whatsapp/commands/opcoes.js";

import {setOrganizacaoDisponivel} from "../../../whatsapp/config/objetos/setOrganizacao.js";

import {setState} from "../../../whatsapp/config/objetos/setState.js";

import {listarOrganizacoesByAgendamentoBot} from "../../../webhooks/organizacao/organizacaoWebhooks.js";

export async function montarOrganizacoesByAgendamento(msg, bot, pessoa) {
    const organizacoes = await listarOrganizacoesByAgendamentoBot(bot);

    if (!organizacoes || !Array.isArray(organizacoes.data) || organizacoes.data.length === 0) {
        await bot.sendText(msg.from, "Não há nenhuma organização disponível para atendimento.");
        await listaOpcoes(msg, bot, true);
        return;
    }
    {
        const opcoes = organizacoes.data.map((organizacao) => {
            return {
                id: organizacao.value ?? organizacao.id,
                nome: organizacao.title ?? organizacao.nome,
                celular: organizacao.celular,
                zoneId: organizacao.zoneId,
                timeZoneOffset: organizacao.timeZoneOffset
            };
        });
        opcoes.sort(function (x, y) {
            return x.id - y.id;
        });

        let listaOganizacao = "";
        for (let i = 0; i < opcoes.length; i++) {
            listaOganizacao += "*" + opcoes[i].id + "* - " + opcoes[i].nome + "\n";
        }
        let message =
            "Aqui estão as nossas *organizações* disponíveis.\n\nSelecione em qual você deseja ser atendimento(a):\n\n" +
            listaOganizacao +
            "\n```digite o número de uma das opções```";

        setOrganizacaoDisponivel(msg.from, opcoes);
        setState(msg.from, "aguardando_organização");
        await bot.sendText(msg.from, message);
    }
}