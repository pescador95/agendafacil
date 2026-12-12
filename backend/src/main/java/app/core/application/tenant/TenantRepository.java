package app.core.application.tenant;

import app.core.application.persistence.PersistenceRepository;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class TenantRepository extends PersistenceRepository<Tenant> {

    final EntityManager em;

    public TenantRepository(EntityManager em) {
        super();
        this.em = em;
    }

    public static PanacheQuery<Tenant> find(String query) {
        return Tenant.find(query);
    }

    public static Tenant findById(Long id) {
        return Tenant.findById(id);
    }

    public static Tenant findByTenant(String tenant) {
        return Tenant.find("tenant = ?1", tenant).firstResult();
    }

    public static List<Tenant> listAll() {
        return Tenant.listAll();
    }

    @Transactional
    public void insertTenantFromContrato() {

        String sql = "INSERT INTO config.tenant (tenant, contratoid) " +
                "SELECT tenant, id FROM config.contrato co " +
                "WHERE co.id NOT IN (SELECT contratoid FROM config.tenant t WHERE contratoid = co.id and ativo = true)";

        em.createNativeQuery(sql).executeUpdate();
    }
}
