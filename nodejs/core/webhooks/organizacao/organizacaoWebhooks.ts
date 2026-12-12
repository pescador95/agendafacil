import {axiosApiNewInstance} from "../../config/axios/apiService.js";

import {endpoints} from "../../endpoints/endpoints.js";
import {reportError} from "../../telemetry.js";


export async function listarOrganizacoesByAgendamentoBot(bot) {
    try {
        const axios = axiosApiNewInstance(bot.tenant);
        return await axios.get(endpoints.agendafacil.organizacao.listaOrganizacoes);
    } catch (error) {
        reportError(error, "list-organizations-by-appointment");
    }
}