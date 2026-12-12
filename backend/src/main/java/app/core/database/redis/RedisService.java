package app.core.database.redis;

import app.core.application.DTO.Responses;
import app.core.application.config.entity.ApplicationConfig;
import app.core.application.config.repository.ApplicationConfigRepository;
import app.core.contrato.DTO.TenantDTO;
import app.core.contrato.entity.Contrato;
import app.core.contrato.entity.TipoContrato;
import app.core.contrato.loader.ContratoLoader;
import app.core.helpers.trace.exception.LogLevel;
import app.core.helpers.utils.BasicFunctions;
import app.core.helpers.utils.Contexto;
import app.core.helpers.utils.Info;
import app.core.helpers.utils.TokenExtractor;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.smallrye.mutiny.Uni;
import io.vertx.mutiny.redis.client.RedisAPI;
import io.vertx.mutiny.redis.client.Response;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static app.core.helpers.utils.BasicFunctions.log;

@LogLevel(logError = true)
@RequestScoped
public class RedisService extends RedisManager {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Inject
    TokenExtractor tokenExtractor;

    @Inject
    ApplicationConfigRepository applicationConfigRepository;

    public RedisService() {
        super();
    }

    @Inject
    public RedisService(TokenExtractor context, RedisAPI redisAPI) {
        super(context, redisAPI);
    }

    public String makeSessionKeyPattern(String login, Long organizacaoId, String uuid, String application,
            Boolean admin, Boolean wildcard, String tenant) {
        return getPattern(login, organizacaoId, application, uuid, admin, wildcard, tenant);
    }

    public String getPattern(String login, Long organizacaoId, String application, String userUUID, Boolean admin,
            Boolean wildcard, String tenant) {

        TipoContrato tipoContrato = ContratoLoader.getTipoContratoByUsuarioOrganizacaoDefault(tenant);

        if (BasicFunctions.isNotEmpty(tipoContrato)) {

            StringBuilder pattern = new StringBuilder("config:sessions:")
                    .append(application)
                    .append(":tenant:")
                    .append(tenant)
                    .append(":")
                    .append(tipoContrato.getTipoSessao())
                    .append("_admin_")
                    .append(admin);
            if (BasicFunctions.isNotNull(organizacaoId)) {
                pattern.append("_organizacaoId_")
                        .append(organizacaoId);
            }
            if (BasicFunctions.isNotNull(login)) {
                pattern.append("_user_")
                        .append(login);
            }
            if (BasicFunctions.isNotNull(userUUID)) {
                pattern.append("_uuid_")
                        .append(userUUID);
            }
            if (wildcard) {
                pattern.append("_*");
            }
            return pattern.toString();
        }
        return "";
    }

    public String getSessionDefaultPattern(String login, Long organizacaoId, String userUUID, Boolean withKey,
            String application, String tenant) {

        return getPattern(login, organizacaoId, application, userUUID, false, withKey, tenant);

    }

    private void logSessoesAtivas(String login, Long organizacaoId, TipoContrato tipoContrato, Boolean firstTime,
            Integer count, String userAgent, String application, String tenant) {

        String pattern = getSessionDefaultPattern(login, organizacaoId, userAgent, true, application, tenant);

        if (firstTime) {
            log("Número de sessões ativas: " + count + " para o usuário: " + login, getTraceMethods());

            if (BasicFunctions.isNotEmpty(tipoContrato)) {
                String patternName = tipoContrato.getTipoContrato() + " com o pattern " + pattern;
                log(patternName, getTraceMethods());
            }
        }
    }

    public Uni<Response> get(String key) {
        return redisAPI.get(key);
    }

    private void setex(String key, String seconds, String value) {
        redisAPI.setex(key, seconds, value).await().indefinitely();
    }

