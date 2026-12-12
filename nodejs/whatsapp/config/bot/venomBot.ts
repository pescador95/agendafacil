import {
    confirmarAgendamento,
    confirmarReagendamento,
    listarAgendamentoByPessoa,
    marcarAgendamento,
    montarAgendamento,
    remarcarAgendamento
} from "@agendafacil/core/handlers/whatsapp/agendamento/agendamentoHandlers.js";

import {LegacyWhatsAppClient} from "./legacyWhatsAppClient.js";

import {
    botStates,
    getPreferencia,
    getReagendar,
    reagendar,
    setPreferencia,
    setState
} from "@agendafacil/core/whatsapp/config/objetos/setState.js";

import {termos} from "../../commands/termos.js";
import {greetings} from "../../commands/greetings.js";

import {
    confirmarPessoa,
    createPessoa,
    getPessoa,
    getPessoaByWhatsApp,
    makeCelularPessoa,
    makeCpfPessoa,
    makeDataNascimentoPessoa,
    makeNomePessoa
} from "@agendafacil/core/handlers/whatsapp/pessoa/pessoaHandlers.js";

import {iniciarAtendimento, listaOpcoes} from "../../commands/opcoes.js";

import {
    getAgendamentoData,
    getAgendamentoHorario,
    getAgendamentoOrganizacao,
    getAgendamentoProfissional,
    getAgendamentoTipo,
    setAgendamento
} from "@agendafacil/core/whatsapp/config/objetos/setAgendamento.js";

import {montarOrganizacoesByAgendamento} from "@agendafacil/core/handlers/whatsapp/organizacao/organizacaoHandlers.js";
import {getOrganizacaoDisponivel} from "@agendafacil/core/whatsapp/config/objetos/setOrganizacao.js";

import {
    montarTiposAgendamentoByOrganizacao
} from "@agendafacil/core/handlers/whatsapp/agendamento/tipoAgendamentoHandlers.js";

import {getTipoDisponivel} from "@agendafacil/core/whatsapp/config/objetos/setTipo.js";

import {
    listenForDateSelection,
    montarDataAgendamento,
    montarDataAgendamentoIgual,
    montarHorarioAgendamento
} from "@agendafacil/core/handlers/whatsapp/agendamento/dataAgendamentoHandlers.js";

import {
    dataEscolhida,
    getDataDisponivel,
    getDataEscolhida,
    setDataEscolhida
} from "@agendafacil/core/whatsapp/config/objetos/setData.js";

import {
    montarPreferenciaProfissional,
    montarProfissionaisByAgendamento
} from "@agendafacil/core/handlers/whatsapp/pessoa/profissionalHandlers.js";

import {getProfissionalDisponivel} from "@agendafacil/core/whatsapp/config/objetos/setProfissional.js";
import {getHorarioDisponivel} from "@agendafacil/core/whatsapp/config/objetos/setHorario.js";

import {getAgendamentoConfirmado} from "@agendafacil/core/whatsapp/config/objetos/setAgendamentoConfirmado.js";
import {getAgendamentosReagendar} from "@agendafacil/core/whatsapp/config/objetos/setAgendamentosReagendar.js";

import {
    getReagendamentoConfirmado,
    setReagendamentoConfirmado
} from "@agendafacil/core/whatsapp/config/objetos/setReagendamentoConfirmado.js";

import {limparAgedamentoById, limparBotStateById} from "@agendafacil/core/whatsapp/config/objetos/limparObjetos.js";

import {
    getCelularPessoa,
    getCpfPessoa,
    getPessoaObj,
    setPessoa
} from "@agendafacil/core/whatsapp/config/objetos/setPessoa.js";

import {dataAgendamento, isValidDate, validaCelular, validaCpf} from "@agendafacil/core/utils/validators.js";

import {formatDateReverse} from "@agendafacil/core/utils/formatters.js";
import {reportError} from "@agendafacil/core";

const saudacoesRegExp =
    /^(oi|ola|iniciar|start|comecar|\/start|olá|oi\s+bot|oi\s+amigo|hey|oi\s+ai|bom\s+dia|boa\s+tarde|boa\s+noite)$/i;

const regexGlobal = /^(.*)$/;

