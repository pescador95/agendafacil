package app.api.agendaFacil.business.agendamento.DTO;

public record AgendamentoTable(
        Long id,
        String dataAgendamento,
        String horarioAgendamento,
        String nomePessoa,
        String statusAgendamento,
        String celularPessoa,
        String nomeProfissional,
        String tipoAgendamento,
        String nomeOrganizacao,
        Long agendamentoOld,
        Long statusAgendamentoId,
        Long pessoaAgendamentoId
) {
}