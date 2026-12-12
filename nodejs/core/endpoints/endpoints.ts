export const Modules = {
    AGENDA_FACIL: 'agendafacil',
    ADMIN: 'admin',
    PORTARIUS: 'portarius',
}

export const endpoints = {
    agendafacil: {
        login: {
            refresh: `/${Modules.AGENDA_FACIL}/auth/refresh`,
            auth: `/${Modules.AGENDA_FACIL}/auth`,
            logout: `/${Modules.AGENDA_FACIL}/auth/logout`,
            forgot: `/${Modules.AGENDA_FACIL}/forgotPassword`,
            recovery: `/${Modules.AGENDA_FACIL}/recoverPassword`,
        },
        agendamento: {
            base: `/${Modules.AGENDA_FACIL}/agendamento`,
            listarPessoaAgendamentos: (reagendar) =>
                `/${Modules.AGENDA_FACIL}/agendamento/bot/listar/meusAgendamentos?reagendar=${reagendar}`,
            listarAgendamentos: (reagendar) => `/${Modules.AGENDA_FACIL}/agendamento/bot/listar?reagendar=${reagendar}`,
            marcarAgendamento: `/${Modules.AGENDA_FACIL}/agendamento/bot/marcar`,
            remarcarAgendamento: `/${Modules.AGENDA_FACIL}/agendamento/bot/remarcar`,
            verificarDataAgendamento: `/${Modules.AGENDA_FACIL}/agendamento/bot/verificarData`,
            count: `/${Modules.AGENDA_FACIL}/agendamento/count`,
            getByid: (id) => `/${Modules.AGENDA_FACIL}/agendamento/${id}`,
            reactive: `/${Modules.AGENDA_FACIL}/agendamento/reactivate`,
            update: `/${Modules.AGENDA_FACIL}/agendamento/status`,
            listarPessoaAgendamentosJSON: (reagendar) =>
                `/${Modules.AGENDA_FACIL}/agendamento/bot/listar/v2/meusAgendamentos?reagendar=${reagendar}`,
        },
        atendimento: {
            base: `/${Modules.AGENDA_FACIL}/atendimento`,
            count: `/${Modules.AGENDA_FACIL}/atendimento/count`,
            getByid: (id) => `/${Modules.AGENDA_FACIL}/atendimento/${id}`,
            reactive: `/${Modules.AGENDA_FACIL}/atendimento/reactivate`,
        },
        configuradorAgendamento: {
            base: `/${Modules.AGENDA_FACIL}/configuradorAgendamento`,
            count: `/${Modules.AGENDA_FACIL}/configuradorAgendamento/count`,
            getByid: (id) => `/${Modules.AGENDA_FACIL}/configuradorAgendamento/${id}`,
        },
        configuradorAgendamentoEspecial: {
            base: `/${Modules.AGENDA_FACIL}/configuradorAgendamentoEspecial`,
            count: `/${Modules.AGENDA_FACIL}/configuradorAgendamentoEspecial/count`,
            getByid: (id) => `/${Modules.AGENDA_FACIL}/configuradorAgendamentoEspecial/${id}`,
        },
        configuradorAusencia: {
            base: `/${Modules.AGENDA_FACIL}/configuradorAusencia`,
            count: `/${Modules.AGENDA_FACIL}/configuradorAusencia/count`,
            getByid: (id) => `/${Modules.AGENDA_FACIL}/configuradorAusencia/${id}`,
        },
        configuradorFeriado: {
            base: `/${Modules.AGENDA_FACIL}/configuradorFeriado`,
            count: `/${Modules.AGENDA_FACIL}/configuradorFeriado/count`,
            getByid: (id) => `/${Modules.AGENDA_FACIL}/configuradorFeriado/${id}`,
            reactive: `/${Modules.AGENDA_FACIL}/configuradorFeriado/reactivate`,
        },

        endereco: {
            base: `/${Modules.AGENDA_FACIL}/endereco`,
            count: `/${Modules.AGENDA_FACIL}/endereco/count`,
            getByid: (id) => `/${Modules.AGENDA_FACIL}/endereco/${id}`,
            reactive: `/${Modules.AGENDA_FACIL}/endereco/reactivate`,
        },
        genero: {
            base: `/${Modules.AGENDA_FACIL}/genero`,
            count: `/${Modules.AGENDA_FACIL}/genero/count`,
            getByid: (id) => `/${Modules.AGENDA_FACIL}/genero/${id}`,
        },
        historicoPessoa: {
            base: `/${Modules.AGENDA_FACIL}/historicoPessoa`,
            count: `/${Modules.AGENDA_FACIL}/historicoPessoa/count`,
            getByid: (id) => `/${Modules.AGENDA_FACIL}/historicoPessoa/${id}`,
            reactive: `/${Modules.AGENDA_FACIL}/historicoPessoa/reactivate`,
        },
        organizacao: {
            base: `/${Modules.AGENDA_FACIL}/organizacao`,
            listaOrganizacoes: `/${Modules.AGENDA_FACIL}/organizacao/bot/`,
            count: `/${Modules.AGENDA_FACIL}/organizacao/count`,
            getByid: (id) => `/${Modules.AGENDA_FACIL}/organizacao/${id}`,
            reactive: `/${Modules.AGENDA_FACIL}/organizacao/reactivate`,
        },
        perfilAcesso: {
            base: `/${Modules.AGENDA_FACIL}/perfilAcesso`,
            count: `/${Modules.AGENDA_FACIL}/perfilAcesso/count`,
            getByid: (id) => `/${Modules.AGENDA_FACIL}/perfilAcesso/${id}`,
        },
        pessoa: {
            base: `/${Modules.AGENDA_FACIL}/pessoa`,
            getByPhone: (telefone) => `/${Modules.AGENDA_FACIL}/pessoa/phone?telefone=${telefone}`,
            getByCPF: (cpf) => `/${Modules.AGENDA_FACIL}/pessoa/cpf?cpf=${cpf}`,
            getByTelegram: (telegramId) => `/${Modules.AGENDA_FACIL}/pessoa/telegram?telegramId=${telegramId}`,
            getByIdent: (ident) => `/${Modules.AGENDA_FACIL}/pessoa/ident?ident=${ident}`,
            createPessoa: `/${Modules.AGENDA_FACIL}/pessoa/bot/create`,
            updatePessoa: (telegramId) => `/${Modules.AGENDA_FACIL}/pessoa/telegram?telegramId=${telegramId}`,
            removeTelegramId: (telegramId) => `/${Modules.AGENDA_FACIL}/pessoa/telegram?telegramId=${telegramId}`,
            sendNotification: `/${Modules.AGENDA_FACIL}/enviarLembrete/:id`,
            count: `/${Modules.AGENDA_FACIL}/pessoa/count`,
            getByid: (id) => `/${Modules.AGENDA_FACIL}/pessoa/${id}`,
            reactive: `/${Modules.AGENDA_FACIL}/pessoa/reactivate`,
            telegram: `/${Modules.AGENDA_FACIL}/pessoa/telegram`,
            telegramEnable: (enabled) => {
                `/${Modules.AGENDA_FACIL}/pessoa/telegram/enable?=${enabled}`
            },
            whatsApp: `/${Modules.AGENDA_FACIL}/pessoa/whatsapp`,
            whatsAppEnable: (enabled) => {
                `/${Modules.AGENDA_FACIL}/pessoa/whatsapp/enable?=${enabled}`
            },
        },

        recoveryPassword: {
            base: `/${Modules.AGENDA_FACIL}/recoverPassword`,
            recoveryPassword: (user) => `/${Modules.AGENDA_FACIL}/recoverPassword/${user}`,
        },
        role: {
            base: `/${Modules.AGENDA_FACIL}/role`,
            count: `/${Modules.AGENDA_FACIL}/role/count`,
            getByid: (id) => `/${Modules.AGENDA_FACIL}/role/${id}`,
        },
        rotina: {
            base: `/${Modules.AGENDA_FACIL}/rotina`,
            count: `/${Modules.AGENDA_FACIL}/rotina/count`,
            getByid: (id) => `/${Modules.AGENDA_FACIL}/rotina/${id}`,
        },
        scheduler: {
            enviarLembrete: `/${Modules.AGENDA_FACIL}/scheduler/enviarLembrete`,
            dispararLembretes: `/${Modules.AGENDA_FACIL}/scheduler/execute`,
        },
        statusAgendamento: {
            base: `/${Modules.AGENDA_FACIL}/statusAgendamento`,
            count: `/${Modules.AGENDA_FACIL}/statusAgendamento/count`,
            getByid: (id) => `/${Modules.AGENDA_FACIL}/statusAgendamento/${id}`,
        },
        tipoAgendamentos: {
            base: `/${Modules.AGENDA_FACIL}/tipoAgendamento`,
            listarTipoAgendamentos: (organizacoes) => `/${Modules.AGENDA_FACIL}/tipoAgendamento/bot?organizacoes=${organizacoes}`,
            count: `/${Modules.AGENDA_FACIL}/tipoAgendamento/count`,
            getByid: (id) => `/${Modules.AGENDA_FACIL}/tipoAgendamento/${id}`,
        },
        profile: {
            base: `/${Modules.AGENDA_FACIL}/uploads`,
            count: `/${Modules.AGENDA_FACIL}/uploads/count`,
            getByid: (id) => `/${Modules.AGENDA_FACIL}/uploads/${id}`,
            reactivate: `/${Modules.AGENDA_FACIL}/uploads/reactivate`,
        },

        profissional: {
            base: `/${Modules.AGENDA_FACIL}/usuario`,
            listaProfissionais: (organizacao, dataAgendamento, tipoAgendamento, comPreferencia) =>
                `/${Modules.AGENDA_FACIL}/usuario/bot?organizacao=${organizacao}&dataAgendamento=${dataAgendamento}&tipoAgendamento=${tipoAgendamento}&comPreferencia=${comPreferencia}`,
            count: `/${Modules.AGENDA_FACIL}/usuario/count`,
            getByid: (id) => `/${Modules.AGENDA_FACIL}/usuario/${id}`,
            reactivate: `/${Modules.AGENDA_FACIL}/usuario/reactivate`,
            copy: `/${Modules.AGENDA_FACIL}/usuario/copy`,
        },
    },
    admin: {
        apihealth: {
            check: `/${Modules.ADMIN}/health`,
        },
        contrato: {
            base: `/${Modules.ADMIN}/contrato`,
            count: `/${Modules.ADMIN}/contrato/count`,
            getByid: (id) => `/${Modules.ADMIN}/contrato/${id}`,
            reactive: `/${Modules.ADMIN}/contrato/reactivate`,
        },
        timeZone: {
            base: `/${Modules.ADMIN}/timezones`,
            getByid: (id) => `/${Modules.ADMIN}/timezones/${id}`,
            list: `/${Modules.ADMIN}/timezones/list`,
        },
        session: {
            base: `/${Modules.ADMIN}/auth`,
            sessions: `/${Modules.ADMIN}/auth/sessions`,
            tenants: `/${Modules.ADMIN}/auth/tenants`,
            flush: `/${Modules.ADMIN}/auth/flush`,
        },
        applicationConfig: {
            base: `/${Modules.ADMIN}/applicationConfig`,
            getByid: (id) => `/${Modules.ADMIN}/applicationConfig/${id}`,
            list: `/${Modules.ADMIN}/applicationConfig`,
            update: `/${Modules.ADMIN}/applicationConfig/admin`,
        }
    },
}