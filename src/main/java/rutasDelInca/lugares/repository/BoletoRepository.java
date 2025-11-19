package rutasDelInca.lugares.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rutasDelInca.lugares.model.Boleto;
import rutasDelInca.lugares.model.EstadoBoleto;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BoletoRepository extends JpaRepository<Boleto, Long> {
    Optional<Boleto> findByCodigoTransaccion(String codigoTransaccion);
    List<Boleto> findByEstadoBoletoAndFechaBoletoBefore(EstadoBoleto estadoBoleto, LocalDate fecha);
    @Query("SELECT b FROM Boleto b WHERE b.usuario.idUsuario = :idUsuario")
    List<Boleto> findByUsuarioIdUsuario(@Param("idUsuario") Long idUsuario);
}
