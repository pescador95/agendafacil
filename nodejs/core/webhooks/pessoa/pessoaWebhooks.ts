import {axiosApiNewInstance} from "../../config/axios/apiService.js";

import {endpoints} from "../../endpoints/endpoints.js";
import {reportError} from "../../telemetry.js";


export async function getPessoaByPhone(telefone, bot) {
    try {
        const axios = axiosApiNewInstance(bot.tenant);
        return await axios.get(endpoints.agendafacil.pessoa.getByPhone(telefone));
    } catch (error) {
        reportError(error, "get-person-by-phone");
    }
}

export async function getPessoaByCPF(cpf, bot) {
    try {
        const axios = axiosApiNewInstance(bot.tenant);
        return await axios.get(endpoints.agendafacil.pessoa.getByCPF(cpf));
    } catch (error) {
        reportError(error, "get-person-by-cpf");
    }
}

export async function getPessoaByIdent(ident, bot) {
    try {
        const axios = axiosApiNewInstance(bot.tenant);
        return await axios.get(endpoints.agendafacil.pessoa.getByIdent(ident));
    } catch (error) {
        reportError(error, "get-person-by-ident");
    }
}

export async function getPessoaByTelegram(telegramId, bot) {
    try {
        const axios = axiosApiNewInstance(bot.tenant);
        let response = await axios.get(endpoints.agendafacil.pessoa.getByTelegram(telegramId));
        return response;
    } catch (error) {
        reportError(error, "get-person-by-telegram");
    }
}

export async function createPessoaByBot(
    pessoa,
    bot
): Promise<number> {
    const axios = axiosApiNewInstance(bot.tenant);

    const response = await axios.post(
        endpoints.agendafacil.pessoa.createPessoa,
        pessoa
    );

    if (response.status !== 201) {
        throw new Error(
            "A API não confirmou a criação da pessoa."
        );
    }

    const pessoaId = response.data;

    if (
        typeof pessoaId !== "number" ||
        !Number.isSafeInteger(pessoaId) ||
        pessoaId <= 0
    ) {
        throw new Error(
            "A API não retornou um identificador válido para a pessoa."
        );
    }

    return pessoaId;
}

export async function updatePessoaByBot(pessoa, telegramId, bot) {
    const axios = axiosApiNewInstance(bot.tenant);
    let response = await axios.post(endpoints.agendafacil.pessoa.updatePessoa(telegramId),
        pessoa
    );
    return response;
}

export async function removeTelegramIdPessoaByBot(pessoa, telegramId, bot) {
    const axios = axiosApiNewInstance(bot.tenant);
    let response = await axios.delete(endpoints.agendafacil.pessoa.removeTelegramId(telegramId),
        pessoa
    );
    return response;
}