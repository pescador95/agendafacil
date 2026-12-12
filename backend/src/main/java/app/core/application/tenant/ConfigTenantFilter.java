package app.core.application.tenant;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.ext.Provider;

@Provider
@ConfigTenant
@Priority(Priorities.AUTHENTICATION)
public class ConfigTenantFilter implements ContainerRequestFilter {

    private static final String TENANT_HEADER = "X-Tenant";
    private static final String DEFAULT_TENANT = "config";

    @Override
    public void filter(ContainerRequestContext requestContext) {

        String tenant = requestContext.getHeaderString(TENANT_HEADER);

        if (tenant == null || tenant.isBlank()) {
            requestContext.getHeaders().putSingle(
                    TENANT_HEADER,
                    DEFAULT_TENANT
            );
        }
    }
}