package rutasDelInca.lugares.service;

import rutasDelInca.lugares.model.RoleName;
import rutasDelInca.lugares.model.UserRole;
import rutasDelInca.lugares.dao.RoleDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RoleService {

    @Autowired
    private RoleDAO roleDAO;

    public Optional<UserRole> obtenerRolPorNombre(RoleName roleName) {
        return roleDAO.findByName(roleName);
    }

    public UserRole obtenerRolUsuario() {
        return roleDAO.findByName(RoleName.ROLE_USUARIO)
                .orElseThrow(() -> new RuntimeException("Rol ROLE_USUARIO no encontrado"));
    }

    public UserRole obtenerRolAdmin() {
        return roleDAO.findByName(RoleName.ROLE_ADMIN)
                .orElseThrow(() -> new RuntimeException("Rol ROLE_ADMIN no encontrado"));
    }

    public List<UserRole> listarRoles() {
        return roleDAO.findAll();
    }

    public UserRole crearRolSiNoExiste(RoleName roleName) {
        return roleDAO.findByName(roleName)
                .orElseGet(() -> {
                    UserRole nuevoRol = new UserRole();
                    nuevoRol.setName(roleName);
                    return roleDAO.save(nuevoRol);
                });
    }
}