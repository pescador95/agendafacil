package app.core.contrato.DTO;

public class TenantDTO {

    private String tenant;

    private Boolean ativo;

    private String application;

    public TenantDTO() {
    }

    public TenantDTO(String tenant, Boolean ativo, String application) {
        this.tenant = tenant;
        this.ativo = ativo;
        this.application = application;
    }

    public String getTenant() {
        return tenant;
    }

    public void setTenant(String tenant) {
        this.tenant = tenant;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public String getApplication() {
        return application;
    }

    public void setApplication(String application) {
        this.application = application;
    }
}
