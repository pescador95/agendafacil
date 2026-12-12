package app.core.auth.service;

import app.core.application.DTO.Responses;
import app.core.auth.JwtClaim;
import app.core.auth.entity.Auth;
import app.core.auth.manager.AuthManager;
import app.core.database.redis.RedisService;
import app.core.helpers.utils.AuthToken;
import app.core.helpers.utils.BasicFunctions;
import io.smallrye.jwt.auth.principal.JWTParser;
import io.smallrye.jwt.auth.principal.ParseException;
import io.vertx.core.http.HttpServerRequest;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;

import java.util.Set;

import static app.core.helpers.utils.AuthToken.generateUUID;

@RequestScoped
public class AuthService extends AuthManager {


    public AuthService() {
        super();
    }

    @Inject
    public AuthService(AuthToken token, RedisService redisClient, JWTParser parser, HttpServerRequest request) {
        super(token, redisClient, parser, request);
    }

    public Response login(Responses data) throws ParseException {

        responses = new Responses();

        if (data.getOk()) {

            Auth dataRequest = (Auth) data.getData();

            Auth auth = createAuth(dataRequest.getUserId(), dataRequest.getOrganizacaoDefault(), dataRequest.getZoneId(), dataRequest.getTimeZoneOffset(), dataRequest.getLogin(), dataRequest.getPrivilegios(), dataRequest.getTenant(), dataRequest.getUserUUID(), dataRequest.getAdmin(), dataRequest.getApplication(), dataRequest.getUserUUID());

            responses = new Responses(200, auth, data.getMessages());
            return Response.ok(responses).status(responses.getStatus()).build();
        }
        return Response.ok(data.getMessages()).status(data.getStatus()).build();
    }

    public Response refreshToken(Responses data) throws ParseException {

        responses = new Responses();

        if (data.getOk()) {

            Auth dataRequest = (Auth) data.getData();

            Auth auth = createAuth(dataRequest.getUserId(), dataRequest.getOrganizacaoDefault(), dataRequest.getZoneId(), dataRequest.getTimeZoneOffset(), dataRequest.getLogin(), dataRequest.getPrivilegios(), dataRequest.getTenant(), dataRequest.getUserUUID(), dataRequest.getAdmin(), dataRequest.getApplication(), dataRequest.getUserUUID());

            responses = new Responses(200, auth, data.getMessages());
            return Response.ok(responses).status(responses.getStatus()).build();
        }
        return Response.ok(data).status(data.getStatus()).build();
    }


    public Auth createAuth(Long usuarioId, Long organizacaoId, String zoneId, String timeOffset, String login, Set<String> privilegios, String tenant, String userAgent, Boolean admin, String application, String userUUID) throws ParseException {

        if (BasicFunctions.isNull(userUUID)) {
            userUUID = generateUUID();
        }

        String accessToken = token.generateAccessToken(usuarioId, organizacaoId, zoneId, login, privilegios, tenant, userAgent, userUUID, admin, application);
        String refreshToken = token.generateRefreshToken(usuarioId, organizacaoId, zoneId, login, privilegios, tenant, userUUID, admin, application);

        Long ACTOKEN = parser.parse(accessToken).getClaim(JwtClaim.EXP.key());
        Long RFTOKEN = parser.parse(refreshToken).getClaim(JwtClaim.EXP.key());

        return new Auth(login, organizacaoId, accessToken, refreshToken, timeOffset, ACTOKEN, RFTOKEN, userUUID, admin);
    }
}