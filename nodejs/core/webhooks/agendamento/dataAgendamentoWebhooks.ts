import {axiosApiNewInstance} from "../../config/axios/apiService.js";
import {endpoints} from "../../endpoints/endpoints.js";
import {reportError} from "../../telemetry.js";

export async function checkDataAgendamento(
    agendamentoVerificar,
    bot,
    reagendar = false
) {
    try {
        const axios = axiosApiNewInstance(bot.tenant);

        const response = await axios.post(
            endpoints.agendafacil.agendamento.verificarDataAgendamento,
            agendamentoVerificar,
            {
                params: {
                    reagendar,
                },
            }
        );

        return Boolean(response);
    } catch (error) {
        reportError(error, "check-appointment-date");
        return false;
    }
}
