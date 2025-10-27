package rutasDelInca.lugares.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rutasDelInca.lugares.model.Reserva;

import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    List<Reserva> findByUsuarioIdUsuario(Long idUsuario);

}
