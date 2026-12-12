package app.core.auth.entity;

import app.core.auth.DTO.AuthDTO;
import app.core.helpers.utils.BasicFunctions;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.smallrye.jwt.auth.principal.ParseException;
import jakarta.enterprise.context.RequestScoped;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Set;

@RequestScoped
public class Auth {
    LocalDateTime expireDateAccessToken;
    LocalDateTime expireDateRefreshToken;
    private String accessToken;
    private String refreshToken;
    private String login;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Long userId;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Long organizacaoDefault;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String zoneId;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String timeZoneOffset;
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Set<String> privilegios;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String tenant;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String userUUID;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String application;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Boolean admin;

    public Auth(String login, Long organizacaoId, String accessToken, String refreshToken, String timeOffset, Long ACTOKEN, Long RFTOKEN, String uuid, Boolean admin) throws ParseException {
        this.setLogin(login);
        this.setAccessToken(accessToken);
        this.setRefreshToken(refreshToken);
        this.setExpireDateAccessToken(LocalDateTime.ofEpochSecond(ACTOKEN, 0, ZoneOffset.of(timeOffset)));
        this.setExpireDateRefreshToken(LocalDateTime.ofEpochSecond(RFTOKEN, 0, ZoneOffset.of(timeOffset)));
        this.setOrganizacaoDefault(organizacaoId);
        this.setAdmin(admin);
    }

    public Auth(Long usuarioId, Long organizacaoId, String zoneId, String timeOffset, String login, Set<String> privilegios, String tenant, String userUUID, Boolean admin, String application) {
        this.userId = usuarioId;
        this.organizacaoDefault = organizacaoId;
        this.zoneId = zoneId;
        this.timeZoneOffset = timeOffset;
        this.privilegios = privilegios;
        this.tenant = tenant;
        this.userUUID = userUUID;
        this.login = login;
        this.application = application;
        this.admin = admin;
    }

    public Auth() {

    }

    public Auth(AuthDTO authDTO, String application) {
        this.password = authDTO.getPassword();
        this.login = authDTO.getLogin();
        this.accessToken = authDTO.getAccessToken();
        this.refreshToken = authDTO.getRefreshToken();
        this.application = application;
        this.admin = authDTO.getAdmin();
    }

    public Auth(String login, String password) {
        this.login = login;
        this.password = password;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        if (BasicFunctions.isNotEmpty(password)) {
            this.password = password;
        }
    }

    public void setExpireDateAccessToken(LocalDateTime expireDateAccessToken) {
        this.expireDateAccessToken = expireDateAccessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public void setExpireDateRefreshToken(LocalDateTime expireDateRefreshToken) {
        this.expireDateRefreshToken = expireDateRefreshToken;
    }

    public Long getOrganizacaoDefault() {
        return organizacaoDefault;
    }

    public void setOrganizacaoDefault(Long organizacaoDefault) {
        this.organizacaoDefault = organizacaoDefault;
    }

    public String getUserUUID() {
        return userUUID;
    }

    public void setUserUUID(String userUUID) {
        this.userUUID = userUUID;
    }

    public String getTenant() {
        return tenant;
    }

    public void setTenant(String tenant) {
        this.tenant = tenant;
    }

    public Set<String> getPrivilegios() {
        return privilegios;
    }

    public void setPrivilegios(Set<String> privilegios) {
        this.privilegios = privilegios;
    }

    public String getTimeZoneOffset() {
        return timeZoneOffset;
    }

    public void setTimeZoneOffset(String timeZoneOffset) {
        this.timeZoneOffset = timeZoneOffset;
    }

    public String getZoneId() {
        return zoneId;
    }

    public void setZoneId(String zoneId) {
        this.zoneId = zoneId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getApplication() {
        return application;
    }

    public void setApplication(String application) {
        this.application = application;
    }

    public Boolean getAdmin() {
        return admin;
    }

    public void setAdmin(Boolean admin) {
        this.admin = admin;
    }
}
