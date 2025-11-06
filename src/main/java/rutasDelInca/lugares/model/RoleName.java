package rutasDelInca.lugares.model;

public enum RoleName {
    ROLE_ADMIN,
    ROLE_USUARIO,
    ROLE_TRABAJADOR;

    public static RoleName fromString(String role) {
        try {
            String roleName = role.startsWith("ROLE_") ? role : "ROLE_" + role.toUpperCase();
            return RoleName.valueOf(roleName);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public String getNombreSimple() {
        return this.name().replace("ROLE_", "");
    }
}