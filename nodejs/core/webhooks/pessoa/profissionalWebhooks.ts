import {axiosApiNewInstance} from "../../config/axios/apiService.js";

import {endpoints} from "../../endpoints/endpoints.js";

import moment from "moment";
import {reportError} from "../../telemetry.js";

export async function listarProfissionaisByAgendamentoBot(
    organizacao,
    dataAgendamento,
    tipoAgendamento,
    comPreferencia,
    bot
) {
    const axios = axiosApiNewInstance(bot.tenant);
    const parametros = {
        organizacao: organizacao?.id,
        dataAgendamento: moment(dataAgendamento).format("YYYY-MM-DD"),
        tipoAgendamento: tipoAgendamento?.id,
        comPreferencia: comPreferencia,
    };
    try {
        const response = await axios.get(endpoints.agendafacil.profissional.listaProfissionais(
                parametros.organizacao,
                parametros.dataAgendamento,
                parametros.tipoAgendamento,
                parametros.comPreferencia
            )
        );
        return response;
    } catch (error) {
        reportError(error, "list-professionals-by-appointment");
    }
}