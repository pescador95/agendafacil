package app.core.application.config.repository;

import app.core.application.config.entity.ApplicationConfig;
import app.core.application.persistence.PersistenceRepository;
import app.core.contrato.entity.Contrato;
import app.core.helpers.utils.Contexto;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class ApplicationConfigRepository extends PersistenceRepository<ApplicationConfig> {

    public ApplicationConfigRepository() {
        super();
    }

    public static ApplicationConfig findById(Long id) {
        return ApplicationConfig.findById(id);
    }

    public static PanacheQuery<ApplicationConfig> find(String query) {
        return Contrato.find(query);
    }

    public static ApplicationConfig findByProfile() {
        try {
            return ApplicationConfig.find("profile = ?1", Contexto.getProfile()).firstResult();
        } catch (Exception e) {
            return null;
        }
    }

    public static List<ApplicationConfig> listAll() {
        return ApplicationConfig.listAll();
    }
}
