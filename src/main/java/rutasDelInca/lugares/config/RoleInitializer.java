package rutasDelInca.lugares.config;

import rutasDelInca.lugares.model.RoleName;
import rutasDelInca.lugares.model.UserRole;
import rutasDelInca.lugares.dao.RoleDAO;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RoleInitializer {

    @Bean
    public CommandLineRunner initRoles(RoleDAO roleDAO) {
        return args -> {
            for (RoleName roleName : RoleName.values()) {
                if (!roleDAO.findByName(roleName).isPresent()) {
                    roleDAO.save(new UserRole(roleName));
                }
            }
        };
    }
}