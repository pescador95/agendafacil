import {iniciarAtendimento, listaOpcoesComandos} from "./opcoes.js";
import {getPessoa, getPessoaByTelegramId} from "@agendafacil/core/handlers/telegram/pessoa/pessoaHandlers.js";
import {validaCelular, validaCpf} from "@agendafacil/core/utils/validators.js";
import {reportError} from "@agendafacil/core";

export async function greetingsCommand(msg, bot, reincidencia) {
    bot.removeTextListener(/^(.*)$/);

    const message =
        `Por favor, digite o número do CPF ou telefone da pessoa que deseja atendimento.\n\n` +
        `Para telefone, digite o número do celular no formato DDD + número.\n` +
        `Exemplo: (45) 9 9123-4567 ou 45991234567\n\n` +
        `Para CPF, siga o exemplo abaixo.\n` +
        `Exemplo: 012.456.789-00 ou 01245678900.`;

    const telefone = msg.from.contact?.phone_number;

    const pessoa = await getPessoaByTelegramId(msg, bot);

    if (pessoa?.nome && pessoa?.id) {
        return iniciarAtendimento(msg, bot, pessoa);
    }

    if (!pessoa) {
        if (!telefone) {
            await bot.sendMessage(msg.chat.id, message);
        }

        const listener = /^(.*)$/;

        bot.onText(listener, async (matchMsg, match) => {
            bot.removeTextListener(listener);

            try {
                const ident = String(match?.[1] ?? match?.[0] ?? "")
                    .replace(/\D/g, "");

                if (!validaCpf(ident) && !validaCelular(ident)) {
                    await bot.sendMessage(
                        matchMsg.chat.id,
                        "Desculpe, mas o número informado não é um CPF ou telefone válido."
                    );

                    return greetingsCommand(msg, bot, reincidencia);
                }

                await getPessoa(
                    ident,
                    msg,
                    bot,
                    listaOpcoesComandos,
                    reincidencia
                );
            } catch (error) {
                reportError(error, "handle-telegram-greeting");
            }
        });
    }
}
