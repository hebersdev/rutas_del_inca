package rutasDelInca.lugares.dao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import rutasDelInca.lugares.model.*;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

/**
 * Implementación simplificada de LugarDAO usando JdbcTemplate
 * NOTA: Las colecciones (categorías, actividades, etc.) se manejan en tablas separadas
 */
@Repository
public class LugarDAOImpl implements LugarDAO {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public LugarDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Lugar> findById(Long id) {
        String sql = "SELECT * FROM lugares WHERE id = ?";
        try {
            Lugar lugar = jdbcTemplate.queryForObject(sql, new LugarRowMapper(), id);
            cargarColecciones(lugar);
            return Optional.of(lugar);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Lugar> findAll() {
        String sql = "SELECT * FROM lugares";
        List<Lugar> lugares = jdbcTemplate.query(sql, new LugarRowMapper());
        lugares.forEach(this::cargarColecciones);
        return lugares;
    }

    @Override
    public Lugar save(Lugar lugar) {
        if (lugar.getId_lugar() == null) {
            return insert(lugar);
        } else {
            return update(lugar);
        }
    }

    private Lugar insert(Lugar lugar) {
        String sql = "INSERT INTO lugares (nombre, descripcion, precio, duracion_tour, imagen_url, detalle, link_direccion, control_cupos, stock_adulto, stock_nino) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, lugar.getNombre());
            ps.setString(2, lugar.getDescripcion());
            ps.setDouble(3, lugar.getPrecio());
            ps.setInt(4, lugar.getDuracionTour());
            ps.setString(5, lugar.getImagenUrl());
            ps.setString(6, lugar.getDetalle());
            ps.setString(7, lugar.getLinkDireccion());
            ps.setBoolean(8, lugar.isControlCupos());
            ps.setInt(9, lugar.getStockAdulto());
            ps.setInt(10, lugar.getStockNino());
            return ps;
        }, keyHolder);
        
        lugar.setId_lugar(keyHolder.getKey().longValue());
        
        // Guardar colecciones
        guardarTodasLasColecciones(lugar);
        
        return lugar;
    }

    private Lugar update(Lugar lugar) {
        String sql = "UPDATE lugares SET nombre = ?, descripcion = ?, precio = ?, duracion_tour = ?, " +
                     "imagen_url = ?, detalle = ?, link_direccion = ?, control_cupos = ?, " +
                     "stock_adulto = ?, stock_nino = ? WHERE id = ?";
        
        jdbcTemplate.update(sql,
                lugar.getNombre(),
                lugar.getDescripcion(),
                lugar.getPrecio(),
                lugar.getDuracionTour(),
                lugar.getImagenUrl(),
                lugar.getDetalle(),
                lugar.getLinkDireccion(),
                lugar.isControlCupos(),
                lugar.getStockAdulto(),
                lugar.getStockNino(),
                lugar.getId_lugar());
        
        // Actualizar colecciones (eliminar y recrear)
        eliminarTodasLasColecciones(lugar.getId_lugar());
        guardarTodasLasColecciones(lugar);
        
        return lugar;
    }

    @Override
    public void deleteById(Long id) {
        eliminarTodasLasColecciones(id);
        String sql = "DELETE FROM lugares WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    private void guardarTodasLasColecciones(Lugar lugar) {
        Long lugarId = lugar.getId_lugar();
        
        // Categorías
        if (lugar.getCategoriaLugar() != null) {
            saveCategorias(lugarId, lugar.getCategoriaLugar().stream().map(Enum::name).toList());
        }
        
        // Actividades
        if (lugar.getActividadesLugar() != null) {
            saveActividades(lugarId, lugar.getActividadesLugar().stream().map(Enum::name).toList());
        }
        
        // Idiomas
        if (lugar.getIdiomasTour() != null) {
            saveIdiomas(lugarId, lugar.getIdiomasTour().stream().map(Enum::name).toList());
        }
        
        // Listas de String
        saveActividadesProgramadas(lugarId, lugar.getActividadesProgramadas());
        savePermitido(lugarId, lugar.getPermitido());
        saveNoPermitido(lugarId, lugar.getNoPermitido());
        saveNoAptoPara(lugarId, lugar.getNoAptoPara());
        saveIncluye(lugarId, lugar.getIncluye());
    }

    private void eliminarTodasLasColecciones(Long lugarId) {
        jdbcTemplate.update("DELETE FROM lugar_categorias WHERE lugar_id = ?", lugarId);
        jdbcTemplate.update("DELETE FROM lugar_actividades WHERE lugar_id = ?", lugarId);
        jdbcTemplate.update("DELETE FROM lugar_idiomas WHERE lugar_id = ?", lugarId);
        jdbcTemplate.update("DELETE FROM lugar_actividades_programadas WHERE lugar_id = ?", lugarId);
        jdbcTemplate.update("DELETE FROM lugar_permitido WHERE lugar_id = ?", lugarId);
        jdbcTemplate.update("DELETE FROM lugar_no_permitido WHERE lugar_id = ?", lugarId);
        jdbcTemplate.update("DELETE FROM lugar_no_apto_para WHERE lugar_id = ?", lugarId);
        jdbcTemplate.update("DELETE FROM lugar_incluye WHERE lugar_id = ?", lugarId);
    }

    @Override
    public void saveCategorias(Long lugarId, List<String> categorias) {
        String sql = "INSERT INTO lugar_categorias (lugar_id, categoria) VALUES (?, ?)";
        for (String categoria : categorias) {
            jdbcTemplate.update(sql, lugarId, categoria);
        }
    }

