package rutasDelInca.lugares.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rutasDelInca.lugares.model.Boleto;
import rutasDelInca.lugares.model.EstadoBoleto;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BoletoRepository extends JpaRepository<Boleto, Long> {
    List<Boleto> findByUsuarioIdUsuario(Long idUsuario);

    Optional<Boleto> findByCodigoTransaccion(String codigoTransaccion);
    List<Boleto> findByEstadoBoletoAndFechaBoletoBefore(EstadoBoleto estadoBoleto, LocalDate fecha);

}
