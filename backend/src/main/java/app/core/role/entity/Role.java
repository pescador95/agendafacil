package app.core.role.entity;

import app.core.application.entity.EntityBase;
import app.core.helpers.utils.BasicFunctions;
import app.core.helpers.utils.TokenExtractor;
import app.core.role.DTO.RoleDTO;
import io.quarkus.security.jpa.RolesValue;
import jakarta.inject.Inject;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

@Table(name = "role")
@Entity
public class Role extends EntityBase {

    @Column()
    @SequenceGenerator(name = "roleIdSequence", sequenceName = "role_id_seq", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private Long id;

    @Column
    @RolesValue
    private String privilegio;

    @Column
    private Boolean admin;

    public Role() {
        super();
        this.admin = Boolean.FALSE;
    }

    @Inject
    protected Role(TokenExtractor tokenExtractor) {
        super(tokenExtractor);
        this.admin = Boolean.FALSE;
    }

    public Role(Long id) {
        super();
        this.id = id;
    }

    public Role(RoleDTO roleDTO) {
        super();
        if (BasicFunctions.isNotEmpty(roleDTO)) {
            this.id = roleDTO.getId();
            this.privilegio = roleDTO.getPrivilegio();
            this.admin = roleDTO.getAdmin();
        }
    }

    public Boolean hasPrivilegio() {
        return BasicFunctions.isNotEmpty(this.privilegio);
    }

    public Boolean admin() {
        return BasicFunctions.isNotEmpty(admin) && this.admin;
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
}
