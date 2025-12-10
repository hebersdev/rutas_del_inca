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
import java.time.format.DateTimeFormatter;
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
        String sql = "SELECT * FROM boletos WHERE id_usuario = ? ORDER BY id_boleto DESC";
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
        Lugar lugar = lugarDAO.findById(boleto.getIdLugar())
                .orElseThrow(() -> new RuntimeException("Lugar no encontrado para ID: " + boleto.getIdLugar()));
        String codigoTransaccion = "ORD-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) +
                "-" + java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        String sql = "INSERT INTO boletos (id_usuario, id_lugar, fecha_visita, num_adultos, num_ninos, " +
            "idioma, precio_total, estado, fecha_compra, codigo_transaccion, nombre_lugar) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id_boleto"});
            ps.setLong(1, boleto.getIdUsuario());
            ps.setLong(2, boleto.getIdLugar());
            ps.setDate(3, Date.valueOf(boleto.getFechaBoleto()));
            ps.setInt(4, boleto.getCantidadAdultos());
            ps.setInt(5, boleto.getCantidadNinos());
            ps.setString(6, boleto.getIdiomaTour() != null ? boleto.getIdiomaTour().name() : "ESPANOL");
            ps.setDouble(7, boleto.getTotal());
            ps.setString(8, "PAGADO");
            ps.setTimestamp(9, Timestamp.valueOf(java.time.LocalDateTime.now()));
            ps.setString(10, codigoTransaccion);
            ps.setString(11, lugar.getNombre());
            return ps;
        }, keyHolder);

        boleto.setId_Boleto(keyHolder.getKey().longValue());
        boleto.setCodigoTransaccion(codigoTransaccion);
        boleto.setNombreLugar(lugar.getNombre());
        cargarRelaciones(boleto);
        return boleto;
    }
    private Boleto update(Boleto boleto) {
        String sql = "UPDATE boletos SET id_usuario = ?, id_lugar = ?, fecha_visita = ?, " +
            "num_adultos = ?, num_ninos = ?, idioma = ?, precio_total = ?, estado = ?, " +
            "fecha_compra = ?, codigo_transaccion = ?, nombre_lugar = ?, estado_boleto = ?, fecha_uso = ? " +
            "WHERE id_boleto = ?";

        jdbcTemplate.update(sql,
                boleto.getIdUsuario(),
                boleto.getIdLugar(),
                Date.valueOf(boleto.getFechaBoleto()),
                boleto.getCantidadAdultos(),
                boleto.getCantidadNinos(),
                boleto.getIdiomaTour() != null ? boleto.getIdiomaTour().name() : "ESPANOL",
                boleto.getTotal(),
                boleto.getEstadoPago() != null ? boleto.getEstadoPago().name() : "PAGADO",
                boleto.getFechaPago() != null ? Timestamp.valueOf(boleto.getFechaPago()) : Timestamp.valueOf(java.time.LocalDateTime.now()),
                boleto.getCodigoTransaccion(),
                boleto.getNombreLugar(),
                boleto.getEstadoBoleto() != null ? boleto.getEstadoBoleto().name() : "DISPONIBLE",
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

            Date fechaVisita = rs.getDate("fecha_visita");
            if (fechaVisita != null) {
                boleto.setFechaBoleto(fechaVisita.toLocalDate());
            }

            boleto.setCantidadAdultos(rs.getInt("num_adultos"));
            boleto.setCantidadNinos(rs.getInt("num_ninos"));

            String idioma = rs.getString("idioma");
            if (idioma != null) {
                String idiomaNormalizado = idioma
                    .toUpperCase()
                    .replace("Á", "A")
                    .replace("É", "E")
                    .replace("Í", "I")
                    .replace("Ó", "O")
                    .replace("Ú", "U");
                
                try {
                    boleto.setIdiomaTour(IdiomaTour.valueOf(idiomaNormalizado));
                } catch (IllegalArgumentException e) {
                    boleto.setIdiomaTour(IdiomaTour.ESPANOL);
                }
            }

            boleto.setTotal(rs.getDouble("precio_total"));

            String estado = rs.getString("estado");
            if (estado != null) {
                boleto.setEstadoPago(EstadoPago.valueOf(estado));
            }

            Timestamp fechaCompra = rs.getTimestamp("fecha_compra");
            if (fechaCompra != null) {
                boleto.setFechaPago(fechaCompra.toLocalDateTime());
            }

            try {
                String codigoTransaccion = rs.getString("codigo_transaccion");
                boleto.setCodigoTransaccion(codigoTransaccion);
            } catch (SQLException e) {
                boleto.setCodigoTransaccion("ORD-" + boleto.getId_Boleto());
            }

            try {
                String nombreLugar = rs.getString("nombre_lugar");
                boleto.setNombreLugar(nombreLugar);
            } catch (SQLException e) {

            }

            try {
                String estadoBoleto = rs.getString("estado_boleto");
                if (estadoBoleto != null) {
                    boleto.setEstadoBoleto(EstadoBoleto.valueOf(estadoBoleto));
                }
            } catch (SQLException e) {
                boleto.setEstadoBoleto(EstadoBoleto.DISPONIBLE);
            }

            try {
                Date fechaUso = rs.getDate("fecha_uso");
                if (fechaUso != null) {
                    boleto.setFechaUso(fechaUso.toLocalDate());
                }
            } catch (SQLException e) {
            }

            return boleto;
        }
    }
}
