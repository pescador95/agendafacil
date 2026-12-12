import {enviarMensagemAgendaFacil} from "./tenant/agendafacil.js";

import {enviarMensagemBase} from "./tenant/base.js";


export async function enviarMensagemByTenant(id, mensagem, tenant) {
    switch (tenant) {
        case "agendafacil":
            await enviarMensagemAgendaFacil(id, mensagem);
            return true;
        case "base":
            await enviarMensagemBase(id, mensagem);
            return true;
        default:
            break;
    }
}