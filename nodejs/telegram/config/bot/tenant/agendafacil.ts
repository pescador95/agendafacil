import {LegacyBot} from "../legacyBot.js";
import {termosCommands} from "../../../commands/termos.js";
import {getPessoaByTelegramId} from "@agendafacil/core/handlers/telegram/pessoa/pessoaHandlers.js";
import {iniciarAtendimento} from "../../../commands/opcoes.js";


const token = process.env.TELEGRAM_TOKEN ?? "";

export const agendaFacilBot = new LegacyBot(token);

agendaFacilBot.tenant = "agendafacil";

const saudacoesRegExp = /^(oi|ola|iniciar|start|comecar|\/start|olá|oi\s+bot|oi\s+amigo|hey|oi\s+ai|bom\s+dia|boa\s+tarde|boa\s+noite)$/i;

agendaFacilBot.onText(saudacoesRegExp, async (msg) => {
    agendaFacilBot.removeTextListener(/^(.*)$/, termosCommands);
    let pessoa = await getPessoaByTelegramId(msg, agendaFacilBot);

    if (pessoa?.nome && pessoa?.id) {
        iniciarAtendimento(msg, agendaFacilBot, pessoa);
    }
    if (!pessoa) {
        termosCommands(msg, agendaFacilBot);
    }
});

export async function enviarMensagemAgendaFacil(id, mensagem) {

    await agendaFacilBot.sendMessage(id, mensagem);
}