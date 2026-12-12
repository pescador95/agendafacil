package app.api.agendaFacil.business.endereco.filter;

import app.core.application.QueryFilter;
import app.core.helpers.utils.BasicFunctions;
import app.core.helpers.utils.StringFunctions;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EnderecoFilters {

    private static final String table = "endereco";
    private static final String alias = "e";

    public static QueryFilter makeEnderecoQueryStringByFilters(String cep, String logradouro, Long numero, String complemento, String cidade, String estado, String sortQuery, Integer pageIndex, Integer pageSize, Boolean ativo, String strgOrder) {

        StringBuilder sql, count, join, where, groupBy, orderBy, limit;

        sql = StringFunctions.select(table, alias);
        count = StringFunctions.count(table, alias, strgOrder);
        join = StringFunctions.join();
        where = StringFunctions.where(alias, ativo);
        groupBy = StringFunctions.groupBy(alias, strgOrder);
        orderBy = StringFunctions.orderBy(alias, strgOrder, sortQuery);
        limit = StringFunctions.paginate(pageSize, pageIndex);

        Map<String, Object> params = new HashMap<>();

        if (BasicFunctions.isNotNull(cep) && !cep.isBlank()) {
            where.append("AND to_tsvector('portuguese', e.cep) @@ plainto_tsquery('portuguese', :cep) ");
            params.put("cep", cep.trim());
        }

        if (BasicFunctions.isNotNull(logradouro) && !logradouro.isBlank()) {
            where.append("AND to_tsvector('portuguese', e.logradouro) @@ plainto_tsquery('portuguese', :logradouro) ");
            params.put("logradouro", logradouro.trim());
        }

        if (BasicFunctions.isNotNull(complemento) && !complemento.isBlank()) {
            where.append("AND to_tsvector('portuguese', e.complemento) @@ plainto_tsquery('portuguese', :complemento) ");
            params.put("complemento", complemento.trim());
        }

        if (BasicFunctions.isNotNull(cidade) && !cidade.isBlank()) {
            where.append("AND to_tsvector('portuguese', e.cidade) @@ plainto_tsquery('portuguese', :cidade) ");
            params.put("cidade", cidade.trim());
        }

        if (BasicFunctions.isNotNull(estado) && !estado.isBlank()) {
            where.append("AND to_tsvector('portuguese', e.estado) @@ plainto_tsquery('portuguese', :estado) ");
            params.put("estado", estado.trim());
        }

        if (BasicFunctions.isNotNull(numero)) {
            where.append("AND e.numero = :numero ");
            params.put("numero", numero);
        }

        sql.append(join).append(where).append(groupBy).append(orderBy).append(limit);
        count.append(join).append(where);

        return new QueryFilter(params, sql, count);
    }

    public static QueryFilter updateField(List<Long> ids, Boolean ativo) {

        return StringFunctions.updateField(table, "ativo", ativo, ids);
    }
}
