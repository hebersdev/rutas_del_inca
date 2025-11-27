package rutasDelInca.lugares.dao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import rutasDelInca.lugares.model.Resena;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class ResenaDAOImpl implements ResenaDAO {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public ResenaDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Resena> findById(Long id) {
        String sql = "SELECT * FROM resenas WHERE id = ?";
        try {
            return Optional.of(jdbcTemplate.queryForObject(sql, new ResenaRowMapper(), id));
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Resena> findAll() {
        String sql = "SELECT * FROM resenas";
        return jdbcTemplate.query(sql, new ResenaRowMapper());
    }

    @Override
    public List<Resena> findByLugarId(Long lugarId) {
        String sql = "SELECT * FROM resenas WHERE lugar_id = ?";
        return jdbcTemplate.query(sql, new ResenaRowMapper(), lugarId);
    }

    @Override
    public Resena save(Resena resena) {
        if (resena.getIdResena() == null) {
            return insert(resena);
        } else {
            return update(resena);
        }
    }

    private Resena insert(Resena resena) {
        String sql = "INSERT INTO resenas (usuario_id, lugar_id, boleto_id, calificacion_general, " +
                     "atencion, experiencia, recomendacion, comentario, fecha_creacion) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        LocalDateTime now = LocalDateTime.now();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setLong(1, resena.getIdUsuario());
            ps.setLong(2, resena.getIdLugar());
            ps.setLong(3, resena.getIdBoleto());
            ps.setInt(4, resena.getCalificacionGeneral());
            ps.setInt(5, resena.getAtencion());
            ps.setInt(6, resena.getExperiencia());
            ps.setInt(7, resena.getRecomendacion());
            ps.setString(8, resena.getComentario());
            ps.setTimestamp(9, Timestamp.valueOf(now));
            return ps;
        }, keyHolder);
        
        resena.setIdResena(keyHolder.getKey().longValue());
        resena.setFechaCreacion(now);
        return resena;
    }

    private Resena update(Resena resena) {
        String sql = "UPDATE resenas SET usuario_id = ?, lugar_id = ?, boleto_id = ?, " +
                     "calificacion_general = ?, atencion = ?, experiencia = ?, recomendacion = ?, " +
                     "comentario = ? WHERE id = ?";
        
        jdbcTemplate.update(sql,
                resena.getIdUsuario(),
                resena.getIdLugar(),
                resena.getIdBoleto(),
                resena.getCalificacionGeneral(),
                resena.getAtencion(),
                resena.getExperiencia(),
                resena.getRecomendacion(),
                resena.getComentario(),
                resena.getIdResena());
        
        return resena;
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM resenas WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    private static class ResenaRowMapper implements RowMapper<Resena> {
        @Override
        public Resena mapRow(ResultSet rs, int rowNum) throws SQLException {
            Resena resena = new Resena();
            resena.setIdResena(rs.getLong("id"));
            resena.setIdUsuario(rs.getLong("usuario_id"));
            resena.setIdLugar(rs.getLong("lugar_id"));
            resena.setIdBoleto(rs.getLong("boleto_id"));
            resena.setCalificacionGeneral(rs.getInt("calificacion_general"));
            resena.setAtencion(rs.getInt("atencion"));
            resena.setExperiencia(rs.getInt("experiencia"));
            resena.setRecomendacion(rs.getInt("recomendacion"));
            resena.setComentario(rs.getString("comentario"));
            
            Timestamp fechaCreacion = rs.getTimestamp("fecha_creacion");
            if (fechaCreacion != null) {
                resena.setFechaCreacion(fechaCreacion.toLocalDateTime());
            }
            
            return resena;
        }
    }
}
