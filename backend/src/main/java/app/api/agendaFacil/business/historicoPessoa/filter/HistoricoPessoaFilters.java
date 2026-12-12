package app.api.agendaFacil.business.historicoPessoa.filter;

import app.core.application.QueryFilter;
import app.core.helpers.utils.BasicFunctions;
import app.core.helpers.utils.StringFunctions;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HistoricoPessoaFilters {

    private static final String table = "historicopessoa";
    private static final String alias = "h";

    public static QueryFilter makeHistoricoPessoaQueryStringByFilters(Long id, String queixaPrincipal, String medicamentos, String diagnosticoClinico, String comorbidades, String ocupacao, String responsavelContato, String nomePessoa, String sortQuery, Integer pageIndex, Integer pageSize, Boolean ativo, String strgOrder) {

        StringBuilder sql, count, join, where, groupBy, orderBy, limit;

        sql = StringFunctions.select(table, alias);
        count = StringFunctions.count(table, alias, strgOrder);
        join = StringFunctions.join();
        where = StringFunctions.where(alias, ativo);
        groupBy = StringFunctions.groupBy(alias, strgOrder);
        orderBy = StringFunctions.orderBy(alias, strgOrder, sortQuery);
        limit = StringFunctions.paginate(pageSize, pageIndex);

        Map<String, Object> params = new HashMap<>();

        if (BasicFunctions.isNotNull(id)) {
            where.append("AND h.id = :id ");
            params.put("id", id);
        }

        if (BasicFunctions.isNotNull(queixaPrincipal) && !queixaPrincipal.isBlank()) {
            where.append("AND to_tsvector('portuguese', h.queixaPrincipal) @@ plainto_tsquery('portuguese', :queixaPrincipal) ");
            params.put("queixaPrincipal", queixaPrincipal.trim());
        }

        if (BasicFunctions.isNotNull(medicamentos) && !medicamentos.isBlank()) {
            where.append("AND to_tsvector('portuguese', h.medicamentos) @@ plainto_tsquery('portuguese', :medicamentos) ");
            params.put("medicamentos", medicamentos.trim());
        }

        if (BasicFunctions.isNotNull(comorbidades) && !comorbidades.isBlank()) {
            where.append("AND to_tsvector('portuguese', h.comorbidades) @@ plainto_tsquery('portuguese', :comorbidades) ");
            params.put("comorbidades", comorbidades.trim());
        }

        if (BasicFunctions.isNotNull(diagnosticoClinico) && !diagnosticoClinico.isBlank()) {
            where.append("AND to_tsvector('portuguese', h.diagnosticoClinico) @@ plainto_tsquery('portuguese', :diagnosticoClinico) ");
            params.put("diagnosticoClinico", diagnosticoClinico.trim());
        }

        if (BasicFunctions.isNotNull(ocupacao) && !ocupacao.isBlank()) {
            where.append("AND to_tsvector('portuguese', h.ocupacao) @@ plainto_tsquery('portuguese', :ocupacao) ");
            params.put("ocupacao", ocupacao.trim());
        }

        if (BasicFunctions.isNotNull(responsavelContato) && !responsavelContato.isBlank()) {
            where.append("AND to_tsvector('portuguese', h.responsavelContato) @@ plainto_tsquery('portuguese', :responsavelContato) ");
            params.put("responsavelContato", responsavelContato.trim());
        }

        if (BasicFunctions.isNotNull(nomePessoa) && !nomePessoa.isBlank()) {
            where.append("AND to_tsvector('portuguese', h.nomePessoa) @@ plainto_tsquery('portuguese', :nomePessoa) ");
            params.put("nomePessoa", nomePessoa.trim());
        }

        sql.append(join).append(where).append(groupBy).append(orderBy).append(limit);
        count.append(join).append(where);

        return new QueryFilter(params, sql, count);
    }

    public static QueryFilter updateField(List<Long> ids, Boolean ativo) {

        return StringFunctions.updateField(table, "ativo", ativo, ids);
    }
}
