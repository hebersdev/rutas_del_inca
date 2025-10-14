package rutasDelInca.lugares.service;

import rutasDelInca.lugares.model.RoleName;
import rutasDelInca.lugares.model.UserRole;
import rutasDelInca.lugares.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RoleService {

    @Autowired
    private RoleRepository roleRepository;

    public List<UserRole> listarRoles() {
        return roleRepository.findAll();
    }

    public Optional<UserRole> obtenerRolPorNombre(RoleName roleName) {
        return roleRepository.findByName(roleName);
    }

    public UserRole obtenerRolUsuario() {
        return roleRepository.findByName(RoleName.ROLE_USUARIO)
                .orElseThrow(() -> new RuntimeException("Rol ROLE_USUARIO no encontrado en la base de datos"));
    }

    public UserRole obtenerRolAdmin() {
        return roleRepository.findByName(RoleName.ROLE_ADMIN)
                .orElseThrow(() -> new RuntimeException("Rol ROLE_ADMIN no encontrado en la base de datos"));
    }

    public UserRole crearRolSiNoExiste(RoleName roleName) {
        return roleRepository.findByName(roleName)
                .orElseGet(() -> {
                    UserRole nuevoRol = new UserRole(roleName);
                    return roleRepository.save(nuevoRol);
                });
    }
}