export const horarioDisponivel = {};

export async function setHorarioDisponivel(chatId, newHorarioDisponivel) {
    if (!horarioDisponivel[chatId]) {
        horarioDisponivel[chatId] = {};
    }

    if (newHorarioDisponivel) {
        horarioDisponivel[chatId].listaHorario = newHorarioDisponivel;
    }
}

export async function getHorarioDisponivel(chatId, id) {
    if (!horarioDisponivel[chatId]) {
        horarioDisponivel[chatId] = {};
    }

    const listaHorario = horarioDisponivel[chatId]?.listaHorario;
    if (listaHorario) {
        const horario = listaHorario.find((org) => org.id == id);
        return horario || null;
    }
    return null;
}