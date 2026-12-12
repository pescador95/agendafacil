package app.core.application;

import app.core.application.tenant.ConfigTenant;
import app.core.contrato.DTO.TenantDTO;
import app.core.contrato.repository.ContratoRepository;
import app.core.database.redis.RedisService;
import app.core.helpers.utils.Contexto;
import app.core.helpers.utils.HttpService;
import com.fasterxml.jackson.core.JsonProcessingException;
import io.quarkus.runtime.Startup;
import io.quarkus.runtime.StartupEvent;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import org.jboss.logging.Logger;

import java.util.List;

import static app.core.helpers.utils.Info.quarkusBaseURL;

@Startup
@ApplicationScoped
public class ApplicationRedisInitializer {

    public static final String PATH = "/agendafacil/admin/config/redis";
    private static final Logger LOG = Logger.getLogger(ApplicationRedisInitializer.class);
    @Inject
    HTTPApplicationRedisInitializer HTTPApplicationRedisInitializer;

    public void onStart(@Observes StartupEvent ev) {
        try {
            HTTPApplicationRedisInitializer.execute();
        } catch (Exception e) {
            LOG.error("Erro ao inicializar dados no Redis", e);
        }
    }

    @Scheduled(cron = "{counter.cron.expression10h}")
    public void run() throws JsonProcessingException {

        HttpService httpService = new HttpService();

        String url = quarkusBaseURL() + PATH + "/execute";

        httpService.post(url, "config");
    }
}

@ApplicationScoped
@ConfigTenant
@Path(ApplicationRedisInitializer.PATH)
class HTTPApplicationRedisInitializer {

    private static final Logger LOG = Logger.getLogger(HTTPApplicationRedisInitializer.class);

    @Inject
    ContratoRepository contratoRepository;

    @Inject
    RedisService redisService;

    @Path("/execute")
    @POST
    @Transactional
    public void execute() throws JsonProcessingException {
        List<TenantDTO> tenants = contratoRepository.tenantsAtivos();
        if (tenants == null || tenants.isEmpty()) {
            LOG.warn("Nenhum tenant ativo encontrado para carregar no Redis.");
            return;
        }

        tenants.forEach(tenant -> {
            try {
                redisService.setTenantOnRedis(tenant);
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        });

        redisService.setApplicationConfig(Contexto.CONFIG_APPLICATION_KEY);
    }
}