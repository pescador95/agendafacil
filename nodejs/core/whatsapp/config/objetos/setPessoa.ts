export const pessoa = {};

export async function setPessoa(chatId, nome?, dataNascimento?, cpf?, celular?) {
    if (!pessoa[chatId]) {
        pessoa[chatId] = {};
    }
    if (nome) {
        pessoa[chatId].nome = nome;
    }
    if (dataNascimento) {
        pessoa[chatId].dataNascimento = dataNascimento;
    }
    if (cpf) {
        pessoa[chatId].cpf = cpf;
    }
    if (celular) {
        pessoa[chatId].celular = celular;
    }
}

export async function getPessoaObj(chatId) {
    if (pessoa[chatId]) {
        return pessoa[chatId];
    }
    return null;
}

export async function getNomePessoa(chatId) {
    if (!pessoa[chatId]) {
        pessoa[chatId] = {};
    }

    const nome = pessoa[chatId]?.nome;
    if (nome) {
        return nome;
    }
    return null;
}

export async function getDataNascimentoPessoa(chatId) {
    if (!pessoa[chatId]) {
        pessoa[chatId] = {};
    }

    const dataNascimento = pessoa[chatId]?.dataNascimento;
    if (dataNascimento) {
        return dataNascimento;
    }
    return null;
}

export async function getCpfPessoa(chatId) {
    if (!pessoa[chatId]) {
        pessoa[chatId] = {};
    }

    const cpf = pessoa[chatId]?.cpf;
    if (cpf) {
        return cpf;
    }
    return null;
}

export async function getCelularPessoa(chatId) {
    if (!pessoa[chatId]) {
        pessoa[chatId] = {};
    }

    const celular = pessoa[chatId]?.celular;
    if (celular) {
        return celular;
    }
    return null;
}
