package rutasDelInca.lugares.dao;

import rutasDelInca.lugares.model.CodigoTemporal;
import java.util.Optional;

public interface CodigoTemporalDAO {
    Optional<CodigoTemporal> findByEmailAndCodigo(String email, String codigo);
    Optional<CodigoTemporal> findByEmail(String email);
    CodigoTemporal save(CodigoTemporal codigoTemporal);
    void deleteByEmail(String email);
}