    public jakarta.ws.rs.core.Response del(String application) {

        responses = new Responses();

        String login = tokenExtractor.getUserLogin();

        String uuid = tokenExtractor.getUserSessionUUID();

        Boolean admin = tokenExtractor.getUserAdmin();

        String tenant = tokenExtractor.getTenant();

        validaUsuarioSessoa(login);

        if (BasicFunctions.isNotEmpty(login)) {

            String key = makeSessionKeyPattern(login, tokenExtractor.getOrganizacaoId(),
                    tokenExtractor.getUserSessionUUID(), application, admin, false, tenant);

            Boolean sessao = checkSession(key);

            if (sessao) {

                delByKey(key);

                countActiveSessionsForUserAndOrganization(login, tokenExtractor.getOrganizacaoId(), tenant, true, uuid,
                        admin, application);
                responses.setMessages("Sessão finalizada com sucesso!");
                responses.setStatus(200);
                log("Sessão do Usuário " + login + " finalizada com sucesso!", getTraceMethods());
            }
        }
        return jakarta.ws.rs.core.Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    public void delByKey(String key) {
        redisAPI.del(Collections.singletonList(key)).await().indefinitely();
    }

    public int countActiveSessionsForUserAndOrganization(String login, Long organizacaoId, String tenant,
            Boolean firstTime, String userUUID, Boolean admin, String application) {

        TipoContrato tipoContrato = ContratoLoader.getTipoContratoByUsuarioOrganizacaoDefault(tenant);

        String existingKey = makeSessionKeyPattern(login, organizacaoId, "*", application, admin, true, tenant);

        Uni<Integer> activeSessionsCount = redisAPI.keys(existingKey)
                .onItem().transform(Response::size);

        Integer count = activeSessionsCount.await().indefinitely();

        logSessoesAtivas(login, organizacaoId, tipoContrato, firstTime, count, userUUID, application, tenant);

        return count;
    }

    public int countActiveSessionsForUserAndOrganization(String key) {
        return redisAPI.keys(key)
                .onItem().transform(Response::size).await().indefinitely();
    }

    public void setKeyAndCount(String login, Long organizacaoId, String expiration, String accessToken, String uuid,
            Boolean admin, String application, String tenant) {

        setex(makeSessionKeyPattern(login, organizacaoId, uuid, application, admin, false, tenant), expiration,
                accessToken);

        countActiveSessionsForUserAndOrganization(login, organizacaoId, tenant, Boolean.FALSE, uuid, admin,
                application);

    }

    public jakarta.ws.rs.core.Response flushRedis(String application) {

        Responses responses = new Responses();

        String tenant = tokenExtractor.getTenant();

        String key = makeSessionKeyPattern(null, tokenExtractor.getOrganizacaoId(), null, application, false, false,
                tenant);

        delByKey(key);
        responses.setMessages("Sessões do Redis finalizadas com sucesso!");
        responses.setStatus(200);
        log("Redis database flushed!", getTraceMethods());
        return jakarta.ws.rs.core.Response.ok(responses).status(responses.getStatus()).build();
    }

    private void validaUsuarioSessoa(String login) {
        if (BasicFunctions.isEmpty(login)) {
            responses.setMessages("O usuário de contexto da sessão não pode ser encontrado!");
            responses.setStatus(404);
        }
    }

    private Boolean checkSession(String key) {

        if (countActiveSessionsForUserAndOrganization(key) >= 1) {
            return Boolean.TRUE;
        }
        responses.setMessages("O usuário de contexto não possui sessão ativa.");
        responses.setStatus(404);
        return Boolean.FALSE;
    }

    public ApplicationConfig getApplicationConfig(String key) throws JsonProcessingException {

        Response response = this.redisAPI.get(key).await().indefinitely();

        if (response != null) {
            return objectMapper.readValue(response.toString(), ApplicationConfig.class);
        }

        return setApplicationConfig(key);
    }

    public ApplicationConfig setApplicationConfig(String key) throws JsonProcessingException {

        ApplicationConfig applicationConfig = ApplicationConfigRepository.findByProfile();

        String json = objectMapper.writeValueAsString(applicationConfig);

        redisAPI.setex(key, Contexto.CONFIG_APPLICATION_KEY_TIME, json).await().indefinitely();

        return applicationConfig;
    }

    public void setApplicationConfigAutomatic(ApplicationConfig applicationConfig) throws JsonProcessingException {

        String json = objectMapper.writeValueAsString(applicationConfig);

        redisAPI.setex(Contexto.CONFIG_APPLICATION_KEY, Contexto.CONFIG_APPLICATION_KEY_TIME, json).await()
                .indefinitely();
    }

    public TenantDTO getTenantOnRedis(String key) throws JsonProcessingException {

        Response response = this.redisAPI.get(key).await().indefinitely();

        if (BasicFunctions.isNotNull(response)) {
            return objectMapper.readValue(response.toString(), TenantDTO.class);
        }

        return null;
    }

    public void setTenantOnRedis(Contrato contrato) throws JsonProcessingException {
        TenantDTO tenantDTO = new TenantDTO(contrato.getTenant(), contrato.getAtivo(), contrato.getApplication());

        setTenantOnRedis(tenantDTO);
    }

    public void setTenantOnRedis(TenantDTO tenantDTO) throws JsonProcessingException {

        String json = objectMapper.writeValueAsString(tenantDTO);

        redisAPI.setex(Contexto.getTenantKey(tenantDTO.getTenant()), Contexto.CONFIG_TENANTS_KEY_TIME, json).await()
                .indefinitely();
    }

    public List<String> getAllActiveTenantNames() {

        Response keysResponse = redisAPI.keys(Contexto.CONFIG_TENANTS_KEY + "*").await().indefinitely();

        if (keysResponse == null || keysResponse.size() == 0) {
            return List.of();
        }

        List<String> activeTenants = new ArrayList<>();

        for (Response r : keysResponse) {
            String key = r.toString();
            try {
                Response valueResponse = redisAPI.get(key).await().indefinitely();
                if (valueResponse != null) {
                    TenantDTO tenantDTO = objectMapper.readValue(valueResponse.toString(), TenantDTO.class);
                    if (Boolean.TRUE.equals(tenantDTO.getAtivo())
                            && tenantDTO.getApplication().equals(Info.getApplication())) {
                        activeTenants.add(tenantDTO.getTenant());
                    }
                }
            } catch (Exception e) {

            }
        }

        return activeTenants;
    }

    public List<TenantDTO> getAllTenants() {

        Response keysResponse = redisAPI.keys(Contexto.CONFIG_TENANTS_KEY + "*").await().indefinitely();

        if (keysResponse == null || keysResponse.size() == 0) {
            return List.of();
        }

        List<TenantDTO> activeTenants = new ArrayList<>();

        for (Response r : keysResponse) {
            String key = r.toString();
            try {
                Response valueResponse = redisAPI.get(key).await().indefinitely();
                if (valueResponse != null) {
                    TenantDTO tenantDTO = objectMapper.readValue(valueResponse.toString(), TenantDTO.class);
                    activeTenants.add(tenantDTO);
                }
            } catch (Exception e) {

            }
        }

        return activeTenants;
    }

    public List<String> getAllSessions(String application) {

        Response keysResponse = redisAPI.keys(Contexto.CONFIG_SESSIONS_KEY + application + "*").await().indefinitely();

        if (keysResponse == null || keysResponse.size() == 0) {
            return List.of();
        }

        List<String> result = new ArrayList<>();

        keysResponse.forEach(key -> {
            result.add(key.toString().replace(Contexto.CONFIG_SESSIONS_KEY, ""));
        });

        return result;
    }

    public String getSessionKeyByToken(String accessToken, String application) {

        String pattern = Contexto.CONFIG_SESSIONS_KEY + application + "*";

        Response keysResponse = redisAPI.keys(pattern)
                .await()
                .indefinitely();

        if (keysResponse == null || keysResponse.size() == 0) {
            return null;
        }

        for (Response keyResponse : keysResponse) {

            String key = keyResponse.toString();

            Response valueResponse = redisAPI.get(key)
                    .await()
                    .indefinitely();

            if (valueResponse != null && accessToken.equals(valueResponse.toString())) {
                return key;
            }
        }

        return null;
    }

    public String getApplicationFromSessionToken(String token) {

        String pattern = Contexto.CONFIG_SESSIONS_KEY + "*";

        Response keysResponse = redisAPI.keys(pattern)
                .await()
                .indefinitely();

        if (keysResponse == null || keysResponse.size() == 0) {
            return null;
        }

        for (Response keyResponse : keysResponse) {

            String key = keyResponse.toString();

            Response valueResponse = redisAPI.get(key)
                    .await()
                    .indefinitely();

            if (valueResponse != null && token.equals(valueResponse.toString())) {
                String[] parts = key.split(":");
                if (parts.length >= 3) {
                    return parts[2];
                }
            }
        }

        return null;     
    }

}
