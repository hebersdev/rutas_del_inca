package rutasDelInca.lugares.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rutasDelInca.lugares.model.Resena;

import java.util.List;
import java.util.Optional;

public interface ResenaRepository extends JpaRepository<Resena, Long> {

    @Query("SELECT r FROM Resena r WHERE r.lugar.id_lugar = :idLugar")
    List<Resena> findByLugarId_lugar(@Param("idLugar") Long idLugar);

    @Query("SELECT r FROM Resena r WHERE r.usuario.idUsuario = :idUsuario")
    List<Resena> findByUsuarioIdUsuario(@Param("idUsuario") Long idUsuario);

    @Query("SELECT r FROM Resena r WHERE r.boleto.id_Boleto = :idBoleto")
    Optional<Resena> findByBoletoId_Boleto(@Param("idBoleto") Long idBoleto);

    @Query("SELECT COUNT(r) > 0 FROM Resena r WHERE r.boleto.id_Boleto = :idBoleto")
    boolean existsByBoletoId_Boleto(@Param("idBoleto") Long idBoleto);

    @Query("SELECT AVG(r.calificacionGeneral) FROM Resena r WHERE r.lugar.id_lugar = :idLugar")
    Double calcularPromedioGeneral(@Param("idLugar") Long idLugar);

    @Query("SELECT AVG(r.atencion) FROM Resena r WHERE r.lugar.id_lugar = :idLugar")
    Double calcularPromedioAtencion(@Param("idLugar") Long idLugar);

    @Query("SELECT AVG(r.experiencia) FROM Resena r WHERE r.lugar.id_lugar = :idLugar")
    Double calcularPromedioExperiencia(@Param("idLugar") Long idLugar);

    @Query("SELECT AVG(r.recomendacion) FROM Resena r WHERE r.lugar.id_lugar = :idLugar")
    Double calcularPromedioRecomendacion(@Param("idLugar") Long idLugar);

    @Query("SELECT COUNT(r) FROM Resena r WHERE r.lugar.id_lugar = :idLugar")
    Integer contarPorLugar(@Param("idLugar") Long idLugar);
}