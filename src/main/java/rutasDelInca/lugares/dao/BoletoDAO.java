package rutasDelInca.lugares.dao;

import rutasDelInca.lugares.model.Boleto;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BoletoDAO {
    
    Optional<Boleto> findById(Long id);
    Optional<Boleto> findByCodigoTransaccion(String codigoTransaccion);
    List<Boleto> findAll();
    List<Boleto> findByUsuarioId(Long usuarioId);
    List<Boleto> findByLugarId(Long lugarId);
    List<Boleto> findByFechaBoleto(LocalDate fecha);
    Boleto save(Boleto boleto);
    void deleteById(Long id);
}
