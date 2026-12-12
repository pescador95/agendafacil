import {axiosApiNewInstance} from "../../config/axios/apiService.js";
import {endpoints} from "../../endpoints/endpoints.js";
import moment from "moment";
import {reportError} from "../../telemetry.js";

function getApiErrorMessage(error: unknown): string {
    if (!error || typeof error !== "object" || !("response" in error)) {
        return "Não foi possível realizar o agendamento. Tente novamente.";
    }

    const response = error.response;

    if (!response || typeof response !== "object" || !("data" in response)) {
        return "Não foi possível realizar o agendamento. Tente novamente.";
    }

    const data = response.data;

    if (Array.isArray(data)) {
        const messages = data.filter(
            (item): item is string =>
                typeof item === "string" && item.trim().length > 0
        );

        return messages.length > 0
            ? messages.join("\n")
            : "Não foi possível realizar o agendamento. Tente novamente.";
    }

    if (typeof data === "string" && data.trim().length > 0) {
        return data;
    }

    if (data && typeof data === "object" && "message" in data) {
        const message = data.message;

        if (typeof message === "string" && message.trim().length > 0) {
            return message;
        }
    }

    return "Não foi possível realizar o agendamento. Tente novamente.";
}

export async function listarPessoaAgendamentosByBot(pessoa, reagendar, bot) {
    const axios = axiosApiNewInstance(bot.tenant);

    const pAgendamento = {
        pessoaAgendamento: {
            id: pessoa?.id,
        },
    };

    try {
        return await axios.post(
            endpoints.agendafacil.agendamento.listarPessoaAgendamentos(reagendar),
            pAgendamento
        );
    } catch (error) {
        if (error?.response?.status === 404) {
            return {data: []};
        }

        reportError(error, "list-person-appointments");
    }
}

export async function listarPessoaAgendamentosByBotJSON(pessoa, reagendar, bot) {
    const axios = axiosApiNewInstance(bot.tenant);

    const pAgendamento = {
        pessoaAgendamento: {
            id: pessoa?.id,
        },
    };

    try {
        return await axios.post(
            endpoints.agendafacil.agendamento.listarPessoaAgendamentosJSON(reagendar),
            pAgendamento
        );
    } catch (error) {
        if (error?.response?.status === 404) {
            return {data: []};
        }

        reportError(error, "list-person-appointments-v2");
    }
}

export async function listarAgendamentosByBot(pAgendamento, reagendar, bot) {
    try {
        const axios = axiosApiNewInstance(bot.tenant);

        return await axios.post(
            endpoints.agendafacil.agendamento.listarAgendamentos(reagendar),
            pAgendamento
        );
    } catch (error) {
        reportError(error, "list-appointments");
    }
}

export async function marcarAgendamentosByBot(pAgendamento, bot) {
    try {
        const axios = axiosApiNewInstance(bot.tenant);

        const response = await axios.post(
            endpoints.agendafacil.agendamento.marcarAgendamento,
            pAgendamento
        );

        return {
            success: true,
            message: "Agendamento realizado com sucesso!",
            data: response.data,
        };
    } catch (error) {
        reportError(error, "mark-appointment");

        return {
            success: false,
            message: getApiErrorMessage(error),
        };
    }
}

export async function remarcarAgendamentosByBot(agendamentos, bot) {
    try {
        const [agendamentoAnterior, novoAgendamento] = agendamentos ?? [];

        if (!agendamentoAnterior?.id || !novoAgendamento) {
            throw new Error(
                "Não foi possível montar os dados necessários para o reagendamento."
            );
        }

        const axios = axiosApiNewInstance(bot.tenant);

        const parametros = [
            {
                id: agendamentoAnterior.id,
            },
            {
                tipoAgendamento: {
                    id: novoAgendamento.tipoAgendamento?.id,
                },
                pessoaAgendamento: {
                    id: novoAgendamento.pessoaAgendamento?.id,
                },
                dataAgendamento: moment(
                    novoAgendamento.dataAgendamento
                ).format("YYYY-MM-DD"),
                horarioAgendamento: novoAgendamento.horarioAgendamento,
                profissionalAgendamento: {
                    id: novoAgendamento.profissionalAgendamento?.id,
                },
                organizacaoAgendamento: {
                    id: novoAgendamento.organizacaoAgendamento?.id,
                },
                statusAgendamento: {
                    id: novoAgendamento.statusAgendamento?.id,
                },
            },
        ];

        const response = await axios.post(
            endpoints.agendafacil.agendamento.remarcarAgendamento,
            parametros
        );

        return {
            success: true,
            message: "Agendamento remarcado com sucesso!",
            data: response.data,
        };
    } catch (error) {
        reportError(error, "reschedule-appointment");

        return {
            success: false,
            message: getApiErrorMessage(error),
        };
    }
}