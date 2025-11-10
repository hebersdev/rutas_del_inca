package rutasDelInca.lugares.repository;

import rutasDelInca.lugares.model.CodigoTemporal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface CodigoTemporalRepository extends JpaRepository<CodigoTemporal, Long> {

    Optional<CodigoTemporal> findByEmailAndCodigoAndUsadoFalse(String email, String codigo);

    Optional<CodigoTemporal> findByEmailAndUsadoFalse(String email);

    @Transactional
    @Modifying
    @Query("DELETE FROM CodigoTemporal c WHERE c.expiracion < ?1")
    void deleteExpirados(LocalDateTime ahora);

    @Transactional
    @Modifying
    @Query("UPDATE CodigoTemporal c SET c.intentos = c.intentos + 1 WHERE c.email = ?1 AND c.codigo = ?2")
    void incrementarIntentos(String email, String codigo);
}