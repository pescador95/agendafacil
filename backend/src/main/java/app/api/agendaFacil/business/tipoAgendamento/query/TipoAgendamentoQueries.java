package app.api.agendaFacil.business.tipoAgendamento.query;


import app.api.agendaFacil.business.tipoAgendamento.DTO.TipoAgendamentoSelect;
import app.api.agendaFacil.business.tipoAgendamento.entity.TipoAgendamento;
import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.NonUniqueResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.transaction.Transactional;

import java.util.List;

@SuppressWarnings("unchecked")
@RequestScoped
@Transactional
public class TipoAgendamentoQueries {

    static final String queryFrom = " from tipoagendamento t join tipoagendamentoorganizacoes t2 on  t.id = t2.tipoagendamentoid join organizacao o on  o.id = t2.organizacaoid  join usuarioorganizacao uo on uo.organizacaoid = o.id join tipoagendamentousuarios t3 on  t3.profissionalid = uo.usuarioid join usuario u on u.id = uo.usuarioid where o.id in (:organizacaoId) and o.ativo = true  and u.ativo = true";
    @PersistenceContext
    EntityManager entityManager;

    public List<TipoAgendamento> listTipoAgendamentoByOrganizacoes(List<Long> organizacoes) {
        try {
            Query query = entityManager.createNativeQuery(
                    "select distinct t.* " + queryFrom,
                    TipoAgendamento.class);
            query.setParameter("organizacaoId", organizacoes);
            return (List<TipoAgendamento>) query.getResultList();

        } catch (NoResultException | NonUniqueResultException e) {
            return null;
        }
    }

    public List<TipoAgendamentoSelect> listTipoAgendamentoByOrganizacoesSelect(List<Long> organizacoes) {
        try {
            Query query = entityManager.createNativeQuery(
                    "select distinct t.id AS VALUE, t.tipoagendamento AS TITLE " + queryFrom,
                    TipoAgendamentoSelect.class);
            query.setParameter("organizacaoId", organizacoes);
            return (List<TipoAgendamentoSelect>) query.getResultList();

        } catch (NoResultException | NonUniqueResultException e) {
            return null;
        }
    }

}