/**
 * Normaliza o telefone recebido do WhatsApp para o formato
 * nacional utilizado pelo cadastro do Agenda Fácil.
 *
 * Exemplos:
 * 554599953056 -> 45999953056
 * 554591330277 -> 45991330277
 *
 * O nono dígito é inserido somente quando o número nacional
 * possui dez dígitos. Números com onze dígitos são preservados.
 */
function normalizeWhatsAppPhone(sender: string): string | null {
    let phone = sender.replace(/\D/g, "");

    if (
        phone.startsWith("55") &&
        (phone.length === 12 || phone.length === 13)
    ) {
        phone = phone.slice(2);
    }

    if (phone.length === 10) {
        phone = `${phone.slice(0, 2)}9${phone.slice(2)}`;
    }

    return validaCelular(phone) ? phone : null;
}

export const bot = new LegacyWhatsAppClient({
    allowGroupMessages: process.argv.includes("--allow-group-messages"),
});
bot.tenant = "agendafacil";

function startBot(bot) {
    bot.onMessage(async (msg) => {
        const chatId = msg.from;

        if (!botStates[chatId]) {
            botStates[chatId] = {
                state: "initial",
            };
        }

        const currentState = botStates[chatId].state;
        const pessoa = botStates[chatId].pessoa;

        switch (currentState) {
            // Mensagem inicial ou saudação
            case "initial": {
                const telefone = normalizeWhatsAppPhone(msg.sender ?? "");

                if (telefone) {
                    const identificado = await getPessoaByWhatsApp(
                        telefone,
                        msg,
                        bot
                    );

                    if (identificado) {
                        break;
                    }
                }

                // Somente quem não foi identificado recebe os termos.
                await termos(msg, bot);
                setState(chatId, "resposta_termo");
                break;
            }

            case "resposta_termo":
                switch (msg.body) {
                    case "1": {
                        const telefone = normalizeWhatsAppPhone(
                            msg.sender ?? ""
                        );

                        if (telefone) {
                            const pessoaIdentificada =
                                await getPessoaByWhatsApp(
                                    telefone,
                                    msg,
                                    bot
                                );

                            if (pessoaIdentificada) {
                                break;
                            }
                        }

                        // Se o número não estiver cadastrado ou não puder
                        // ser normalizado, mantém a identificação manual.
                        await greetings(msg, bot);
                        break;
                    }

                    case "2":
                        await bot.sendText(
                            chatId,
                            'Precisamos que aceite nossa política de privacidade para que possamos dar continuidade em seu atendimento.\nSe precisar estou á disposição.\nPara me chamar é só mandar um "oi"'
                        );

                        setState(chatId, "initial");
                        break;

                    default:
                        await bot.sendText(
                            chatId,
                            "Desculpe, não entendi.\nPor gentileza, digite *1* para aceitar nossas políticas de privacidade ou *2* para recusá-las."
                        );
                        break;
                }
                break;

            case "aceita_termo":
                try {
                    const identPattern = /^(?:\d{11})$/;
                    const ident = msg.body.replace(/\D/g, "");
                    let cpf, celular;

                    if (identPattern.test(ident)) {
                        if (validaCpf(ident)) {
                            cpf = ident;
                            await getPessoa(cpf, msg, bot, false);
                        }

                        if (!cpf && validaCelular(ident)) {
                            celular = ident;
                            await getPessoa(celular, msg, bot, false);
                        }

                        if (!cpf && !celular) {
                            await bot.sendText(
                                chatId,
                                "Desculpe, não entendi.\nPor gentileza, confirme se o número inserido está seguindo um dos exemplos abaixo.\n\nExemplo celular: (45) 9 9123-4567 ou 45991234567.\n\nExemplo CPF: 012.456.789-00 ou 012345678900."
                            );
                        }
                    }

                    if (!identPattern.test(ident)) {
                        await bot.sendText(
                            chatId,
                            "Desculpe, mas o número informado não possui exatamente 11 dígitos numéricos.\nPor gentileza, confirme se o número inserido está seguindo um dos exemplos abaixo.\n\nExemplo celular: (45) 9 9123-4567 ou 45991234567.\n\nExemplo CPF: 012.456.789-00 ou 012345678900."
                        );
                    }
                } catch (error) {
                    reportError(error, "handle-whatsapp-person-identity");
                }
                break;

            case "aguardando_makeNomePessoa":
                try {
                    const nomePattern =
                        /^[A-Za-záàâãéèêíïóôõöúçñÁÀÂÃÉÈÊÍÏÓÔÕÖÚÇÑ ]+$/;

                    const nome = msg.body;

                    if (nomePattern.test(nome)) {
                        await setPessoa(chatId, nome);
                        await makeDataNascimentoPessoa(msg, bot);
                    }

                    if (!nomePattern.test(nome)) {
                        await bot.sendText(
                            chatId,
                            "Desculpe, o nome foi considerado inválido.\nPor gentileza, verifique se foi inserido algum número ou simbolo e retire-o.\n\nDigite o *nome completo* novamente:"
                        );
                    }
                } catch (error) {
                    reportError(error, "handle-whatsapp-birth-date");
                }
                break;

            case "aguardando_makeDataNascimentoPessoa":
                try {
                    const dataNascimento = msg.body;

                    if (isValidDate(dataNascimento)) {
                        await setPessoa(
                            chatId,
                            false,
                            formatDateReverse(dataNascimento)
                        );

                        const celular = await getCelularPessoa(chatId);

                        if (!celular) {
                            await makeCelularPessoa(msg, bot);
                        }

                        if (celular) {
                            await makeCpfPessoa(msg, bot);
                        }
                    }

                    if (!isValidDate(dataNascimento)) {
                        await bot.sendText(
                            chatId,
                            "A data digitada não é válida.\nPor favor, digite a *data* no formato abaixo.\n\nDD/MM/AAAA\nExemplo: 01/01/2000"
                        );
                    }
                } catch (error) {
                    reportError(error, "handle-whatsapp-phone");
                }
                break;

            case "aguardando_makeCelularPessoa":
                try {
                    const contato = msg.body.replace(/\D/g, "");

                    if (validaCelular(contato)) {
                        await setPessoa(
                            chatId,
                            false,
                            false,
                            false,
                            contato
                        );

                        const cpf = await getCpfPessoa(chatId);

                        if (!cpf) {
                            await makeCpfPessoa(msg, bot);
                        }

                        if (cpf) {
                            const pessoObjeto = await getPessoaObj(chatId);
                            await confirmarPessoa(msg, bot, pessoObjeto);
                        }
                    }

                    if (!validaCelular(contato)) {
                        await bot.sendText(
                            chatId,
                            "O celular não é válido.\nPor favor, digite o *número do celular* no formato *DDD + número*."
                        );
                    }
                } catch (error) {
                    reportError(error, "handle-whatsapp-cpf");
                }
                break;

            case "aguardando_makeCpfPessoa":
                try {
                    const cpf = msg.body.replace(/\D/g, "");

                    if (validaCpf(cpf)) {
                        await setPessoa(chatId, false, false, cpf);

                        const pessoObjeto = await getPessoaObj(chatId);
                        await confirmarPessoa(msg, bot, pessoObjeto);
                    }

                    if (!validaCpf(cpf)) {
                        await bot.sendText(
                            chatId,
                            "O CPF informado não é válido.\nPor favor, digite o *CPF* no formato 012.456.789-00 ou 01234567899."
                        );
                    }
                } catch (error) {
                    reportError(error, "handle-whatsapp-menu");
                }
                break;

            case "menu":
                switch (msg.body) {
                    case "1":
                        await reagendar(chatId, false);
                        await montarOrganizacoesByAgendamento(msg, bot, pessoa);
                        break;

                    case "2":
                        await reagendar(chatId, true);
                        await listarAgendamentoByPessoa(msg, bot, pessoa, true);
                        break;

                    case "3":
                        await listarAgendamentoByPessoa(msg, bot, pessoa, false);
                        break;

                    case "4":
                        await limparAgedamentoById(chatId);
                        await limparBotStateById(chatId);

                        await bot.sendText(
                            chatId,
                            "Foi um prazer atender você! Se precisar de algum auxilio, sempre estarei disponível para lhe ajudar, basta retornar o contato por meio deste canal.\n\nAté a próxima!"
                        );
                        break;

                    default:
                        await bot.sendText(
                            chatId,
                            "Por gentileza, escolha *digitando apenas o número* correspondente a opção desejada:\n\n*1* - Agendar\n*2* - Reagendar\n*3* - Listar meus agendamentos\n*4* - Finalizar atendimento\n\n```digite o número de uma das opções```"
                        );
                        break;
                }
                break;

            case "aguardando_oldAgendamento":
                try {
                    const escolha = msg.body;

                    const oldAgendamentoSelecinado =
                        await getAgendamentosReagendar(chatId, escolha);

                    if (oldAgendamentoSelecinado) {
                        const preferencia = await getPreferencia(chatId);

                        const oldAgendamento = await montarAgendamento(
                            msg,
                            bot,
                            oldAgendamentoSelecinado.organizacaoAgendamento,
                            oldAgendamentoSelecinado.dataAgendamento,
                            oldAgendamentoSelecinado.tipoAgendamento,
                            oldAgendamentoSelecinado.horarioAgendamento,
                            oldAgendamentoSelecinado.profissionalAgendamento,
                            preferencia,
                            pessoa,
                            true,
                            oldAgendamentoSelecinado
                        );

                        setReagendamentoConfirmado(chatId, oldAgendamento);

                        await montarOrganizacoesByAgendamento(msg, bot, pessoa);
                    }

                    if (!oldAgendamentoSelecinado) {
                        await bot.sendText(chatId, "Agendamento não encontrado");
                        return listaOpcoes(msg, bot, true);
                    }
                } catch (error) {
                    reportError(error, "handle-whatsapp-organization");
                }
                break;

            case "aguardando_organização":
                try {
                    const escolha = msg.body;

                    const organizacaoSelecionada =
                        await getOrganizacaoDisponivel(chatId, escolha);

                    if (organizacaoSelecionada) {
                        const tipoAgendamento = await getAgendamentoTipo(chatId);

                        setAgendamento(
                            chatId,
                            pessoa,
                            tipoAgendamento,
                            false,
                            organizacaoSelecionada
                        );

                        montarTiposAgendamentoByOrganizacao(
                            msg,
                            bot,
                            organizacaoSelecionada
                        );
                    }

                    if (!organizacaoSelecionada) {
                        await bot.sendText(chatId, "Organização não encontrada");
                        await montarOrganizacoesByAgendamento(msg, bot, pessoa);
                    }
                } catch (error) {
                    reportError(error, "handle-whatsapp-appointment-type");
                }
                break;

            case "aguardando_tipo":
                try {
                    const escolha = msg.body;
                    const tipoSelecionado = await getTipoDisponivel(chatId, escolha);
                    const organizacao = await getAgendamentoOrganizacao(chatId);

                    if (tipoSelecionado) {
                        setAgendamento(chatId, pessoa, tipoSelecionado);

                        montarDataAgendamento(
                            msg,
                            bot,
                            organizacao,
                            pessoa,
                            tipoSelecionado
                        );
                    }

                    if (!tipoSelecionado) {
                        await bot.sendText(chatId, "Tipo não encontrado");

                        await montarTiposAgendamentoByOrganizacao(
                            msg,
                            bot,
                            organizacao
                        );
                    }
                } catch (error) {
                    reportError(error, "handle-whatsapp-date");
                }
                break;


            case "aguardando_data":
                try {
                    const escolha = msg.body;
                    const dataSelecionada = await getDataDisponivel(chatId, escolha);
                    const organizacao = await getAgendamentoOrganizacao(chatId);
                    const tipoAgendamento = await getAgendamentoTipo(chatId);

                    if (!dataSelecionada) {
                        await bot.sendText(chatId, "Data não encontrada");

                        await montarDataAgendamento(
                            msg,
                            bot,
                            organizacao,
                            pessoa,
                            tipoAgendamento
                        );

                        break;
                    }

                    // A opção personalizada não possui uma data no campo "dia".
                    // Não utilizar o ID, pois a numeração das opções é dinâmica.
                    if (!dataSelecionada.dia) {
                        await setState(chatId, "data_personalizada");

                        await bot.sendText(
                            chatId,
                            "Por gentileza, digite a *data* seguindo esse formato DD/MM/YYYY.\n\nExemplo: 01/01/2023"
                        );

                        break;
                    }

                    const dataFormatada = await listenForDateSelection(
                        msg,
                        bot,
                        dataSelecionada,
                        false,
                        organizacao,
                        pessoa,
                        tipoAgendamento
                    );

                    if (!dataFormatada) {
                        break;
                    }

                    const possuiAgendamento = await dataAgendamento(
                        dataFormatada,
                        pessoa,
                        bot
                    );

                    if (!possuiAgendamento) {
                        await setAgendamento(
                            chatId,
                            pessoa,
                            tipoAgendamento,
                            false,
                            false,
                            false,
                            false,
                            dataFormatada
                        );

                        montarPreferenciaProfissional(msg, bot);
                    } else {
                        await setDataEscolhida(chatId, dataFormatada);

                        await montarDataAgendamentoIgual(
                            msg,
                            bot,
                            dataFormatada
                        );
                    }
                } catch (error) {
                    reportError(error, "handle-whatsapp-date-selection");
                }
                break;


            case "data_personalizada":
                try {
                    const dataInserida = msg.body;

                    if (isValidDate(dataInserida)) {
                        const tipoAgendamento = await getAgendamentoTipo(chatId);
                        const organizacao = await getAgendamentoOrganizacao(chatId);

                        const dataFormatada = await listenForDateSelection(
                            msg,
                            bot,
                            dataInserida,
                            true,
                            organizacao,
                            pessoa,
                            tipoAgendamento
                        );

                        if (dataFormatada) {
                            const possuiAgendamento = await dataAgendamento(
                                dataFormatada,
                                pessoa,
                                bot
                            );

                            if (!possuiAgendamento) {
                                await setAgendamento(
                                    chatId,
                                    pessoa,
                                    tipoAgendamento,
                                    false,
                                    false,
                                    false,
                                    false,
                                    dataFormatada
                                );

                                montarPreferenciaProfissional(msg, bot);
                            }

                            if (possuiAgendamento) {
                                await setDataEscolhida(chatId, dataFormatada);

                                await montarDataAgendamentoIgual(
                                    msg,
                                    bot,
                                    dataFormatada
                                );
                            }
                        }
                    }

                    if (!isValidDate(dataInserida)) {
                        await bot.sendText(
                            chatId,
                            "A data digitada não é válida.\nPor favor, digite a data no formato abaixo.\n\nDD/MM/AAAA\nExemplo: 01/01/2000"
                        );
                    }
                } catch (error) {
                    reportError(error, "handle-whatsapp-professional");
                }
                break;

            case "aguardando_dataAgendamentoIgual": {
                const tipoAgendamento = await getAgendamentoTipo(chatId);
                const organizacao = await getAgendamentoOrganizacao(chatId);
                const dataFormatada = await getDataEscolhida(chatId);

                switch (msg.body) {
                    case "1":
                        await setAgendamento(
                            chatId,
                            pessoa,
                            tipoAgendamento,
                            false,
                            false,
                            false,
                            false,
                            dataFormatada
                        );

                        montarPreferenciaProfissional(msg, bot);
                        break;

                    case "2":
                        if (dataEscolhida[chatId]) {
                            delete dataEscolhida[chatId];
                        }

                        await montarDataAgendamento(
                            msg,
                            bot,
                            organizacao,
                            pessoa,
                            tipoAgendamento,
                            true
                        );
                        break;

                    default:
                        await bot.sendText(chatId, "Desculpe, não entendi.");
                        await montarDataAgendamentoIgual(
                            msg,
                            bot,
                            dataFormatada
                        );
                        break;
                }
                break;
            }

            case "aguardando_preferenciaProfissional":
                try {
                    const organizacao = await getAgendamentoOrganizacao(chatId);
                    const dataAgendamento = await getAgendamentoData(chatId);
                    const tipoAgendamento = await getAgendamentoTipo(chatId);

                    switch (msg.body) {
                        case "1":
                            await setPreferencia(chatId, true);

                            await montarProfissionaisByAgendamento(
                                msg,
                                bot,
                                organizacao,
                                dataAgendamento,
                                tipoAgendamento,
                                true,
                                pessoa
                            );
                            break;

                        case "2": {
                            await setPreferencia(chatId, false);

                            const reagendar = await getReagendar(chatId);

                            await montarHorarioAgendamento(
                                msg,
                                bot,
                                organizacao,
                                dataAgendamento,
                                tipoAgendamento,
                                false,
                                pessoa,
                                null,
                                reagendar
                            );
                            break;
                        }

                        default:
                            await bot.sendText(chatId, "Desculpe, não entendi.");
                            montarPreferenciaProfissional(msg, bot);
                            break;
                    }
                } catch (error) {
                    reportError(error, "handle-whatsapp-time");
                }
                break;

            case "aguardando_profissional":
                try {
                    const escolha = msg.body;

                    const profissionalSelecionado =
                        await getProfissionalDisponivel(chatId, escolha);

                    const dataAgendamento = await getAgendamentoData(chatId);
                    const tipoAgendamento = await getAgendamentoTipo(chatId);
                    const preferencia = await getPreferencia(chatId);
                    const organizacao = await getAgendamentoOrganizacao(chatId);

                    if (profissionalSelecionado) {
                        setAgendamento(
                            chatId,
                            pessoa,
                            false,
                            profissionalSelecionado
                        );

                        await montarHorarioAgendamento(
                            msg,
                            bot,
                            organizacao,
                            dataAgendamento,
                            tipoAgendamento,
                            preferencia,
                            pessoa,
                            profissionalSelecionado,
                            false
                        );
                    }

                    if (!profissionalSelecionado) {
                        await bot.sendText(chatId, "Profissional não encontrado");

                        await montarProfissionaisByAgendamento(
                            msg,
                            bot,
                            organizacao,
                            dataAgendamento,
                            tipoAgendamento,
                            preferencia,
                            pessoa
                        );
                    }
                } catch (error) {
                    reportError(error, "handle-whatsapp-confirmation");
                }
                break;

            case "Aguardando_horario":
                try {
                    const escolha = msg.body;

                    const horarioSelecionado =
                        await getHorarioDisponivel(chatId, escolha);

                    const organizacao = await getAgendamentoOrganizacao(chatId);
                    const dataAgendamento = await getAgendamentoData(chatId);
                    const tipoAgendamento = await getAgendamentoTipo(chatId);
                    const profissional = await getAgendamentoProfissional(chatId);
                    const reagendar = await getReagendar(chatId);
                    const comPreferencia = await getPreferencia(chatId);

                    if (horarioSelecionado) {
                        await setAgendamento(
                            chatId,
                            pessoa,
                            false,
                            false,
                            false,
                            false,
                            false,
                            false,
                            horarioSelecionado
                        );

                        const agendamento = await montarAgendamento(
                            msg,
                            bot,
                            organizacao,
                            dataAgendamento,
                            tipoAgendamento,
                            horarioSelecionado,
                            profissional,
                            comPreferencia,
                            pessoa,
                            false
                        );

                        if (!reagendar) {
                            confirmarAgendamento(
                                msg,
                                bot,
                                agendamento,
                                pessoa
                            );
                        }

                        if (reagendar) {
                            const oldAgendamento =
                                await getReagendamentoConfirmado(chatId);

                            confirmarReagendamento(
                                msg,
                                bot,
                                oldAgendamento,
                                agendamento,
                                pessoa
                            );
                        }
                    }

                    if (!horarioSelecionado) {
                        await bot.sendText(chatId, "Horário não encontrado");

                        await montarHorarioAgendamento(
                            msg,
                            bot,
                            organizacao,
                            dataAgendamento,
                            tipoAgendamento,
                            comPreferencia,
                            pessoa,
                            profissional,
                            reagendar
                        );
                    }
                } catch (error) {
                    reportError(error, "handle-whatsapp-reschedule-confirmation");
                }
                break;

            case "aguardando_confirmação":
                switch (msg.body) {
                    case "1": {
                        const pAgendamento = await getAgendamentoConfirmado(chatId);

                        await marcarAgendamento(
                            pAgendamento?.newAgendamento,
                            bot,
                            msg
                        );

                        await listaOpcoes(msg, bot, true);
                        break;
                    }

                    case "2":
                        await bot.sendText(chatId, "Agendamento não efetuado.");
                        await limparAgedamentoById(chatId);
                        await listaOpcoes(msg, bot, true);
                        break;

                    case "3":
                        await bot.sendText(chatId, "Agendamento cancelado.");
                        await limparAgedamentoById(chatId);
                        await listaOpcoes(msg, bot, true);
                        break;

                    default: {
                        await bot.sendText(chatId, "Desculpe, não entendi.");

                        const organizacao = await getAgendamentoOrganizacao(chatId);
                        const dataAgendamento = await getAgendamentoData(chatId);
                        const tipoAgendamento = await getAgendamentoTipo(chatId);
                        const profissional = await getAgendamentoProfissional(chatId);
                        const horarioAgendamento = await getAgendamentoHorario(chatId);
                        const preferencia = await getPreferencia(chatId);

                        const agendamento = await montarAgendamento(
                            msg,
                            bot,
                            organizacao,
                            dataAgendamento,
                            tipoAgendamento,
                            horarioAgendamento,
                            profissional,
                            preferencia,
                            pessoa,
                            false
                        );

                        confirmarAgendamento(msg, bot, agendamento, pessoa);
                        break;
                    }
                }
                break;

            case "aguardando_confirmaçãoReagendar":
                switch (msg.body) {
                    case "1": {
                        const pNewAgendamento =
                            await getAgendamentoConfirmado(chatId);

                        const pOldAgendamento =
                            await getReagendamentoConfirmado(chatId);

                        await remarcarAgendamento(
                            pOldAgendamento,
                            pNewAgendamento,
                            bot,
                            msg
                        );

                        await listaOpcoes(msg, bot, true);
                        break;
                    }

                    case "2":
                        await bot.sendText(chatId, "Reagendamento não efetuado.");
                        await limparAgedamentoById(chatId);
                        await listaOpcoes(msg, bot, true);
                        break;

                    case "3":
                        await bot.sendText(chatId, "Reagendamento cancelado.");
                        await limparAgedamentoById(chatId);
                        await listaOpcoes(msg, bot, true);
                        break;

                    default: {
                        await bot.sendText(chatId, "Desculpe, não entendi.");

                        const organizacao = await getAgendamentoOrganizacao(chatId);
                        const dataAgendamento = await getAgendamentoData(chatId);
                        const tipoAgendamento = await getAgendamentoTipo(chatId);
                        const profissional = await getAgendamentoProfissional(chatId);
                        const horarioAgendamento = await getAgendamentoHorario(chatId);
                        const preferencia = await getPreferencia(chatId);

                        const agendamento = await montarAgendamento(
                            msg,
                            bot,
                            organizacao,
                            dataAgendamento,
                            tipoAgendamento,
                            horarioAgendamento,
                            profissional,
                            preferencia,
                            pessoa,
                            true
                        );

                        const oldAgendamento =
                            await getReagendamentoConfirmado(chatId);

                        confirmarReagendamento(
                            msg,
                            bot,
                            oldAgendamento,
                            agendamento,
                            pessoa
                        );
                        break;
                    }
                }
                break;

            case "aguardando_confirmacaoPessoa":
                switch (msg.body) {
                    case "1":
                        try {
                            const pessoaConfirmado = await getPessoaObj(chatId);

                            if (!pessoaConfirmado) {
                                throw new Error("Dados da pessoa não encontrados.");
                            }

                            const newPessoa = await createPessoa(
                                pessoaConfirmado,
                                bot
                            );

                            if (!newPessoa?.id) {
                                await bot.sendText(
                                    chatId,
                                    "Não foi possível realizar o cadastro. Verifique os dados e tente novamente.",
                                );
                                break;
                            }

                            await setState(chatId, false, newPessoa);

                            await bot.sendText(
                                chatId,
                                "Cadastro realizado com sucesso!",
                            );

                            await iniciarAtendimento(msg, bot, newPessoa);
                        } catch (error) {
                            reportError(error, "create-whatsapp-person");

                            await limparAgedamentoById(chatId);

                            await bot.sendText(
                                chatId,
                                "Não foi possível realizar o cadastro. Tente novamente mais tarde.",
                            );

                            await greetings(msg, bot);
                        }
                        break;

                    case "2":
                        await bot.sendText(chatId, "Vamos corrigir as informações.");
                        await limparAgedamentoById(chatId);
                        await makeNomePessoa(msg, bot, true);
                        break;

                    case "3":
                        await limparBotStateById(chatId);

                        await bot.sendText(
                            chatId,
                            "Foi um prazer atender você! Se precisar de algum auxilio, sempre estarei disponível para lhe ajudar, basta retornar o contato por meio deste canal.\n\nAté a próxima!"
                        );

                        await setState(chatId, "initial");
                        break;

                    default:
                        await bot.sendText(chatId, "Desculpe, não entendi.");

                        const pessoObjeto = await getPessoaObj(chatId);
                        await confirmarPessoa(msg, bot, pessoObjeto);
                        break;
                }
                break;

            default:
                break;
        }
    });
}

startBot(bot);

export async function enviarMensagem(id, mensagem) {
    await bot.sendText(id, mensagem);
}
