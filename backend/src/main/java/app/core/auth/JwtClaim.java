package app.core.auth;

public enum JwtClaim {
    BEARER("Bearer "),
    ORGANIZACAO_CONTEXTO("organizacaoContexto"),
    USERSESSION_UUID("uuid"),
    TIMEZONE_ID("timeZoneId"),
    USER_AUTH_ID("userAuthId"),
    UPN("upn"),
    EXP("exp"),
    TENANT("tenant"),
    ADMIN("admin"),
    APPLICATION("application");

    private final String key;

    JwtClaim(String key) {
        this.key = key;
    }

    public String key() {
        return key;
    }

    @Override
    public String toString() {
        return key;
    }
}