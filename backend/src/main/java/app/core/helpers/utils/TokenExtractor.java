package app.core.helpers.utils;

import app.core.auth.JwtClaim;
import io.smallrye.jwt.auth.principal.JWTParser;
import io.smallrye.jwt.auth.principal.ParseException;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.json.JsonNumber;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;

@RequestScoped
public class TokenExtractor {

    @Inject
    JWTParser parser;

    @Context
    HttpHeaders headers;

    public String extractToken() {
        String authHeader = headers.getHeaderString("Authorization");

        if (authHeader == null || !authHeader.startsWith(JwtClaim.BEARER.key())) {
            return null;
        }

        return authHeader.substring(JwtClaim.BEARER.key().length());
    }

    private Object getClaimObject(String claimName) {
        try {
            String token = extractToken();
            if (token == null) return null;
            return parser.parse(token).getClaim(claimName);
        } catch (ParseException e) {
            return null;
        }
    }

    public String getClaim(String claimName) {
        Object claim = getClaimObject(claimName);
        return claim != null ? claim.toString() : null;
    }

    public String getUserSessionUUID() {
        return getClaim(JwtClaim.USERSESSION_UUID.key());
    }

    public String getTimeZone() {
        return getClaim(JwtClaim.TIMEZONE_ID.key());
    }

    public Long getUserId() {
        return getLongClaim(JwtClaim.USER_AUTH_ID.key());
    }

    public String getUserLogin() {
        return getClaim(JwtClaim.UPN.key());
    }

    public String getTenant() {
        return getClaim(JwtClaim.TENANT.key());
    }

    public Long getOrganizacaoId() {
        return getLongClaim(JwtClaim.ORGANIZACAO_CONTEXTO.key());
    }

    public Long getBearer() {
        return getLongClaim(JwtClaim.BEARER.key());
    }

    public Boolean getUserAdmin() {
        return Boolean.valueOf(getClaim(JwtClaim.ADMIN.key()));
    }

    private Long getLongClaim(String claimName) {
        Object claim = getClaimObject(claimName);
        if (claim instanceof JsonNumber) {
            return ((JsonNumber) claim).longValue();
        }
        if (claim instanceof Number) {
            return ((Number) claim).longValue();
        }
        return null;
    }
}
