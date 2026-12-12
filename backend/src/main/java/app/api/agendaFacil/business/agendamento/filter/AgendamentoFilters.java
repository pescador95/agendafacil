package app.api.agendaFacil.business.agendamento.filter;

import app.core.application.QueryFilter;
import app.core.helpers.utils.BasicFunctions;
import app.core.helpers.utils.StringFunctions;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AgendamentoFilters {

    private static final String table = "agendamento";
    private static final String alias = "a";

    public static QueryFilter makeAgendamentoQueryStringByFilters(LocalDate dataAgendamento, LocalDate dataInicio, LocalDate dataFim, LocalTime horarioAgendamento, LocalTime horarioInicio, LocalTime horarioFim, Long pessoaId, String nomePessoa, String nomeProfissional, Long idStatus, Long organizacaoId, Long tipoAgendamentoId, Long profissionalId, String sortQuery, Integer pageIndex, Integer pageSize, Boolean ativo, String strgOrder, String view) {

        StringBuilder sql, count, join, where, groupBy, orderBy, limit;

        count = StringFunctions.count(table, alias, strgOrder);
        join = StringFunctions.join();
        where = StringFunctions.where(alias, ativo);
        groupBy = StringFunctions.groupBy(alias, strgOrder);
        orderBy = StringFunctions.orderBy(alias, strgOrder, sortQuery);
        limit = StringFunctions.paginate(pageSize, pageIndex);

        Map<String, Object> params = new HashMap<>();

        switch (view) {
            case "select":
                sql = new StringBuilder("SELECT a.id as VALUE, p.nome AS TITLE,  concat(to_char(a.dataagendamento, 'DD/MM/YYYY'),' - ',to_char(a.horarioagendamento, 'HH24:MI:SS'),' - ',o.nome) AS subtitle FROM agendamento a ");
                join.append("JOIN organizacao o ON a.organizacaoId = o.id ");
                join.append("JOIN pessoa p ON a.pessoaId = p.id ");
                break;
            case "table":
                sql = new StringBuilder(
                        "SELECT a.id AS id, to_char(a.dataagendamento, 'DD/MM/YYYY') AS dataAgendamento, to_char(a.horarioagendamento, 'HH24:MI') AS horarioAgendamento, p.nome AS nomePessoa, s.status AS statusAgendamento, p.celular AS celularPessoa, pr.nome AS nomeProfissional, t.tipoagendamento AS tipoAgendamento, o.nome AS nomeOrganizacao, a.agendamentooldid AS agendamentoOld, a.statusagendamentoid AS statusAgendamentoId, a.pessoaid AS pessoaAgendamentoId FROM agendamento a "
                );
                join.append("JOIN organizacao o ON a.organizacaoId = o.id ");
                join.append("JOIN pessoa p ON a.pessoaId = p.id ");
                join.append("JOIN statusagendamento s ON a.statusAgendamentoId = s.id ");
                join.append("JOIN tipoagendamento t ON a.tipoAgendamentoID = t.id ");
                join.append("JOIN usuario u ON a.profissionalId = u.id ");
                join.append("JOIN pessoa pr ON u.pessoaId = pr.id ");
                break;
            default:
                sql = StringFunctions.select(table, alias);
                join.append("JOIN usuario u ON a.profissionalId = u.id ");
                join.append("JOIN pessoa p ON a.pessoaId = p.id ");
        }

        if (BasicFunctions.isNotNull(idStatus)) {
            where.append("AND a.statusAgendamentoId = :statusId ");
            params.put("statusId", idStatus);
        }

        if (BasicFunctions.isNotNull(tipoAgendamentoId)) {
            where.append("AND a.tipoAgendamentoId = :tipoAgendamentoId ");
            params.put("tipoAgendamentoId", tipoAgendamentoId);
        }

        if (BasicFunctions.isNotNull(dataAgendamento)) {
            where.append("AND a.dataAgendamento = :dataAgendamento ");
            params.put("dataAgendamento", dataAgendamento);
        }
        if (BasicFunctions.isNotNull(dataInicio)) {
            where.append("AND a.dataAgendamento >= :dataInicio ");
            params.put("dataInicio", dataInicio);
        }
        if (BasicFunctions.isNotNull(dataFim)) {
            where.append("AND a.dataAgendamento <= :dataFim ");
            params.put("dataFim", dataFim);
        }
        if (BasicFunctions.isNotNull(horarioAgendamento)) {
            where.append("AND a.horarioAgendamento = :horarioAgendamento ");
            params.put("horarioAgendamento", horarioAgendamento);
        }
        if (BasicFunctions.isNotNull(horarioInicio)) {
            where.append("AND a.horarioAgendamento >= :horarioInicio ");
            params.put("horarioInicio", horarioInicio);
        }
        if (BasicFunctions.isNotNull(horarioFim)) {
            where.append("AND a.horarioAgendamento <= :horarioFim ");
            params.put("horarioFim", horarioFim);
        }

        if (BasicFunctions.isNotNull(pessoaId)) {
            where.append("AND a.pessoaId = :pessoaId ");
            params.put("pessoaId", pessoaId);
        }

        if (BasicFunctions.isNotNull(nomePessoa) && !nomePessoa.isBlank()) {
            where.append("""
                    AND to_tsvector('simple', p.nome)
                        @@ plainto_tsquery('simple', :nomePessoa)
                    """);
            params.put("nomePessoa", nomePessoa.trim());
        }

        if (BasicFunctions.isNotNull(profissionalId)) {
            where.append("AND a.profissionalId = :profissionalId ");
            params.put("profissionalId", profissionalId);
        }

        if (BasicFunctions.isNotNull(nomeProfissional) && !nomeProfissional.isBlank()) {
            where.append("""
                    AND to_tsvector('portuguese', u.nome)
                        @@ plainto_tsquery('portuguese', :nomeProfissional)
                    """);
            params.put("nomeProfissional", nomeProfissional.trim());
        }

        if (BasicFunctions.isNotNull(organizacaoId)) {
            where.append("AND a.organizacaoId = :organizacaoId ");
            params.put("organizacaoId", organizacaoId);
        }

        sql.append(join).append(where).append(orderBy).append(limit);
        count.append(join).append(where);
        return new QueryFilter(params, sql, count, view);
    }

    public static QueryFilter updateField(List<Long> ids, Boolean ativo) {

        return StringFunctions.updateField(table, "ativo", ativo, ids);
    }
}
