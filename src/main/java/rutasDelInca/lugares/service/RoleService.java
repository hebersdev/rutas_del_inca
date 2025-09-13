package rutasDelInca.lugares.service;

import rutasDelInca.lugares.model.UserRole;
import rutasDelInca.lugares.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class RoleService {

    @Autowired
    private RoleRepository roleRepository;

    public List<UserRole> listarRoles(){
        return roleRepository.findAll();
    }
}
