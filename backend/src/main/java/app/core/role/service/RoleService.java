package app.core.role.service;

import app.core.application.DTO.Responses;
import app.core.application.QueryFilter;
import app.core.helpers.utils.BasicFunctions;
import app.core.helpers.utils.TokenExtractor;
import app.core.role.DTO.RoleDTO;
import app.core.role.entity.Role;
import app.core.role.loader.RoleLoader;
import app.core.role.manager.RoleManager;
import app.core.role.repository.RoleRepository;
import app.core.role.validator.RoleValidator;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static app.core.role.filter.RoleFilters.makeRoleQueryStringByFilters;

@RequestScoped
@Transactional
public class RoleService extends RoleManager {

    private Role role;

    public RoleService() {
        super();
    }

    @Inject
    public RoleService(TokenExtractor context, RoleLoader roleLoader, RoleValidator roleValidator) {
        super(context, roleLoader, roleValidator);
    }

    public Response addRole(@NotNull RoleDTO pRole) {

        responses = new Responses();


        loadByPrivilegio(pRole);

        checkRoleByPrivilegio(pRole);

        validaRole();

        if (BasicFunctions.isEmpty(role)) {

            newInstanceByAddRole(pRole);

            if (!responses.hasMessages()) {

                role.persist();

                responses.setStatus(201);
            }
        }
        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    public Response updateRole(@NotNull RoleDTO pRole) {

        responses = new Responses();


        loadById(pRole);

        checkNewPrevilegio(pRole);

        newInstanceByUpdateRole(pRole);

        role.persist();

        responses.setStatus(200);

        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    public Response deleteRole(@NotNull List<Long> pListIdRole) {

        List<Role> roles;
        List<Role> rolesAux = new ArrayList<>();
        responses = new Responses();


        roles = roleLoader.listByListIdRole(pListIdRole);

        validaRoles(roles);

        if (BasicFunctions.isNotEmpty(roles)) {

            roles.forEach((role) -> {
                rolesAux.add(role);
                role.delete();
            });
        }

        return Response.ok(responses.getMessages()).status(responses.getStatus()).build();
    }

    public Response findById(Long pId) {

        responses = new Responses();

        role = RoleRepository.findById(pId);

        return Response.ok(role).status(responses.getStatus()).build();
    }


    public Response count(Long id, String nome, String privilegio, Boolean admin, Long usuarioId, String sortQuery, Integer pageIndex, Integer pageSize, String strgOrder) {

        responses = new Responses();


        QueryFilter queryString = makeRoleQueryStringByFilters(id, nome, privilegio, admin, usuarioId, sortQuery, pageIndex, pageSize, strgOrder);

        Integer count = roleLoader.count(queryString);

        return Response.ok(count).status(responses.getStatus()).build();
    }


    public Response list(Long id, String nome, String privilegio, Boolean admin, Long usuarioId, String sortQuery, Integer pageIndex, Integer pageSize, String strgOrder) {

        responses = new Responses();

        QueryFilter queryString = makeRoleQueryStringByFilters(id, nome, privilegio, admin, usuarioId, sortQuery, pageIndex, pageSize, strgOrder);

        List<Role> roles = roleLoader.list(queryString);

        return Response.ok(toDTO(roles)).status(responses.getStatus()).build();
    }

    public void checkRoleByPrivilegio(RoleDTO pRole) {
        if (!roleValidator.hasPrivilegio(pRole)) {
            responses.setMessages("O campo 'privilegio' é obrigatório!");
        }
    }

    public void checkNewPrevilegio(RoleDTO pRole) {
        if (!roleValidator.hasPrivilegio(pRole)) {
            responses.setMessages("Informe os nome do privilégio para atualizar o mesmo.");
        }
    }

    public void loadById(RoleDTO pRole) {
        role = roleLoader.findById(pRole);
    }

    public void loadByPrivilegio(RoleDTO pRole) {
        role = roleLoader.findByPrivilegio(pRole);
    }

    public void newInstanceByAddRole(RoleDTO pRole) {
        role = new Role();
        role.setPrivilegio(pRole.getPrivilegio());
        if (BasicFunctions.isNotEmpty(pRole.getAdmin())) {
            role.setAdmin(pRole.getAdmin());
        }
    }

    public void newInstanceByUpdateRole(RoleDTO pRole) {
        role.setPrivilegio(pRole.getPrivilegio());
        if (BasicFunctions.isNotEmpty(pRole.getAdmin())) {
            role.setAdmin(pRole.getAdmin());
        }
    }

    private void validaRole() {

        if (BasicFunctions.isNotEmpty(role)) {
            responses.setData(role);
            responses.setMessages("Já existe uma role cadastrada. Verifique as informações!");
            responses.setStatus(400);
        }
    }

    private void validaRoles(List<Role> roles) {
        if (BasicFunctions.isEmpty(roles)) {

            responses.setMessages("Roles não localizados ou já excluídas.");
            responses.setStatus(404);
        }
    }

    private List<RoleDTO> toDTO(List<Role> entityList) {

        List<RoleDTO> entityDTOList = new ArrayList<>();

        if (BasicFunctions.isNotEmpty(entityList)) {
            entityList.forEach(entity -> {
                entityDTOList.add(new RoleDTO(entity));
            });
        }
        return entityDTOList;
    }

    public Response loadLast() {
        responses = new Responses();
        Optional<Role> entity = roleLoader.loadLast();
        if (entity.isEmpty()) {
            responses.setStatus(404);
        }
        return Response.ok(entity.get().getId()).status(responses.getStatus()).build();
    }
}
