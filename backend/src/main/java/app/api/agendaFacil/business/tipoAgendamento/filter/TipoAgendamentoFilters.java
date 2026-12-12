package app.api.agendaFacil.business.tipoAgendamento.filter;

import app.api.agendaFacil.business.tipoAgendamento.entity.TipoAgendamento;
import app.core.application.QueryFilter;
import app.core.helpers.utils.BasicFunctions;
import app.core.helpers.utils.StringFunctions;
import io.quarkus.panache.common.Parameters;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TipoAgendamentoFilters {

    private static final String table = "tipoagendamento";
    private static final String alias = "t";

    public static QueryFilter makeTipoAgendamentoQueryStringByFilters(Long id, String tipoAgendamento, List<Long> organizacaoId, String sortQuery, String strgOrder, Integer pageIndex, Integer pageSize, String view) {

        StringBuilder sql, count, join, where, groupBy, orderBy, limit;


        count = StringFunctions.count(table, alias, strgOrder);
        join = StringFunctions.join();
        where = StringFunctions.where();
        groupBy = StringFunctions.groupBy(alias, strgOrder);
        orderBy = StringFunctions.orderBy(alias, strgOrder, sortQuery);
        limit = StringFunctions.paginate(pageSize, pageIndex);

        Map<String, Object> params = new HashMap<>();

        switch (view) {
            case "select":
                sql = new StringBuilder("SELECT t.id as VALUE, T.tipoAgendamento AS TITLE from tipoagendamento t ");
                break;
            default:
                sql = StringFunctions.select(table, alias);
        }

        if (BasicFunctions.isNotNull(id)) {
            where.append("AND t.id = :id ");
            params.put("id", id);
        }

        if (BasicFunctions.isNotNull(tipoAgendamento)) {
            where.append("AND ts_vector('portuguese', t.tipoAgendamento) @@ plainto_tsquery('portuguese', :tipoAgendamento) ");
            params.put("tipoAgendamento", tipoAgendamento.trim());
        }

        if (BasicFunctions.isNotEmpty(organizacaoId)) {
            join.append("JOIN tipoagendamentoorganizacoes tao ON tao.tipoagendamentoid = t.id ");
            where.append("AND tao.organizacaoid in (:organizacaoId) ");
            params.put("organizacaoId", organizacaoId);
        }

        sql.append(join).append(where).append(orderBy).append(limit);
        count.append(join).append(where);

        return new QueryFilter(params, sql, count, view);
    }


    public static List<TipoAgendamento> findByOrganizacaoIdAndQueryString(List<Long> organizacaoId, String queryString) {
        String fullQuery = "organizacaoId in :orgId";
        fullQuery += " " + queryString;
        return TipoAgendamento.find(fullQuery, Parameters.with("orgId", organizacaoId)).list();
    }

    public static QueryFilter updateField(List<Long> ids, Boolean ativo) {

        return StringFunctions.updateField(table, "ativo", ativo, ids);
    }
}
