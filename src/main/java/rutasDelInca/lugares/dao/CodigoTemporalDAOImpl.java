package rutasDelInca.lugares.dao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import rutasDelInca.lugares.model.CodigoTemporal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;

@Repository
public class CodigoTemporalDAOImpl implements CodigoTemporalDAO {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public CodigoTemporalDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<CodigoTemporal> findByEmailAndCodigo(String email, String codigo) {
        String sql = "SELECT * FROM codigos_temporales WHERE email = ? AND codigo = ?";
        try {
            return Optional.of(jdbcTemplate.queryForObject(sql, new CodigoTemporalRowMapper(), email, codigo));
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<CodigoTemporal> findByEmail(String email) {
        String sql = "SELECT * FROM codigos_temporales WHERE email = ? ORDER BY expiracion DESC LIMIT 1";
        try {
            return Optional.of(jdbcTemplate.queryForObject(sql, new CodigoTemporalRowMapper(), email));
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public CodigoTemporal save(CodigoTemporal codigoTemporal) {
        if (codigoTemporal.getId() == null) {
            return insert(codigoTemporal);
        } else {
            return update(codigoTemporal);
        }
    }

    @Override
    public void deleteByEmail(String email) {
        String sql = "DELETE FROM codigos_temporales WHERE email = ?";
        jdbcTemplate.update(sql, email);
    }

    private CodigoTemporal insert(CodigoTemporal codigoTemporal) {
        String sql = "INSERT INTO codigos_temporales (email, codigo, expiracion, usado, intentos) VALUES (?, ?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, codigoTemporal.getEmail());
            ps.setString(2, codigoTemporal.getCodigo());
            ps.setTimestamp(3, Timestamp.valueOf(codigoTemporal.getExpiracion()));
            ps.setBoolean(4, codigoTemporal.isUsado());
            ps.setInt(5, codigoTemporal.getIntentos());
            return ps;
        }, keyHolder);
        
        codigoTemporal.setId(keyHolder.getKey().longValue());
        return codigoTemporal;
    }

    private CodigoTemporal update(CodigoTemporal codigoTemporal) {
        String sql = "UPDATE codigos_temporales SET email = ?, codigo = ?, expiracion = ?, usado = ?, intentos = ? WHERE id = ?";
        
        jdbcTemplate.update(sql,
                codigoTemporal.getEmail(),
                codigoTemporal.getCodigo(),
                Timestamp.valueOf(codigoTemporal.getExpiracion()),
                codigoTemporal.isUsado(),
                codigoTemporal.getIntentos(),
                codigoTemporal.getId());
        
        return codigoTemporal;
    }

    private static class CodigoTemporalRowMapper implements RowMapper<CodigoTemporal> {
        @Override
        public CodigoTemporal mapRow(ResultSet rs, int rowNum) throws SQLException {
            CodigoTemporal codigoTemporal = new CodigoTemporal();
            codigoTemporal.setId(rs.getLong("id"));
            codigoTemporal.setEmail(rs.getString("email"));
            codigoTemporal.setCodigo(rs.getString("codigo"));
            
            Timestamp expiracion = rs.getTimestamp("expiracion");
            if (expiracion != null) {
                codigoTemporal.setExpiracion(expiracion.toLocalDateTime());
            }
            
            codigoTemporal.setUsado(rs.getBoolean("usado"));
            codigoTemporal.setIntentos(rs.getInt("intentos"));
            
            return codigoTemporal;
        }
    }
}
