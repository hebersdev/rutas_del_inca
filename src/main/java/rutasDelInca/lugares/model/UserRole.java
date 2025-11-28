package rutasDelInca.lugares.model;

public class UserRole {
    private Long id;
    private RoleName name;

    public UserRole() {}

    public UserRole(RoleName name) {
        this.name = name;
    }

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
}