package app.api.agendaFacil.management.rotina.filter;

import app.core.application.QueryFilter;
import app.core.helpers.utils.BasicFunctions;
import app.core.helpers.utils.StringFunctions;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RotinaFilters {

    private static final String table = "rotina";
    private static final String alias = "c";

    public static QueryFilter makeRotinaQueryStringByFilters(Long id, String nome, String icon, String path, String titulo, String sortQuery, Integer pageIndex, Integer pageSize, String strgOrder) {

        StringBuilder sql, count, join, where, groupBy, orderBy, limit;

        sql = StringFunctions.select(table, alias);
        count = StringFunctions.count(table, alias, strgOrder);
        join = StringFunctions.join();
        where = StringFunctions.where();
        groupBy = StringFunctions.groupBy(alias, strgOrder);
        orderBy = StringFunctions.orderBy(alias, strgOrder, sortQuery);
        limit = StringFunctions.paginate(pageSize, pageIndex);

        Map<String, Object> params = new HashMap<>();


        if (BasicFunctions.isNotNull(nome) && !nome.isBlank()) {
            where.append("AND ts_vector('portuguese', c.nome) @@ plainto_tsquery('portuguese', :nome) ");
            params.put("nome", nome.trim());
        }

        if (BasicFunctions.isNotNull(icon) && !icon.isBlank()) {
            where.append("AND ts_vector('portuguese', c.icon) @@ plainto_tsquery('portuguese', :icon) ");
            params.put("icon", icon.trim());
        }

        if (BasicFunctions.isNotNull(path) && !path.isBlank()) {
            where.append("AND ts_vector('portuguese', c.path) @@ plainto_tsquery('portuguese', :path) ");
            params.put("path", path.trim());
        }

        if (BasicFunctions.isNotNull(titulo) && !titulo.isBlank()) {
            where.append("AND ts_vector('portuguese', c.titulo) @@ plainto_tsquery('portuguese', :titulo) ");
            params.put("titulo", titulo.trim());
        }

        if (BasicFunctions.isNotNull(id)) {
            where.append("AND c.id = :id ");
            params.put("id", id);
        }

        sql.append(join).append(where).append(groupBy).append(orderBy).append(limit);
        count.append(join).append(where);

        return new QueryFilter(params, sql, count);
    }

    public static QueryFilter updateField(List<Long> ids, Boolean ativo) {

        return StringFunctions.updateField(table, "ativo", ativo, ids);
    }
}
