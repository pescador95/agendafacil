package app.core.role.DTO;

import app.core.helpers.utils.BasicFunctions;
import app.core.role.entity.Role;

public class RoleDTO {

    private Long id;

    private String privilegio;

    private Boolean admin;

    public RoleDTO() {

    }

    public RoleDTO(Role role) {

        this.id = role.getId();
        this.privilegio = role.getPrivilegio();
        this.admin = role.getAdmin();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPrivilegio() {
        return privilegio;
    }

    public void setPrivilegio(String privilegio) {
        this.privilegio = privilegio;
    }

    public Boolean getAdmin() {
        return admin;
    }

    public void setAdmin(Boolean admin) {
        this.admin = admin;
    }

    public Boolean hasPrivilegio() {
        return BasicFunctions.isNotEmpty(this.privilegio);
    }
}
