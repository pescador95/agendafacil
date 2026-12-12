import {formatCelular, formatCPF, formatDate} from "../../../utils/formatters.js";
import {validaCelular, validaCpf} from "../../../utils/validators.js";
import {createPessoaByBot, getPessoaByIdent} from "../../../webhooks/pessoa/pessoaWebhooks.js";
import {iniciarAtendimento} from "../../../whatsapp/commands/opcoes.js";
import {setState} from "../../../whatsapp/config/objetos/setState.js";
import {setPessoa} from "../../../whatsapp/config/objetos/setPessoa.js";
import {reportError} from "../../../telemetry.js";

export async function getPessoa(parameter, msg, bot, reincidente) {
    parameter = parameter.replace(/\D/g, "");
    let pessoa;

    const response = await getPessoaByIdent(parameter, bot);

    if (response && response.data.length > 0 && response.data[0]?.nome) {
        pessoa = response.data[0];
        setState(msg.from, false, pessoa);
    }

    if (pessoa?.nome && pessoa?.id) {
        await iniciarAtendimento(msg, bot, pessoa);
    }

    if (!pessoa) {
        if (validaCpf(parameter)) {
            await setPessoa(msg.from, false, false, parameter);
        }

        if (validaCelular(parameter)) {
            await setPessoa(msg.from, false, false, false, parameter);
        }

        await makeNomePessoa(msg, bot, reincidente);
    }
}

/**
 * Identifica uma pessoa pelo telefone recebido do WhatsApp.
 *
 * Não inicia o cadastro quando não encontra a pessoa.
 * O chamador decide se deve solicitar CPF ou celular manualmente.
 */
export async function getPessoaByWhatsApp(telefone, msg, bot) {
    if (!validaCelular(telefone)) {
        return false;
    }

    try {
        const response = await getPessoaByIdent(telefone, bot);
        const pessoa = response?.data?.[0];

        if (!pessoa?.nome || !pessoa?.id) {
            return false;
        }

        await setState(msg.from, false, pessoa);
        await iniciarAtendimento(msg, bot, pessoa);

        return true;
    } catch (error) {
        reportError(error, "get-whatsapp-person");
        return false;
    }
}

export async function makePessoaByBot(parameter, msg, bot, reincidente) {
    let nome = await makeNomePessoa(msg, bot, reincidente);
    const dataNascimento = await makeDataNascimentoPessoa(msg, bot);
    let cpf;
    let celular;

    if (reincidente) {
        celular = await makeCelularPessoa(msg, bot);
        cpf = await makeCpfPessoa(msg, bot);
    }

    if (!reincidente) {
        if (validaCpf(parameter)) {
            cpf = parameter;
            celular = await makeCelularPessoa(msg, bot);
        }

        if (validaCelular(parameter)) {
            cpf = await makeCpfPessoa(msg, bot);
            celular = parameter;
        }

        const pessoa = {
            nome: nome,
            dataNascimento: dataNascimento,
            celular: celular,
            cpf: cpf,
        };

        await confirmarPessoa(msg, bot, pessoa);
    }
}

export async function makeNomePessoa(msg, bot, reincidente) {
    let message = "";

    if (!reincidente) {
        message =
            "Não foi possível localizar o cadastro da pessoa em nossos sistemas.";

        await bot.sendText(msg.from, message);
    }

    await setState(msg.from, "aguardando_makeNomePessoa");

    message =
        "Por favor, digite o *nome completo* da pessoa que deseja atendimento:";

    await bot.sendText(msg.from, message);
}

export async function makeDataNascimentoPessoa(msg, bot) {
    const message =
        "Por favor, digite a *data de nascimento* da pessoa que deseja atendimento, seguindo o formato DD/MM/AAAA.\n\nExemplo: 01/01/2000";

    await setState(msg.from, "aguardando_makeDataNascimentoPessoa");
    await bot.sendText(msg.from, message);
}

export async function makeCelularPessoa(msg, bot) {
    const message =
        "Por favor, digite o *celular* da pessoa que deseja atendimento, seguindo o formato DDD + número.\n\nExemplo: (45) 9 9123-4567 ou 45991234567";

    await setState(msg.from, "aguardando_makeCelularPessoa");
    await bot.sendText(msg.from, message);
}

export async function makeCpfPessoa(msg, bot) {
    const message =
        "Por favor, digite o número do *CPF* da pessoa que deseja atendimento.\n\nExemplo: 012.456.789-00 ou 01234567899";

    await setState(msg.from, "aguardando_makeCpfPessoa");
    await bot.sendText(msg.from, message);
}

export async function confirmarPessoa(msg, bot, pessoa) {
    if (pessoa?.nome) {
        const opcoes = [
            {id: 1, nome: "Confirmar"},
            {id: 2, nome: "Corrigir as informações"},
            {id: 3, nome: "Cancelar"},
        ];

        opcoes.sort((x, y) => x.id - y.id);

        let listaOpcoes = "";

        for (let i = 0; i < opcoes.length; i++) {
            listaOpcoes += "*" + opcoes[i].id + "* - " + opcoes[i].nome + "\n";
        }

        let message =
            "Por favor, verifique as informações antes de confirmar o cadastro:\n\n";

        message +=
            `Nome da pessoa: ${pessoa.nome}\n` +
            `Data de Nascimento: ${formatDate(pessoa.dataNascimento)}\n` +
            `Contato: ${formatCelular(pessoa.celular)}\n` +
            `CPF: ${formatCPF(pessoa.cpf)}\n`;

        const messageOpcoes =
            listaOpcoes + "\n```digite o número de uma das opções```";

        await setState(msg.from, "aguardando_confirmacaoPessoa");
        await bot.sendText(msg.from, message);
        await bot.sendText(msg.from, messageOpcoes);
    }
}

export async function createPessoa(pPessoa, bot) {
    try {
        const pessoaId = await createPessoaByBot(pPessoa, bot);

        return {
            ...pPessoa,
            id: pessoaId,
        };
    } catch (error) {
        reportError(error, "create-whatsapp-person");
        return null;
    }
}
