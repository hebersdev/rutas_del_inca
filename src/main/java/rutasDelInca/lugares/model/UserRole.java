package rutasDelInca.lugares.model;

import org.springframework.security.core.GrantedAuthority;

/**
 * POJO que representa un Rol de Usuario sin anotaciones JPA
 * Implementa GrantedAuthority para Spring Security
 */
public class UserRole implements GrantedAuthority {

    private Long id;
    private RoleName name;

    public UserRole() {}

    public UserRole(RoleName name) {
        this.name = name;
    }

    @Override
    public String getAuthority() {
        return name.name();
    }

    // Getters y Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public RoleName getName() {
        return name;
    }

    public void setName(RoleName name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name.name();
    }
}