import {limparAgedamentoById} from "@agendafacil/core/whatsapp/config/objetos/limparObjetos.js";

if (typeof limparAgedamentoById !== "function") {
    throw new Error("WhatsApp cleanup command regression");
}
