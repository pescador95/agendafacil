import {LegacyBot} from "../legacyBot.js";
import {termosCommands} from "../../../commands/termos.js";
import {getPessoaByTelegramId} from "@agendafacil/core/handlers/telegram/pessoa/pessoaHandlers.js";
import {iniciarAtendimento} from "../../../commands/opcoes.js";


const token = process.env.TELEGRAM_RELEASE_TOKEN ?? "";

export const baseBot = new LegacyBot(token);

baseBot.tenant = "base";

const saudacoesRegExp = /^(oi|ola|iniciar|start|comecar|\/start|olá|oi\s+bot|oi\s+amigo|hey|oi\s+ai|bom\s+dia|boa\s+tarde|boa\s+noite)$/i;

baseBot.onText(saudacoesRegExp, async (msg) => {
    baseBot.removeTextListener(/^(.*)$/, termosCommands);
    let pessoa = await getPessoaByTelegramId(msg, baseBot);
    if (pessoa?.nome && pessoa?.id) {
        iniciarAtendimento(msg, baseBot, pessoa);
    }
    if (!pessoa) {
        termosCommands(msg, baseBot);
    }
});

export async function enviarMensagemBase(id, mensagem) {

    await baseBot.sendMessage(id, mensagem);
}

