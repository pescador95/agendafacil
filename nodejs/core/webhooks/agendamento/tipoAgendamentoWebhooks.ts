import {axiosApiNewInstance} from "../../config/axios/apiService.js";

import {endpoints} from "../../endpoints/endpoints.js";
import {reportError} from "../../telemetry.js";


export async function listarTiposAgendamentoByOrganizacaoBot(organizacoes, bot) {
    try {
        const axios = axiosApiNewInstance(bot.tenant);
        return await axios.get(endpoints.agendafacil.tipoAgendamentos.listarTipoAgendamentos(organizacoes)
        );
    } catch (error) {
        reportError(error, "list-appointment-types");
    }

}