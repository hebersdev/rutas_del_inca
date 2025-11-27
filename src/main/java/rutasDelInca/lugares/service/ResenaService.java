package rutasDelInca.lugares.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rutasDelInca.lugares.model.*;
import rutasDelInca.lugares.dao.BoletoDAO;
import rutasDelInca.lugares.dao.LugarDAO;
import rutasDelInca.lugares.dao.ResenaDAO;
import rutasDelInca.lugares.dao.UsuarioDAO;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ResenaService {

    private final ResenaDAO resenaDAO;
    private final BoletoDAO boletoDAO;
    private final LugarDAO lugarDAO;
    private final UsuarioDAO usuarioDAO;

    public ResenaService(ResenaDAO resenaDAO,
                         BoletoDAO boletoDAO,
                         LugarDAO lugarDAO,
                         UsuarioDAO usuarioDAO) {
        this.resenaDAO = resenaDAO;
        this.boletoDAO = boletoDAO;
        this.lugarDAO = lugarDAO;
        this.usuarioDAO = usuarioDAO;
    }

    @Transactional
    public Resena crearResena(Integer calificacionGeneral, Integer atencion,
                              Integer experiencia, Integer recomendacion,
                              String comentario, String emailUsuario, Long idLugar) {

        Usuario usuario = usuarioDAO.findByEmail(emailUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Lugar lugar = lugarDAO.findById(idLugar)
                .orElseThrow(() -> new RuntimeException("Lugar no encontrado"));

        List<Resena> reseñasExistentes = resenaDAO.findByLugarId(idLugar);
        boolean yaTieneResena = reseñasExistentes.stream()
                .anyMatch(resena -> resena.getIdUsuario().equals(usuario.getIdUsuario()));

        if (yaTieneResena) {
            throw new RuntimeException("Ya has realizado una reseña para este lugar");
        }

        List<Boleto> boletosUsuario = boletoDAO.findByUsuarioId(usuario.getIdUsuario());
        Boleto boleto = boletosUsuario.stream()
                .filter(b -> b.getIdLugar().equals(idLugar))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No tienes boletos para este lugar"));

        validarCalificaciones(calificacionGeneral, atencion, experiencia, recomendacion);

        Resena resena = new Resena();
        resena.setIdUsuario(usuario.getIdUsuario());
        resena.setIdLugar(lugar.getId_lugar());
        resena.setIdBoleto(boleto.getId_Boleto());
        resena.setCalificacionGeneral(calificacionGeneral);
        resena.setAtencion(atencion);
        resena.setExperiencia(experiencia);
        resena.setRecomendacion(recomendacion);
        resena.setComentario(comentario);

        return resenaDAO.save(resena);
    }

    public List<Resena> obtenerResenasPorLugar(Long idLugar) {
        return resenaDAO.findByLugarId(idLugar);
    }

    public List<Resena> obtenerResenasPorUsuario(String emailUsuario) {
        Usuario usuario = usuarioDAO.findByEmail(emailUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return resenaDAO.findByLugarId(usuario.getIdUsuario()); // Note: This may need adjustment
    }

    public Map<String, Object> obtenerResumenCalificaciones(Long idLugar) {
        Map<String, Object> resumen = new HashMap<>();
        
        List<Resena> resenas = resenaDAO.findByLugarId(idLugar);
        
        if (resenas.isEmpty()) {
            resumen.put("promedioGeneral", 0.0);
            resumen.put("promedioAtencion", 0.0);
            resumen.put("promedioExperiencia", 0.0);
            resumen.put("promedioRecomendacion", 0.0);
            resumen.put("totalResenas", 0L);
            return resumen;
        }
        
        double promedioGeneral = resenas.stream().mapToInt(Resena::getCalificacionGeneral).average().orElse(0.0);
        double promedioAtencion = resenas.stream().mapToInt(Resena::getAtencion).average().orElse(0.0);
        double promedioExperiencia = resenas.stream().mapToInt(Resena::getExperiencia).average().orElse(0.0);
        double promedioRecomendacion = resenas.stream().mapToInt(Resena::getRecomendacion).average().orElse(0.0);
        
        resumen.put("promedioGeneral", formatearDecimal(promedioGeneral));
        resumen.put("promedioAtencion", formatearDecimal(promedioAtencion));
        resumen.put("promedioExperiencia", formatearDecimal(promedioExperiencia));
        resumen.put("promedioRecomendacion", formatearDecimal(promedioRecomendacion));
        resumen.put("totalResenas", (long) resenas.size());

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