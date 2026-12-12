package app.core.auth.validator;

import app.core.application.DTO.Responses;
import app.core.contrato.entity.Contrato;
import app.core.contrato.entity.TipoContrato;
import app.core.contrato.loader.ContratoLoader;
import app.core.database.redis.RedisService;
import app.core.helpers.utils.BasicFunctions;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;

@ApplicationScoped
public class AuthValidator {

    @Inject
    RedisService redisClient;

    Responses responses;

    Contrato contrato;
    TipoContrato tipoContrato;
    int maxSessionsAllowed;
    int activeSessions;


    public Responses validaContrato(String organizacaoNome, Long organizacaoId, String tenant, String login, String userUUID, String organizacaoZoneId, String application, Boolean admin) {

        Responses responses = new Responses();

        loadInfos(tenant, login, organizacaoId, userUUID, admin, application);
        if (BasicFunctions.isEmpty(tipoContrato)) {
            responses.setMessages("Não foi possível localizar um contrato para a organização do usuário "
                    + login + ".");
            responses.setStatus(400);
            return responses;
        }

        if (BasicFunctions.isNotEmpty(contrato) && !contrato.contratoAtivo(organizacaoZoneId)) {
            responses.setMessages(
                    "O contrato da Organização " + organizacaoNome + " não possui vigência. Entre em contato com a equipe do Agenda Fácil.");
            responses.setStatus(400);
        }

        if (BasicFunctions.isNotEmpty(tipoContrato) && !admin) {

            if (tipoContrato.sessaoUnica()) {
                responses = validaSessaoUnica(organizacaoNome, organizacaoId, login, false, application, tenant);
            }

            if (tipoContrato.sessaoCompartilhada()) {
                responses = validaSessaoCompartilhada(organizacaoNome, organizacaoId, login, false, application, tenant);
            }
        }
        return responses;
    }

    public Responses validaSessaoUnica(String organizacaoNome, Long organizacaoId, String login, Boolean admin, String application, String tenant) {
        Responses responses = new Responses();

        String existingKey = redisClient.makeSessionKeyPattern(login, organizacaoId, "*", application, admin, false, tenant);

        int activeSessions = redisClient.countActiveSessionsForUserAndOrganization(existingKey);

        String newKey = redisClient.makeSessionKeyPattern(null, organizacaoId, null, application, admin, true, tenant);

        int totalSessions = redisClient.countActiveSessionsForUserAndOrganization(newKey);

        if (BasicFunctions.isValid(activeSessions) && activeSessions == 1) {
            responses.setMessages(
                    "O Tipo de Contrato da sua Organização é: Sessão Única e você já possui uma sessão ativa.");
            responses.setStatus(400);
        }

        if (BasicFunctions.isValid(totalSessions) && totalSessions == maxSessionsAllowed) {
            responses.setMessages(mensagemLimiteSessoes(organizacaoNome));
            responses.setStatus(400);
        }
        return responses;
    }

    public Responses validaSessaoCompartilhada(String organizacaoNome, Long organizacaoId, String login, Boolean admin, String application, String tenant) {
        Responses responses = new Responses();

        String existingKey = redisClient.makeSessionKeyPattern(null, organizacaoId, null, application, admin, true, tenant);

        int activeSessions = redisClient.countActiveSessionsForUserAndOrganization(existingKey);
        if (activeSessions >= maxSessionsAllowed) {
            responses.setMessages(mensagemLimiteSessoes(organizacaoNome));
            responses.setStatus(400);
        }
        return responses;
    }

    public void loadInfos(String tenant, String login, Long organizacaoId, String userUUID, Boolean admin, String application) {
        contrato = ContratoLoader.loadByOrganizacaoTenant(tenant);

        maxSessionsAllowed = getMaxSessionsAllowedForOrganization();

        tipoContrato = ContratoLoader.getTipoContratoByUsuarioOrganizacaoDefault(tenant);

        activeSessions = redisClient.countActiveSessionsForUserAndOrganization(login, organizacaoId, tenant, false, userUUID, admin, application);
    }

    private int getMaxSessionsAllowedForOrganization() {

        if (BasicFunctions.isNotEmpty(contrato)) {
            return contrato.getNumeroMaximoSessoes();
        }
        return 0;

    }

    protected List<String> mensagemLimiteSessoes(String organizacaoNome) {
        return List.of("Número máximo de sessões atingido para a organização "
                + organizacaoNome + ". Número limite de sessões simultâneas permitidas: "
                + maxSessionsAllowed);

    }

}
