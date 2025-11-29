package rutasDelInca.lugares.dao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import rutasDelInca.lugares.model.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class BoletoDAOImpl implements BoletoDAO {

    private final JdbcTemplate jdbcTemplate;
    private final LugarDAO lugarDAO;
    private final UsuarioDAO usuarioDAO;

    @Autowired
    public BoletoDAOImpl(JdbcTemplate jdbcTemplate, LugarDAO lugarDAO, UsuarioDAO usuarioDAO) {
        this.jdbcTemplate = jdbcTemplate;
        this.lugarDAO = lugarDAO;
        this.usuarioDAO = usuarioDAO;
    }

    @Override
    public Optional<Boleto> findById(Long id) {
        String sql = "SELECT * FROM boletos WHERE id_boleto = ?";
        try {
            Boleto boleto = jdbcTemplate.queryForObject(sql, new BoletoRowMapper(), id);
            cargarRelaciones(boleto);
            return Optional.of(boleto);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<Boleto> findByCodigoTransaccion(String codigoTransaccion) {
        String sql = "SELECT * FROM boletos WHERE codigo_transaccion = ?";
        try {
            Boleto boleto = jdbcTemplate.queryForObject(sql, new BoletoRowMapper(), codigoTransaccion);
            cargarRelaciones(boleto);
            return Optional.of(boleto);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Boleto> findAll() {
        String sql = "SELECT * FROM boletos";
        List<Boleto> boletos = jdbcTemplate.query(sql, new BoletoRowMapper());
        boletos.forEach(this::cargarRelaciones);
        return boletos;
    }

    @Override
    public List<Boleto> findByUsuarioId(Long usuarioId) {
        String sql = "SELECT * FROM boletos WHERE id_usuario = ?";
        List<Boleto> boletos = jdbcTemplate.query(sql, new BoletoRowMapper(), usuarioId);
        boletos.forEach(this::cargarRelaciones);
        return boletos;
    }

    @Override
    public List<Boleto> findByLugarId(Long lugarId) {
        String sql = "SELECT * FROM boletos WHERE id_lugar = ?";
        List<Boleto> boletos = jdbcTemplate.query(sql, new BoletoRowMapper(), lugarId);
        boletos.forEach(this::cargarRelaciones);
        return boletos;
    }

    @Override
    public List<Boleto> findByFechaBoleto(LocalDate fecha) {
        String sql = "SELECT * FROM boletos WHERE fecha_boleto = ?";
        List<Boleto> boletos = jdbcTemplate.query(sql, new BoletoRowMapper(), Date.valueOf(fecha));
        boletos.forEach(this::cargarRelaciones);
        return boletos;
    }

    private void cargarRelaciones(Boleto boleto) {
        if (boleto == null) return;

        if (boleto.getIdLugar() != null) {
            lugarDAO.findById(boleto.getIdLugar()).ifPresent(boleto::setLugar);
        }

        if (boleto.getIdUsuario() != null) {
            usuarioDAO.findById(boleto.getIdUsuario()).ifPresent(boleto::setUsuario);
        }
    }

    @Override
    public Boleto save(Boleto boleto) {
        if (boleto.getId_Boleto() == null) {
            return insert(boleto);
        } else {
            return update(boleto);
        }
    }

    private Boleto insert(Boleto boleto) {
        String sql = "INSERT INTO boletos (id_usuario, id_lugar, nombre_lugar, idioma_tour, " +
                "cantidad_adultos, cantidad_ninos, fecha_boleto, precio_total, estado_pago, " +
                "fecha_pago, codigo_transaccion, estado_boleto, fecha_uso) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id_boleto"});
            ps.setLong(1, boleto.getIdUsuario());
            ps.setLong(2, boleto.getIdLugar());
            ps.setString(3, boleto.getNombreLugar());
            ps.setString(4, boleto.getIdiomaTour() != null ? boleto.getIdiomaTour().name() : null);
            ps.setInt(5, boleto.getCantidadAdultos());
            ps.setInt(6, boleto.getCantidadNinos());
            ps.setDate(7, Date.valueOf(boleto.getFechaBoleto()));
            ps.setDouble(8, boleto.getTotal());
            ps.setString(9, boleto.getEstadoPago() != null ? boleto.getEstadoPago().name() : null);
            ps.setTimestamp(10, boleto.getFechaPago() != null ? Timestamp.valueOf(boleto.getFechaPago()) : null);
            ps.setString(11, boleto.getCodigoTransaccion());
            ps.setString(12, boleto.getEstadoBoleto() != null ? boleto.getEstadoBoleto().name() : EstadoBoleto.DISPONIBLE.name());
            ps.setDate(13, boleto.getFechaUso() != null ? Date.valueOf(boleto.getFechaUso()) : null);
            return ps;
        }, keyHolder);

        boleto.setId_Boleto(keyHolder.getKey().longValue());
        cargarRelaciones(boleto);
        return boleto;
    }

    private Boleto update(Boleto boleto) {
        String sql = "UPDATE boletos SET id_usuario = ?, id_lugar = ?, nombre_lugar = ?, " +
                "idioma_tour = ?, cantidad_adultos = ?, cantidad_ninos = ?, fecha_boleto = ?, " +
                "precio_total = ?, estado_pago = ?, fecha_pago = ?, codigo_transaccion = ?, " +
                "estado_boleto = ?, fecha_uso = ? WHERE id_boleto = ?";

        jdbcTemplate.update(sql,
                boleto.getIdUsuario(),
                boleto.getIdLugar(),
                boleto.getNombreLugar(),
                boleto.getIdiomaTour() != null ? boleto.getIdiomaTour().name() : null,
                boleto.getCantidadAdultos(),
                boleto.getCantidadNinos(),
                Date.valueOf(boleto.getFechaBoleto()),
                boleto.getTotal(),
                boleto.getEstadoPago() != null ? boleto.getEstadoPago().name() : null,
                boleto.getFechaPago() != null ? Timestamp.valueOf(boleto.getFechaPago()) : null,
                boleto.getCodigoTransaccion(),
                boleto.getEstadoBoleto() != null ? boleto.getEstadoBoleto().name() : null,
                boleto.getFechaUso() != null ? Date.valueOf(boleto.getFechaUso()) : null,
                boleto.getId_Boleto());

        cargarRelaciones(boleto);
        return boleto;
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM boletos WHERE id_boleto = ?";
        jdbcTemplate.update(sql, id);
    }

    private static class BoletoRowMapper implements RowMapper<Boleto> {
        @Override
        public Boleto mapRow(ResultSet rs, int rowNum) throws SQLException {
            Boleto boleto = new Boleto();
            boleto.setId_Boleto(rs.getLong("id_boleto"));
            boleto.setIdUsuario(rs.getLong("id_usuario"));
            boleto.setIdLugar(rs.getLong("id_lugar"));
            boleto.setNombreLugar(rs.getString("nombre_lugar"));

            String idiomaTour = rs.getString("idioma_tour");
            if (idiomaTour != null) {
                boleto.setIdiomaTour(IdiomaTour.valueOf(idiomaTour));
            }

            boleto.setCantidadAdultos(rs.getInt("cantidad_adultos"));
            boleto.setCantidadNinos(rs.getInt("cantidad_ninos"));

            Date fechaBoleto = rs.getDate("fecha_boleto");
            if (fechaBoleto != null) {
                boleto.setFechaBoleto(fechaBoleto.toLocalDate());
            }

            boleto.setTotal(rs.getDouble("total"));

            String estadoPago = rs.getString("estado_pago");
            if (estadoPago != null) {
                boleto.setEstadoPago(EstadoPago.valueOf(estadoPago));
            }

            Timestamp fechaPago = rs.getTimestamp("fecha_pago");
            if (fechaPago != null) {
                boleto.setFechaPago(fechaPago.toLocalDateTime());
            }

            boleto.setCodigoTransaccion(rs.getString("codigo_transaccion"));

            String estadoBoleto = rs.getString("estado_boleto");
            if (estadoBoleto != null) {
                boleto.setEstadoBoleto(EstadoBoleto.valueOf(estadoBoleto));
            }

            Date fechaUso = rs.getDate("fecha_uso");
            if (fechaUso != null) {
                boleto.setFechaUso(fechaUso.toLocalDate());
            }

            return boleto;
        }
    }
}
