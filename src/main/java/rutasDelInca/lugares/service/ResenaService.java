package rutasDelInca.lugares.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rutasDelInca.lugares.model.*;
import rutasDelInca.lugares.repository.BoletoRepository;
import rutasDelInca.lugares.repository.LugarRepository;
import rutasDelInca.lugares.repository.ResenaRepository;
import rutasDelInca.lugares.repository.UsuarioRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ResenaService {

    private final ResenaRepository resenaRepository;
    private final BoletoRepository boletoRepository;
    private final LugarRepository lugarRepository;
    private final UsuarioRepository usuarioRepository;

    public ResenaService(ResenaRepository resenaRepository,
                         BoletoRepository boletoRepository,
                         LugarRepository lugarRepository,
                         UsuarioRepository usuarioRepository) {
        this.resenaRepository = resenaRepository;
        this.boletoRepository = boletoRepository;
        this.lugarRepository = lugarRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public Resena crearResena(Integer calificacionGeneral, Integer atencion,
                              Integer experiencia, Integer recomendacion,
                              String comentario, String emailUsuario, Long idLugar) {

        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Lugar lugar = lugarRepository.findById(idLugar)
                .orElseThrow(() -> new RuntimeException("Lugar no encontrado"));

        List<Resena> reseñasExistentes = resenaRepository.findByUsuarioIdUsuario(usuario.getIdUsuario());
        boolean yaTieneResena = reseñasExistentes.stream()
                .anyMatch(resena -> resena.getLugar().getId_lugar().equals(lugar.getId_lugar()));

        if (yaTieneResena) {
            throw new RuntimeException("Ya has realizado una reseña para este lugar");
        }

        List<Boleto> boletosUsuario = boletoRepository.findByUsuarioIdUsuario(usuario.getIdUsuario());
        Boleto boleto = boletosUsuario.stream()
                .filter(b -> b.getLugar().getId_lugar().equals(idLugar))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No tienes boletos para este lugar"));

        validarCalificaciones(calificacionGeneral, atencion, experiencia, recomendacion);

        Resena resena = new Resena();
        resena.setUsuario(usuario);
        resena.setLugar(lugar);
        resena.setBoleto(boleto);
        resena.setCalificacionGeneral(calificacionGeneral);
        resena.setAtencion(atencion);
        resena.setExperiencia(experiencia);
        resena.setRecomendacion(recomendacion);
        resena.setComentario(comentario);

        return resenaRepository.save(resena);
    }

    public List<Resena> obtenerResenasPorLugar(Long idLugar) {
        return resenaRepository.findByLugarId_lugar(idLugar);
    }

    public List<Resena> obtenerResenasPorUsuario(String emailUsuario) {
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return resenaRepository.findByUsuarioIdUsuario(usuario.getIdUsuario());
    }

    public Map<String, Object> obtenerResumenCalificaciones(Long idLugar) {
        Map<String, Object> resumen = new HashMap<>();

        resumen.put("promedioGeneral", formatearDecimal(resenaRepository.calcularPromedioGeneral(idLugar)));
        resumen.put("promedioAtencion", formatearDecimal(resenaRepository.calcularPromedioAtencion(idLugar)));
        resumen.put("promedioExperiencia", formatearDecimal(resenaRepository.calcularPromedioExperiencia(idLugar)));
        resumen.put("promedioRecomendacion", formatearDecimal(resenaRepository.calcularPromedioRecomendacion(idLugar)));
        resumen.put("totalResenas", resenaRepository.contarPorLugar(idLugar));

        return resumen;
    }

    private void validarCalificaciones(Integer... calificaciones) {
        for (Integer calificacion : calificaciones) {
            if (calificacion < 1 || calificacion > 5) {
                throw new RuntimeException("Todas las calificaciones deben estar entre 1 y 5");
            }
        }
    }

    private Double formatearDecimal(Double valor) {
        if (valor == null) {
            return 0.0;
        }
        long valorEntero = (long) (valor * 10);
        return valorEntero / 10.0;
    }
}