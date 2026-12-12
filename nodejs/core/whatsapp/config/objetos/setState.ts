export const botStates = {};

export async function setState(chatId, newState?, newPessoa?) {
    if (!botStates[chatId]) {
        botStates[chatId] = {
            state: newState,
        };
    }
    if (newState) {
        botStates[chatId].state = newState;
    }
    if (newPessoa) {
        botStates[chatId].pessoa = newPessoa;
    }

}

export async function reagendar(chatId, reagendar) {
    if (!botStates[chatId]) {
        botStates[chatId] = {};
    }
    botStates[chatId].reagendar = reagendar;
}

export async function getReagendar(chatId) {
    if (!botStates[chatId]) {
        botStates[chatId] = {};
    }
    return botStates[chatId]?.reagendar;
}

export async function setPreferencia(chatId, comPreferencia) {
    if (!botStates[chatId]) {
        botStates[chatId] = {};
    }
    botStates[chatId].comPreferencia = comPreferencia;
}

export async function getPreferencia(chatId) {
    if (!botStates[chatId]) {
        botStates[chatId] = {};
    }
    return botStates[chatId]?.comPreferencia;
}
