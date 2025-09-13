package rutasDelInca.lugares.config;

import rutasDelInca.lugares.model.RoleName;
import rutasDelInca.lugares.model.UserRole;
import rutasDelInca.lugares.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RoleInitializer {

    @Bean
    public CommandLineRunner initRoles(RoleRepository roleRepository) {
        return args -> {
            for (RoleName roleName : RoleName.values()) {
                if (!roleRepository.findByName(roleName).isPresent()) {
                    roleRepository.save(new UserRole(roleName));
                }
            }
        };
    }
}