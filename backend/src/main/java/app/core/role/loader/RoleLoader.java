package app.core.role.loader;

import app.core.application.QueryFilter;
import app.core.helpers.utils.BasicFunctions;
import app.core.role.DTO.RoleDTO;
import app.core.role.entity.Role;
import app.core.role.repository.RoleRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class RoleLoader {

    final RoleLoader roleLoader;
    final RoleRepository roleRepository;

    public RoleLoader(RoleLoader roleLoader, RoleRepository roleRepository) {
        this.roleLoader = roleLoader;
        this.roleRepository = roleRepository;
    }

    public List<Role> listByListIdRole(List<Long> pListIdRole) {
        if (BasicFunctions.isNotEmpty(pListIdRole)) {
            return RoleRepository.listByListIdRole(pListIdRole);
        }
        return RoleRepository.listDefaultRole();
    }

    public Role findByPrivilegio(RoleDTO pRole) {
        if (BasicFunctions.isNotEmpty(pRole, pRole.getPrivilegio())) {
            return RoleRepository.findByPrivilegio(pRole.getPrivilegio());
        }
        return null;
    }

    public Role findById(RoleDTO pRole) {
        if (BasicFunctions.isNotEmpty(pRole, pRole.getId())) {
            return RoleRepository.findById(pRole.getId());
        }
        return null;
    }

    public List<Role> list(QueryFilter queryFilter) {
        return roleRepository.list(queryFilter);
    }

    public Integer count(QueryFilter queryFilter) {
        return roleRepository.count(queryFilter);
    }

    public Optional<Role> loadLast() {
        return roleRepository.findLast(Role.class, "ID");
    }
}
