import {listarOrganizacoesByAgendamentoBot} from "../../../webhooks/organizacao/organizacaoWebhooks.js";
import {reportError} from "../../../telemetry.js";

const TEXT_LISTENER_PATTERN = /^(.*)$/;
const BACK_TO_MENU_ID = 0;
const BACK_TO_MENU_LABEL = "Voltar ao menu";

function normalizeSelection(value: string): string {
    return value
        .normalize("NFD")
        .replace(/[\u0300-\u036f]/g, "")
        .trim()
        .toLocaleLowerCase("pt-BR");
}

export async function montarOrganizacoesByAgendamento(
    msg,
    bot,
    pessoa,
    listaOpcoesComandos
): Promise<{ id: number; nome: string; timeZoneOffset?: string } | null> {
    let removeSelectionListener = () => undefined;
    try {
        const organizacoes = await listarOrganizacoesByAgendamentoBot(bot);
        const quantidade = organizacoes?.data?.length ?? 0;

        if (quantidade === 0) {
            await bot.sendMessage(msg.chat.id, "Não há nenhuma organização disponível para atendimento.");
            return null;
        }

        const opcoes = [
            ...organizacoes.data.map((organizacao) => ({
                id: organizacao.value ?? organizacao.id,
                nome: organizacao.title ?? organizacao.nome,
                timeZoneOffset: organizacao.timeZoneOffset,
            })),
            {id: BACK_TO_MENU_ID, nome: BACK_TO_MENU_LABEL},
        ];
        const keyboard = opcoes.map(({nome}) => [nome]);
        const replyMarkup = {keyboard, one_time_keyboard: true, resize_keyboard: true};

        const selection = new Promise<{
            id: number;
            nome: string;
            timeZoneOffset?: string;
        } | null>((resolve) => {
            let resolved = false;

            const finish = (value) => {
                if (resolved) return;

                resolved = true;
                bot.removeTextListener(TEXT_LISTENER_PATTERN, listener);
                resolve(value);
            };

            const listener = async (message) => {

                if (message.chat?.id !== msg.chat.id || typeof message.text !== "string") {
                    return;
                }

                const selectedOption = opcoes.find(
                    (option) =>
                        normalizeSelection(option.nome) === normalizeSelection(message.text)
                );

                if (!selectedOption) {
                    await bot.sendMessage(
                        message.chat.id,
                        "Organização não encontrada. Selecione uma opção do teclado."
                    );
                    return;
                }

                if (selectedOption.id === BACK_TO_MENU_ID) {
                    finish(null);
                    await listaOpcoesComandos(message, bot, listaOpcoesComandos, pessoa);
                    return;
                }

                finish(selectedOption);
            };

            bot.onText(TEXT_LISTENER_PATTERN, listener);
            removeSelectionListener = () =>
                bot.removeTextListener(TEXT_LISTENER_PATTERN, listener);
        });

        await bot.sendMessage(
            msg.chat.id,
            "Aqui estão as nossas organizações disponíveis.\n" +
            "Selecione qual você deseja agendar o seu atendimento:\n\n",
            {reply_markup: replyMarkup}
        );

        return await selection;
    } catch (error) {
        removeSelectionListener();
        reportError(error, "build-telegram-organization-options");
        await bot.sendMessage(msg.chat.id, "Não foi possível carregar as organizações. Tente novamente.");
        return null;
    }
}
