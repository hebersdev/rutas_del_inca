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
        String sql = "SELECT * FROM resenas WHERE id_resena = ?";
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
        String sql = "SELECT * FROM resenas WHERE id_lugar = ?";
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
        String sql = "INSERT INTO resenas (id_usuario, id_lugar, calificacion, " +
                     "comentario, fecha_resena) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        LocalDateTime now = LocalDateTime.now();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id_resena"});
            ps.setLong(1, resena.getIdUsuario());
            ps.setLong(2, resena.getIdLugar());
            ps.setInt(3, resena.getCalificacionGeneral());
            ps.setString(4, resena.getComentario());
            ps.setTimestamp(5, Timestamp.valueOf(now));
            return ps;
        }, keyHolder);
        
        resena.setIdResena(keyHolder.getKey().longValue());
        resena.setFechaCreacion(now);
        return resena;
    }

    private Resena update(Resena resena) {
        String sql = "UPDATE resenas SET id_usuario = ?, id_lugar = ?, " +
                     "calificacion = ?, comentario = ? WHERE id_resena = ?";
        
        jdbcTemplate.update(sql,
                resena.getIdUsuario(),
                resena.getIdLugar(),
                resena.getCalificacionGeneral(),
                resena.getComentario(),
                resena.getIdResena());
        
        return resena;
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM resenas WHERE id_resena = ?";
        jdbcTemplate.update(sql, id);
    }

    private static class ResenaRowMapper implements RowMapper<Resena> {
        @Override
        public Resena mapRow(ResultSet rs, int rowNum) throws SQLException {
            Resena resena = new Resena();
            resena.setIdResena(rs.getLong("id_resena"));
            resena.setIdUsuario(rs.getLong("id_usuario"));
            resena.setIdLugar(rs.getLong("id_lugar"));
            // resena.setIdBoleto(rs.getLong("boleto_id")); // Column does not exist
            resena.setCalificacionGeneral(rs.getInt("calificacion"));
            // resena.setAtencion(rs.getInt("atencion")); // Column does not exist
            // resena.setExperiencia(rs.getInt("experiencia")); // Column does not exist
            // resena.setRecomendacion(rs.getInt("recomendacion")); // Column does not exist
            resena.setComentario(rs.getString("comentario"));
            
            Timestamp fechaCreacion = rs.getTimestamp("fecha_resena");
            if (fechaCreacion != null) {
                resena.setFechaCreacion(fechaCreacion.toLocalDateTime());
            }
            
            return resena;
        }
    }
}
