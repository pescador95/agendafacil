package app.core.helpers.utils;

import app.core.application.config.entity.ApplicationConfig;
import app.core.application.config.repository.ApplicationConfigRepository;
import app.core.contrato.DTO.TenantDTO;
import app.core.database.redis.RedisService;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.ConfigProvider;
import org.jboss.logging.Logger;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@RequestScoped
public class Contexto {

    public static final String CONFIG_APPLICATION_KEY = "config:application:application";
    public static final String CONFIG_APPLICATION_KEY_TIME = "43200";
    public static final String CONFIG_TENANTS_KEY = "config:tenants:";
    public static final String CONFIG_TENANTS_KEY_TIME = "43200";
    public static final String CONFIG_SESSIONS_KEY = "config:sessions:";

    private static final Logger LOGGER = Logger.getLogger(Contexto.class);
    private static RedisService INSTANCE;
    private final RedisService redisService;
    private final TokenExtractor tokenExtractor;
    private final ApplicationConfigRepository applicationConfigRepository;

    @Inject
    public Contexto(RedisService redisService, TokenExtractor tokenExtractor, ApplicationConfigRepository applicationConfigRepository) {
        this.redisService = redisService;
        this.tokenExtractor = tokenExtractor;
        this.applicationConfigRepository = applicationConfigRepository;
        INSTANCE = redisService;
    }

    public static LocalDate proximaDataByIntervalo(Integer intervaloSemana, DayOfWeek diaSemana) {
        return LocalDate.now().plusWeeks(intervaloSemana).with(diaSemana);
    }

    public static LocalDate dataContexto(String timeZone) {
        return LocalDate.now(ZoneId.of(timeZone));
    }

    public static LocalTime horarioContexto(String timeZone) {
        return LocalTime.now(ZoneId.of(timeZone));
    }

    public static LocalDateTime dataHoraContexto(String timeZone) {
        return LocalDateTime.now(ZoneId.of(timeZone));
    }

    public static LocalDateTime dataHoraContexto() {
        return LocalDateTime.now(defaultZoneId());
    }

    public static String dataHoraContextoToString(String timeZone) {
        ZonedDateTime zonedDateTime = ZonedDateTime.now(ZoneId.of(timeZone));
        return zonedDateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss.SSS"));
    }

    public static String dataHoraContextoToString() {
        ZonedDateTime zonedDateTime = ZonedDateTime.now(ZoneId.of(defaultZoneId().toString()));
        return zonedDateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss.SSS"));
    }

    public static String dataHoraToString(LocalDateTime dataHora, String timeZone) {
        ZonedDateTime zonedDateTime = ZonedDateTime.of(dataHora, ZoneId.of(timeZone));
        return zonedDateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss.SSS"));
    }

    public static Boolean dataValida(LocalDate data, String timeZone) {
        return BasicFunctions.isNotNull(data) && (data.isAfter(LocalDate.of(1899, 12, 31))
                && data.isBefore(LocalDate.now(ZoneId.of(timeZone)))
                || data.isEqual(LocalDate.now(ZoneId.of(timeZone))));
    }

    public static ZoneId defaultZoneId() {
        return ZoneId.of("America/Sao_Paulo");
    }

    public static String defaultTimeZoneOffset() {
        return "GMT-03:00";
    }

    public static String defaultZoneIdToString() {
        return defaultZoneId().toString();
    }

    public static LocalDate dataContexto() {
        return LocalDate.now(defaultZoneId());
    }

    public static ApplicationConfig getApplicationConfig() {
        try {
            if (INSTANCE != null) {
                return INSTANCE.getApplicationConfig(CONFIG_APPLICATION_KEY);
            }
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        return ApplicationConfigRepository.findByProfile();
    }

    public static String getProfile() {
        return ConfigProvider.getConfig().getValue("quarkus.profile", String.class);
    }

    public static Boolean scheduleEnabled() {
        ApplicationConfig config = getApplicationConfig();
        return BasicFunctions.isNotEmpty(config) && config.getScheduleEnabled();
    }

    public static String getAgendaFacilUrl() {

        try {
            ApplicationConfig config = getApplicationConfig();
            return config.getAgendaFacilUrl();
        } catch (Exception e) {
            LOGGER.error("A variável de ambiente AGENDAFACIL_URL não está definida.", e);
            throw new IllegalStateException("A variável de ambiente AGENDAFACIL_URL não está definida.");
        }
    }

    public static String getAgendaFacilUrl(String tenant) {

        try {

            String url = getAgendaFacilUrl();

            boolean isHttps = url.startsWith("https");

            String urlWithoutScheme = url.substring(url.indexOf("://") + 3);

            return (isHttps ? "https" : "http") + "://" + tenant + "." + urlWithoutScheme + "agendafacil";
        } catch (Exception e) {
            LOGGER.error("A variável de ambiente AGENDAFACIL_URL não está definida.", e);
            throw new IllegalStateException("A variável de ambiente AGENDAFACIL_URL não está definida.");
        }
    }

    public static String getTelegramBaseUrl() {
        ApplicationConfig config = getApplicationConfig();
        return config.getTelegramBaseUrl();
    }

    public static String getWhatsappBaseUrl() {
        ApplicationConfig config = getApplicationConfig();
        return config.getWhatsappBaseUrl();
    }

    public static String getQuarkusBaseUrl() {
        ApplicationConfig config = getApplicationConfig();
        return config.getQuarkusBaseUrl();
    }

    public static Boolean traceMethods() {
        ApplicationConfig config = getApplicationConfig();
        return BasicFunctions.isNotEmpty(config) && config.getTraceMethods();
    }

    public static String getTenantKey(String tenant) {
        return Contexto.CONFIG_TENANTS_KEY + tenant;
    }

    public ApplicationConfig getApplicationConfigNew() throws JsonProcessingException {

        return redisService.getApplicationConfig(CONFIG_APPLICATION_KEY);
    }

    public TenantDTO getTenantConfig(String key) throws JsonProcessingException {
        return redisService.getTenantOnRedis(key);
    }
    
    public String getUserSessionKeyByToken(String token) {
        String application = redisService.getApplicationFromSessionToken(token);
        return extractSessionUUID(redisService.getSessionKeyByToken(token, application));
    }
    
    public String extractSessionUUID(String key) {
    if (BasicFunctions.isEmpty(key)) {
        return null;
    }

    String marker = "_uuid_";
    int index = key.indexOf(marker);

    if (index == -1) {
        return null;
    }

    return key.substring(index + marker.length());
}
}
