export const TOKEN = 'token'
export const MIN_LENGHT_PASS = 6
export const MIN_LENGHT_USERNAME = 4
export const AGENDA_FACIL_AUTH = 'agendaFacilAuth'
export const STATUS_AGENDADO = 1
export const STATUS_REMARCADO = 2
export const STATUS_CANCELADO = 3
export const STATUS_ABERTO = 4
export const STATUS_ATENDIDO = 5
export const MSG_ERROR_MIN_LENGHT_PASS = `A senha deve possuir no mínimo ${MIN_LENGHT_PASS} caracteres.`
export const MSG_ERROR_MIN_LENGHT_USERNAME = `O usuário deve possuir no mínimo ${MIN_LENGHT_USERNAME} caracteres.`
export const MSG_ERROR_COMPARE_PASS = 'As senhas devem ser iguais.'
export const MSG_ERROR_INVALID_EMAIL = 'O email informado é inválido.'
export const TIPOCONTRATO = {
    SESSAO_UNICA: {
        value: 1,
        description: 'Permite com que você utilize apenas 1 sessão por Usuário, derrubando a sessão anterior.',
        title: 'Sessão Única'

    },
    SESSAO_COMPARTILHADA: {
        value: 2,
        description: 'Permite que você utilize o mesmo Usuário para várias sessões simultâneas, porém a cada sessão ativa será contabilizada.',
        title: 'Sessão Compartilhada'
    }
}
export const APPLICATIONS = {
    AGENDA_FACIL: {
        value: 'agendafacil',
        title: 'Agenda Fácil'
    },
    PORTARIUS: {
        value: 'portarius',
        title: 'Portarius'
    }
}