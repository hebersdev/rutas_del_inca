package rutasDelInca.lugares.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rutasDelInca.lugares.model.Reserva;

import java.time.LocalDate;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    @Query("SELECT COALESCE(SUM(r.adultos),0) FROM Reserva r WHERE r.lugar.id_lugar = :lugarId AND r.fecha = :fecha AND r.horario = :horario")
    int totalAdultosReservados(@Param("lugarId") Long lugarId, @Param("fecha") LocalDate fecha, @Param("horario") String horario);

    @Query("SELECT COALESCE(SUM(r.ninos),0) FROM Reserva r WHERE r.lugar.id_lugar = :lugarId AND r.fecha = :fecha AND r.horario = :horario")
    int totalNinosReservados(@Param("lugarId") Long lugarId, @Param("fecha") LocalDate fecha, @Param("horario") String horario);
}
