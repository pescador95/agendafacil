import {Bot} from "node-telegram-bot-api/node";
import {reportError} from "@agendafacil/core";

export class LegacyBot {
    tenant: string | undefined;
    private readonly bot;
    private listeners;

    constructor(token) {
        this.bot = new Bot(token);
        this.listeners = [];
        this.tenant = undefined;


        this.bot.on("message", async (ctx) => {
            const message = ctx.message;

            if (!message || typeof message.text !== "string") {
                return;
            }

            const listeners = [...this.listeners];
            let matched = false;

            for (const listener of listeners) {
                const match = message.text.match(listener.regex);

                if (!match) {
                    continue;
                }

                matched = true;

                // Não aguarda o fluxo inteiro da conversa.
                // Isso permite que novas mensagens sejam processadas
                // enquanto uma Promise de seleção está aguardando.
                void Promise.resolve()
                    .then(() => listener.callback(message, match))
                    .catch((error) => {
                        reportError(error, "handle-telegram-message");
                    });
            }
        });


        void this.bot.startPolling().catch((error) => {
            reportError(error, "start-telegram-polling");
        });
    }

    onText(regex, callback) {
        this.listeners.push({regex, callback});
        return callback;
    }

    removeTextListener(regex, callback) {
        this.listeners = this.listeners.filter(
            (listener) =>
                listener.regex.source !== regex.source ||
                listener.regex.flags !== regex.flags ||
                (callback !== undefined && listener.callback !== callback)
        );
    }

    sendMessage(chatId, text, options = {}) {
        return this.bot.api.sendMessage({
            chat_id: chatId,
            text,
            ...options,
        }).catch((error) => {
            throw reportError(error, "send-telegram-message");
        });
    }
}
