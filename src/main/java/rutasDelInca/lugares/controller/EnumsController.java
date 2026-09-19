package rutasDelInca.lugares.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import rutasDelInca.lugares.model.ActividadesLugar;
import rutasDelInca.lugares.model.CategoriaLugar;
import rutasDelInca.lugares.model.IdiomaTour;

import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "${spring.web.cors.allowed-origins}")

@RestController
public class EnumsController {

    @GetMapping("/api/enums")
    public Map<String, Object> getEnums() {
        Map<String, Object> enums = new HashMap<>();
        enums.put("categorias", CategoriaLugar.values());
        enums.put("idiomas", IdiomaTour.values());
        enums.put("actividades", ActividadesLugar.values());
        return enums;
    }
}
