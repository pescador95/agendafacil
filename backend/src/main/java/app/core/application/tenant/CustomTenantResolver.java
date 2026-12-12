package app.core.application.tenant;

import app.core.application.ApplicationRedisInitializer;
import app.core.contrato.DTO.TenantDTO;
import app.core.helpers.utils.BasicFunctions;
import app.core.helpers.utils.BusinessExceptions;
import app.core.helpers.utils.Contexto;
import app.core.helpers.utils.TokenExtractor;
import com.fasterxml.jackson.core.JsonProcessingException;
import io.quarkus.hibernate.orm.PersistenceUnitExtension;
import io.quarkus.hibernate.orm.runtime.tenant.TenantResolver;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.UriInfo;
import org.jboss.logging.Logger;

@RequestScoped
@PersistenceUnitExtension
public class CustomTenantResolver implements TenantResolver {

    public static final String TENANT_HEADER = "X-Tenant";
    private static final Logger LOGGER = Logger.getLogger(CustomTenantResolver.class);
    @Context
    HttpHeaders headers;

    @Inject
    Contexto contexto;

    @Inject
    TokenExtractor tokenExtractor;

    @Inject
    UriInfo uriInfo;

    @Override
    public String getDefaultTenantId() {
        return "config";
    }

    @Override
    public String resolveTenantId() {
        try {

            if (isRedisInitializationRequest()) {
                return getDefaultTenantId();
            }

            if (headers == null) {
                throw new BusinessExceptions.UnauthorizedException(
                        "Requisição inválida.");
            }

            String tenant = headers.getHeaderString(TENANT_HEADER);
            if (BasicFunctions.isNotNull(tenant) && !tenant.contentEquals(getDefaultTenantId())) {

                TenantDTO tenantDTO = contexto.getTenantConfig(Contexto.getTenantKey(tenant));

                if (BasicFunctions.isNotNull(tenantDTO)) {

                    validaTenant(tenant, tenantDTO);

                    validaSessaoAutenticada(tenant);

                    if (tenantDTO.getAtivo()) {
                        return tenantDTO.getTenant();
                    }
                }
            }

            if (getDefaultTenantId().equals(tenant)) {
                return getDefaultTenantId();
            }
        } catch (IllegalStateException e) {
            LOGGER.warn(e);
        } catch (JsonProcessingException e) {
            LOGGER.error(e);
            throw new RuntimeException(e);
        }

        throw new BusinessExceptions.UnauthorizedException(
                "Não foi localizado vigência para o contrato da Organização informada. Por favor, entre em contato com o Suporte.");
    }

    private boolean isRedisInitializationRequest() {
        return StackWalker.getInstance()
                .walk(frames -> frames.anyMatch(frame -> frame.getClassName().equals(
                        ApplicationRedisInitializer.class.getName())
                        && frame.getMethodName().equals("onStart")));
    }

    private void validaSessaoAutenticada(String tenant) {
        String token = getTokenString();

        if (BasicFunctions.isNotNull(token)) {
            String tenantFromToken = tokenExtractor.getTenant();
            String userSessionUUID = tokenExtractor.getUserSessionUUID();
            String userSessionUUIDRedis = contexto.getUserSessionKeyByToken(token);
            if (!tenant.equals(tenantFromToken) || BasicFunctions.isNull(userSessionUUID)
                    || BasicFunctions.isNotNull(userSessionUUID) && !userSessionUUID.equals(userSessionUUIDRedis)) {
                throw new BusinessExceptions.ForbiddenException("Acesso não autorizado.");
            }
        }
    }

    private void validaTenant(String tenant, TenantDTO tenantDTO) {
        if (!tenant.equals(tenantDTO.getTenant())) {
            throw new BusinessExceptions.ForbiddenException("Acesso não autorizado.");
        }
    }

    private String getTokenString() {
        if (headers != null) {
            String authorizationHeader = headers.getHeaderString(HttpHeaders.AUTHORIZATION);
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                return authorizationHeader.substring(7);
            }
        }
        return null;
    }
}