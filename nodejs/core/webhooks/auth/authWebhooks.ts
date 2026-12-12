import {endpoints} from "../../endpoints/endpoints.js";
import {axiosApiNewInstance} from "../../config/axios/apiService.js";
import {reportError} from "../../telemetry.js";


export async function login(api, login, password, bot) {
    try {
        const axios = axiosApiNewInstance(bot.tenant);
        return await axios.post(endpoints.agendafacil.login.auth, {
            login,
            password,
        });
    } catch (error) {
        reportError(error, "login");
    }
}

export async function refresh(api, refreshToken, bot) {
    try {
        const axios = axiosApiNewInstance(bot.tenant);
        return await axios.post(endpoints.agendafacil.login.refresh, {
            refreshToken: refreshToken,
        });
    } catch (error) {
        reportError(error, "refresh-token");
    }
}
