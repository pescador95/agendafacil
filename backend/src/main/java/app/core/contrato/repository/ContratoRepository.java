package app.core.contrato.repository;

import app.core.application.QueryFilter;
import app.core.application.persistence.PersistenceRepository;
import app.core.contrato.DTO.TenantDTO;
import app.core.contrato.entity.Contrato;
import app.core.helpers.utils.Contexto;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.FlushModeType;
import jakarta.persistence.NoResultException;
import jakarta.persistence.Query;

import java.util.List;


@ApplicationScoped
public class ContratoRepository extends PersistenceRepository<Contrato> {

    @Inject
    EntityManager entityManager;

    public ContratoRepository() {
        super();
    }

    public static Contrato findByOrganizacao(String tenant) {
        return Contrato.find("tenant = ?1", tenant).firstResult();
    }

    public static Contrato findByTenant(String tenant) {
        return Contrato.find("tenant = ?1 and ativo = ?2", tenant, Boolean.TRUE).firstResult();
    }

    public static Contrato findById(Long id) {
        return Contrato.findById(id);
    }

    public static PanacheQuery<Contrato> find(String query) {
        return Contrato.find(query);
    }

    public static List<Contrato> listByIds(List<Long> pListIdContrato, Boolean ativo) {
        return Contrato.list("id in ?1 and ativo = ?2", pListIdContrato, ativo);
    }

    public List<Contrato> list(QueryFilter queryFilter) {
        return listByQueryFilter(queryFilter, Contrato.class);
    }

    public Integer count(QueryFilter queryFilter) {
        return countByQueryFilter(queryFilter);
    }

    public Integer update(QueryFilter queryFilter) {
        return updateByQueryFilter(queryFilter);
    }


    public List<TenantDTO> tenantsAtivos() {
        try {
            Query query = entityManager.createNativeQuery(
                            "select c.tenant, c.ativo, c.application from config.contrato c where c.dataterminocontrato >= :dataAgendamento OR c.dataterminocontrato is NULL",
                            TenantDTO.class)
                    .setFlushMode(FlushModeType.COMMIT);
            query.setParameter("dataAgendamento", Contexto.dataContexto());
            return (List<TenantDTO>) query.getResultList();

        } catch (NoResultException e) {
            return null;
        }
    }
}
