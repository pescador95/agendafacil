export const profissionalDisponivel = {};

export async function setProfissionalDisponivel(chatId, newProfissionalDisponivel) {
    if (!profissionalDisponivel[chatId]) {
        profissionalDisponivel[chatId] = {};
    }

    if (newProfissionalDisponivel) {
        profissionalDisponivel[chatId].listaProfissional =
            newProfissionalDisponivel;
    }
}

export async function getProfissionalDisponivel(chatId, id) {
    if (!profissionalDisponivel[chatId]) {
        profissionalDisponivel[chatId] = {};
    }

    const listaProfissional = profissionalDisponivel[chatId]?.listaProfissional;
    if (listaProfissional) {
        const profissional = listaProfissional.find((org) => org.id == id);
        return profissional || null;
    }
    return null;
}
