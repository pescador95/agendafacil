package app.api.agendaFacil.business.organizacao.filter;

import app.core.application.QueryFilter;
import app.core.helpers.utils.BasicFunctions;
import app.core.helpers.utils.StringFunctions;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrganizacaoFilters {

    private static final String table = "organizacao";
    private static final String alias = "o";

    public static QueryFilter makeOrganizacaoQueryStringByFilters(String nome, String cnpj, String telefone, String celular, String email, String sortQuery, Integer pageIndex, Integer pageSize, Boolean ativo, String strgOrder, String view) {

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
                sql = new StringBuilder("SELECT o.id as VALUE, o.nome AS TITLE, tz.timezoneoffset from organizacao o ");
                join.append("JOIN config.timezone tz on tz.id = o.timezoneid ");
                break;
            default:
                sql = StringFunctions.select(table, alias);
        }

        if (BasicFunctions.isNotNull(nome) && !nome.isBlank()) {
            where.append("AND to_tsvector('portuguese', o.nome) @@ plainto_tsquery('portuguese', :nome) ");
            params.put("nome", nome.trim());
        }

        if (BasicFunctions.isNotNull(cnpj) && !cnpj.isBlank()) {
            where.append("AND to_tsvector('portuguese', o.cnpj) @@ plainto_tsquery('portuguese', :cnpj) ");
            params.put("cnpj", cnpj.trim());
        }

        if (BasicFunctions.isNotNull(telefone) && !telefone.isBlank()) {
            where.append("AND to_tsvector('portuguese', o.telefone) @@ plainto_tsquery('portuguese', :telefone) ");
            params.put("telefone", telefone.trim());
        }

        if (BasicFunctions.isNotNull(celular) && !celular.isBlank()) {
            where.append("AND to_tsvector('portuguese', o.celular) @@ plainto_tsquery('portuguese', :celular) ");
            params.put("celular", celular.trim());
        }

        if (BasicFunctions.isNotNull(email) && !email.isBlank()) {
            where.append("AND to_tsvector('portuguese', o.email) @@ plainto_tsquery('portuguese', :email) ");
            params.put("email", email.trim());
        }

        sql.append(join).append(where).append(orderBy).append(limit);
        count.append(join).append(where);

        return new QueryFilter(params, sql, count, view);
    }

    public static QueryFilter updateField(List<Long> ids, Boolean ativo) {

        return StringFunctions.updateField(table, "ativo", ativo, ids);
    }
}