    @Override
    public void saveActividades(Long lugarId, List<String> actividades) {
        String sql = "INSERT INTO lugar_actividades (lugar_id, actividad) VALUES (?, ?)";
        for (String actividad : actividades) {
            jdbcTemplate.update(sql, lugarId, actividad);
        }
    }

    @Override
    public void saveIdiomas(Long lugarId, List<String> idiomas) {
        String sql = "INSERT INTO lugar_idiomas (lugar_id, idioma) VALUES (?, ?)";
        for (String idioma : idiomas) {
            jdbcTemplate.update(sql, lugarId, idioma);
        }
    }

    @Override
    public void saveActividadesProgramadas(Long lugarId, List<String> actividades) {
        String sql = "INSERT INTO lugar_actividades_programadas (lugar_id, actividad) VALUES (?, ?)";
        for (String actividad : actividades) {
            jdbcTemplate.update(sql, lugarId, actividad);
        }
    }

    @Override
    public void savePermitido(Long lugarId, List<String> items) {
        String sql = "INSERT INTO lugar_permitido (lugar_id, item) VALUES (?, ?)";
        for (String item : items) {
            jdbcTemplate.update(sql, lugarId, item);
        }
    }

    @Override
    public void saveNoPermitido(Long lugarId, List<String> items) {
        String sql = "INSERT INTO lugar_no_permitido (lugar_id, item) VALUES (?, ?)";
        for (String item : items) {
            jdbcTemplate.update(sql, lugarId, item);
        }
    }

    @Override
    public void saveNoAptoPara(Long lugarId, List<String> items) {
        String sql = "INSERT INTO lugar_no_apto_para (lugar_id, restriccion) VALUES (?, ?)";
        for (String item : items) {
            jdbcTemplate.update(sql, lugarId, item);
        }
    }

    @Override
    public void saveIncluye(Long lugarId, List<String> items) {
        String sql = "INSERT INTO lugar_incluye (lugar_id, detalle) VALUES (?, ?)";
        for (String item : items) {
            jdbcTemplate.update(sql, lugarId, item);
        }
    }

    private void cargarColecciones(Lugar lugar) {
        Long lugarId = lugar.getId_lugar();
        
        // Cargar categorías
        String sqlCat = "SELECT categoria FROM lugar_categorias WHERE lugar_id = ?";
        List<String> categorias = jdbcTemplate.queryForList(sqlCat, String.class, lugarId);
        lugar.setCategoriaLugar(categorias.stream().map(CategoriaLugar::valueOf).collect(java.util.stream.Collectors.toSet()));
        
        // Cargar actividades
        String sqlAct = "SELECT actividad FROM lugar_actividades WHERE lugar_id = ?";
        List<String> actividades = jdbcTemplate.queryForList(sqlAct, String.class, lugarId);
        lugar.setActividadesLugar(actividades.stream().map(ActividadesLugar::valueOf).collect(java.util.stream.Collectors.toSet()));
        
        // Cargar idiomas
        String sqlIdi = "SELECT idioma FROM lugar_idiomas WHERE lugar_id = ?";
        List<String> idiomas = jdbcTemplate.queryForList(sqlIdi, String.class, lugarId);
        lugar.setIdiomasTour(idiomas.stream().map(IdiomaTour::valueOf).collect(java.util.stream.Collectors.toSet()));
        
        // Cargar listas de String
        String sqlActProg = "SELECT actividad FROM lugar_actividades_programadas WHERE lugar_id = ?";
        lugar.setActividadesProgramadas(jdbcTemplate.queryForList(sqlActProg, String.class, lugarId));
        
        String sqlPerm = "SELECT item FROM lugar_permitido WHERE lugar_id = ?";
        lugar.setPermitido(jdbcTemplate.queryForList(sqlPerm, String.class, lugarId));
        
        String sqlNoPerm = "SELECT item FROM lugar_no_permitido WHERE lugar_id = ?";
        lugar.setNoPermitido(jdbcTemplate.queryForList(sqlNoPerm, String.class, lugarId));
        
        String sqlNoApto = "SELECT restriccion FROM lugar_no_apto_para WHERE lugar_id = ?";
        lugar.setNoAptoPara(jdbcTemplate.queryForList(sqlNoApto, String.class, lugarId));
        
        String sqlIncluye = "SELECT detalle FROM lugar_incluye WHERE lugar_id = ?";
        lugar.setIncluye(jdbcTemplate.queryForList(sqlIncluye, String.class, lugarId));
    }

    // RowMapper para Lugar
    private static class LugarRowMapper implements RowMapper<Lugar> {
        @Override
        public Lugar mapRow(ResultSet rs, int rowNum) throws SQLException {
            Lugar lugar = new Lugar();
            lugar.setId_lugar(rs.getLong("id"));
            lugar.setNombre(rs.getString("nombre"));
            lugar.setDescripcion(rs.getString("descripcion"));
            lugar.setPrecio(rs.getDouble("precio"));
            lugar.setDuracionTour(rs.getInt("duracion_tour"));
            lugar.setImagenUrl(rs.getString("imagen_url"));
            lugar.setDetalle(rs.getString("detalle"));
            lugar.setLinkDireccion(rs.getString("link_direccion"));
            lugar.setControlCupos(rs.getBoolean("control_cupos"));
            lugar.setStockAdulto(rs.getInt("stock_adulto"));
            lugar.setStockNino(rs.getInt("stock_nino"));
            return lugar;
        }
    }
}
