package rutasDelInca.lugares.service;

import rutasDelInca.lugares.model.Boleto;

import java.util.List;

public interface BoletoService {
    Boleto crearBoleto(Boleto boleto);
    List<Boleto> listarBoletos();
    Boleto pagarBoleto(Long id);
    Boleto cancelarBoleto(Long id);
    List<Boleto> listarPorUsuario(Long id_usuario);
    Boleto validarBoleto(Long idBoleto);
    void eliminarBoleto(Long id);

}
