package app.core.helpers.utils;

import app.core.auth.JwtClaim;
import app.core.contrato.entity.TipoContrato;
import app.core.contrato.loader.ContratoLoader;
import app.core.database.redis.RedisService;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;

@RequestScoped
public class AuthToken {

    @Inject
    RedisService redisClient;

    @ConfigProperty(name = "mp.jwt.verify.issuer")
    String issuer;

    public static String generateUUID() {
        return UUID.randomUUID().toString();
    }

    public String getIssuer() {
        return issuer;
    }

    public String generateAccessToken(Long usuarioId, Long organizacaoId, String zoneId, String login, Set<String> privilegios, String tenant, String userAgent, String uuid, Boolean admin, String application) {

        Instant currentInstant = Instant.now();

        ZonedDateTime zonedDateTime = currentInstant.atZone(ZoneId.of(zoneId));

        Instant accessExpiresAt = zonedDateTime.plus(Duration.ofMinutes(10)).toInstant();

        int accessSeconds = (int) Duration.between(Instant.now(), accessExpiresAt).getSeconds();

        String accessToken = Jwt.issuer(this.getIssuer())
                .upn(login)
                .groups(privilegios)
                .claim(JwtClaim.USERSESSION_UUID.key(), uuid)
                .claim(JwtClaim.TIMEZONE_ID.key(), zoneId)
                .claim(JwtClaim.USER_AUTH_ID.key(), usuarioId)
                .claim(JwtClaim.ORGANIZACAO_CONTEXTO.key(), organizacaoId)
                .claim(JwtClaim.TENANT.key(), tenant)
                .claim(JwtClaim.APPLICATION.key(), application)
                .claim(JwtClaim.ADMIN.key(), admin)
                .expiresAt(accessExpiresAt)
                .sign();

        String expiration = Integer.toString(accessSeconds);

        TipoContrato tipoContrato = ContratoLoader.getTipoContratoByUsuarioOrganizacaoDefault(tenant);

        if (BasicFunctions.isNotEmpty(tipoContrato)) {
            redisClient.setKeyAndCount(login, organizacaoId, expiration, accessToken, uuid, admin, application, tenant);
        }

        return accessToken;
    }

    public String generateRefreshToken(Long usuarioId, Long organizacaoId, String zoneId, String login, Set<String> privilegios, String tenant, String uuid, Boolean admin, String application) {

        Instant currentInstant = Instant.now();

        ZonedDateTime zonedDateTime = currentInstant.atZone(ZoneId.of(zoneId));

        Instant refreshExpiresAt = zonedDateTime.plus(Duration.ofHours(12)).toInstant();


        return Jwt.issuer(this.getIssuer())
                .upn(login)
                .groups(privilegios)
                .claim(JwtClaim.USERSESSION_UUID.key(), uuid)
                .claim(JwtClaim.TIMEZONE_ID.key(), zoneId)
                .claim(JwtClaim.USER_AUTH_ID.key(), usuarioId)
                .claim(JwtClaim.ORGANIZACAO_CONTEXTO.key(), organizacaoId)
                .claim(JwtClaim.TENANT.key(), tenant)
                .claim(JwtClaim.APPLICATION.key(), application)
                .claim(JwtClaim.ADMIN.key(), admin)
                .expiresAt(refreshExpiresAt)
                .sign();
    }
}
