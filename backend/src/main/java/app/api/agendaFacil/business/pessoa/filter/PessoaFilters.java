package app.api.agendaFacil.business.pessoa.filter;

import app.core.application.QueryFilter;
import app.core.helpers.utils.BasicFunctions;
import app.core.helpers.utils.StringFunctions;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PessoaFilters {

    private static final String table = "pessoa";
    private static final String alias = "p";

    public static QueryFilter makePessoaQueryStringByFilters(Long id, String nome, Long generoId, LocalDate dataNascimento, String telefone, String celular, String email, String cpf, Long telegramId, Long whatsappId, String sortQuery, Integer pageIndex, Integer pageSize, Boolean ativo, String strgOrder, String view) {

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
                sql = new StringBuilder("SELECT p.id as VALUE, p.nome AS TITLE from pessoa p ");
                break;
            default:
                sql = StringFunctions.select(table, alias);
        }

        if (BasicFunctions.isNotNull(nome) && !nome.isBlank()) {
            where.append("AND ts_vector('portuguese', p.nome) @@ plainto_tsquery('portuguese', :nome) ");
            params.put("nome", nome.trim());
        }

        if (BasicFunctions.isNotNull(telefone) && !telefone.isBlank()) {
            where.append("AND ts_vector('portuguese', p.telefone) @@ plainto_tsquery('portuguese', :telefone) ");
            params.put("telefone", telefone.trim());
        }

        if (BasicFunctions.isNotNull(celular) && !celular.isBlank()) {
            where.append("AND ts_vector('portuguese', p.celular) @@ plainto_tsquery('portuguese', :celular) ");
            params.put("celular", celular.trim());
        }

        if (BasicFunctions.isNotNull(email) && !email.isBlank()) {
            where.append("AND ts_vector('portuguese', p.email) @@ plainto_tsquery('portuguese', :email) ");
            params.put("email", email.trim());
        }

        if (BasicFunctions.isNotNull(cpf) && !cpf.isBlank()) {
            where.append("AND ts_vector('portuguese', p.cpf) @@ plainto_tsquery('portuguese', :cpf) ");
            params.put("cpf", cpf.trim());
        }

        if (BasicFunctions.isNotNull(id)) {
            where.append("AND p.id = :id ");
            params.put("id", id);
        }

        if (BasicFunctions.isNotNull(generoId)) {
            where.append("AND p.generoId = :generoId ");
            params.put("generoId", generoId);
        }

        if (BasicFunctions.isNotNull(dataNascimento)) {
            where.append("AND p.dataNascimento = :dataNascimento ");
            params.put("dataNascimento", dataNascimento);
        }

        if (BasicFunctions.isNotNull(telegramId)) {
            where.append("AND p.telegramId = :telegramId ");
            params.put("telegramId", telegramId);
        }

        if (BasicFunctions.isNotNull(whatsappId)) {
            where.append("AND p.whatsappId = :whatsappId ");
            params.put("whatsappId", whatsappId);
        }

        sql.append(join).append(where).append(orderBy).append(limit);
        count.append(join).append(where);

        return new QueryFilter(params, sql, count, view);
    }

    public static QueryFilter updateField(List<Long> ids, Boolean ativo) {

        return StringFunctions.updateField(table, "ativo", ativo, ids);
    }
}
