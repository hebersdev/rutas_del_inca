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

@Repository
public class LugarDAOImpl implements LugarDAO {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public LugarDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Lugar> findById(Long id) {
        String sql = "SELECT * FROM lugares WHERE id_lugar = ?";
        try {
            Lugar lugar = jdbcTemplate.queryForObject(sql, new LugarRowMapper(), id);
            cargarColecciones(lugar);
            return Optional.of(lugar);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<Lugar> findBySlug(String slug) {
        String sql = "SELECT * FROM lugares WHERE slug = ?";
        try {
            Lugar lugar = jdbcTemplate.queryForObject(sql, new LugarRowMapper(), slug);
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
        // Generar slug automáticamente si no existe
        if (lugar.getSlug() == null || lugar.getSlug().isEmpty()) {
            lugar.setSlug(generateSlug(lugar.getNombre()));
        }
        
        String sql = "INSERT INTO lugares (nombre, slug, descripcion, precio, duracion_tour, imagen_url, detalle, link_direccion, control_cupos, stock_adulto, stock_nino) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id_lugar"});
            ps.setString(1, lugar.getNombre());
            ps.setString(2, lugar.getSlug());
            ps.setString(3, lugar.getDescripcion());
            ps.setDouble(4, lugar.getPrecio());
            ps.setInt(5, lugar.getDuracionTour());
            ps.setString(6, lugar.getImagenUrl());
            ps.setString(7, lugar.getDetalle());
            ps.setString(8, lugar.getLinkDireccion());
            ps.setBoolean(9, lugar.isControlCupos());
            ps.setInt(10, lugar.getStockAdulto());
            ps.setInt(11, lugar.getStockNino());
            return ps;
        }, keyHolder);
        
        lugar.setId_lugar(keyHolder.getKey().longValue());
        
        guardarTodasLasColecciones(lugar);
        
        return lugar;
    }

    private Lugar update(Lugar lugar) {
        // Generar slug automáticamente si no existe
        if (lugar.getSlug() == null || lugar.getSlug().isEmpty()) {
            lugar.setSlug(generateSlug(lugar.getNombre()));
        }
        
        String sql = "UPDATE lugares SET nombre = ?, slug = ?, descripcion = ?, precio = ?, duracion_tour = ?, " +
                     "imagen_url = ?, detalle = ?, link_direccion = ?, control_cupos = ?, " +
                     "stock_adulto = ?, stock_nino = ? WHERE id_lugar = ?";
        
        jdbcTemplate.update(sql,
                lugar.getNombre(),
                lugar.getSlug(),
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
        
        eliminarTodasLasColecciones(lugar.getId_lugar());
        guardarTodasLasColecciones(lugar);
        
        return lugar;
    }

    @Override
    public void deleteById(Long id) {
        try {
            jdbcTemplate.update("DELETE FROM resenas WHERE id_lugar = ?", id);
            jdbcTemplate.update("DELETE FROM boletos WHERE id_lugar = ?", id);
            
            eliminarTodasLasColecciones(id);
            
            String sql = "DELETE FROM lugares WHERE id_lugar = ?";
            jdbcTemplate.update(sql, id);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("ERROR DE DEBUG V3: " + e.getMessage());
        }
    }

    private void guardarTodasLasColecciones(Lugar lugar) {
        Long lugarId = lugar.getId_lugar();
        
        if (lugar.getCategoriaLugar() != null) {
            saveCategorias(lugarId, lugar.getCategoriaLugar().stream().map(Enum::name).toList());
        }
        
        if (lugar.getActividadesLugar() != null) {
            saveActividades(lugarId, lugar.getActividadesLugar().stream().map(Enum::name).toList());
        }
        
        if (lugar.getIdiomasTour() != null) {
            saveIdiomas(lugarId, lugar.getIdiomasTour().stream().map(Enum::name).toList());
        }
        
        saveActividadesProgramadas(lugarId, lugar.getActividadesProgramadas());
        savePermitido(lugarId, lugar.getPermitido());
        saveNoPermitido(lugarId, lugar.getNoPermitido());
        saveNoAptoPara(lugarId, lugar.getNoAptoPara());
        saveIncluye(lugarId, lugar.getIncluye());
    }

    private void eliminarTodasLasColecciones(Long lugarId) {
        jdbcTemplate.update("DELETE FROM lugar_categorias WHERE id_lugar = ?", lugarId);
        jdbcTemplate.update("DELETE FROM lugar_actividades WHERE id_lugar = ?", lugarId);
        jdbcTemplate.update("DELETE FROM lugar_idiomas WHERE id_lugar = ?", lugarId);
        jdbcTemplate.update("DELETE FROM actividades_programadas WHERE id_lugar = ?", lugarId);
        jdbcTemplate.update("DELETE FROM permitido WHERE id_lugar = ?", lugarId);
        jdbcTemplate.update("DELETE FROM no_permitido WHERE id_lugar = ?", lugarId);
        jdbcTemplate.update("DELETE FROM no_apto_para WHERE id_lugar = ?", lugarId);
        jdbcTemplate.update("DELETE FROM incluye WHERE id_lugar = ?", lugarId);
    }

    @Override
    public void saveCategorias(Long lugarId, List<String> categorias) {
        String sql = "INSERT INTO lugar_categorias (id_lugar, categoria) VALUES (?, ?)";
        for (String categoria : categorias) {
            jdbcTemplate.update(sql, lugarId, categoria);
        }
    }

    @Override
    public void saveActividades(Long lugarId, List<String> actividades) {
        String sql = "INSERT INTO lugar_actividades (id_lugar, actividad) VALUES (?, ?)";
        for (String actividad : actividades) {
            jdbcTemplate.update(sql, lugarId, actividad);
        }
    }

    @Override
    public void saveIdiomas(Long lugarId, List<String> idiomas) {
        String sql = "INSERT INTO lugar_idiomas (id_lugar, idioma) VALUES (?, ?)";
        for (String idioma : idiomas) {
            jdbcTemplate.update(sql, lugarId, idioma);
        }
    }

    @Override
    public void saveActividadesProgramadas(Long lugarId, List<String> actividades) {
        String sql = "INSERT INTO actividades_programadas (id_lugar, actividad) VALUES (?, ?)";
        for (String actividad : actividades) {
            jdbcTemplate.update(sql, lugarId, actividad);
        }
    }

    @Override
    public void savePermitido(Long lugarId, List<String> items) {
        String sql = "INSERT INTO permitido (id_lugar, item) VALUES (?, ?)";
        for (String item : items) {
            jdbcTemplate.update(sql, lugarId, item);
        }
    }

    @Override
    public void saveNoPermitido(Long lugarId, List<String> items) {
        String sql = "INSERT INTO no_permitido (id_lugar, item) VALUES (?, ?)";
        for (String item : items) {
            jdbcTemplate.update(sql, lugarId, item);
        }
    }

    @Override
    public void saveNoAptoPara(Long lugarId, List<String> items) {
        String sql = "INSERT INTO no_apto_para (id_lugar, restriccion) VALUES (?, ?)";
        for (String item : items) {
            jdbcTemplate.update(sql, lugarId, item);
        }
    }

    @Override
    public void saveIncluye(Long lugarId, List<String> items) {
        String sql = "INSERT INTO incluye (id_lugar, item) VALUES (?, ?)";
        for (String item : items) {
            jdbcTemplate.update(sql, lugarId, item);
        }
    }

    /**
     * Genera un slug único a partir del nombre del lugar
     * Convierte a minúsculas, elimina tildes y caracteres especiales
     */
    private String generateSlug(String nombre) {
        if (nombre == null || nombre.isEmpty()) {
            return "";
        }
        
        return nombre
            .toLowerCase()
            .replaceAll("[áàäâ]", "a")
            .replaceAll("[éèëê]", "e")
            .replaceAll("[íìïî]", "i")
            .replaceAll("[óòöô]", "o")
            .replaceAll("[úùüû]", "u")
            .replaceAll("[ñ]", "n")
            .replaceAll("[^a-z0-9]+", "-")
            .replaceAll("^-|-$", "")
            .replaceAll("-+", "-");
    }
    
    private void cargarColecciones(Lugar lugar) {
        Long lugarId = lugar.getId_lugar();
        
        if (lugar.getCategoriaLugar() == null) lugar.setCategoriaLugar(new HashSet<>());
        if (lugar.getActividadesLugar() == null) lugar.setActividadesLugar(new HashSet<>());
        if (lugar.getIdiomasTour() == null) lugar.setIdiomasTour(new HashSet<>());
        if (lugar.getActividadesProgramadas() == null) lugar.setActividadesProgramadas(new ArrayList<>());
        if (lugar.getPermitido() == null) lugar.setPermitido(new ArrayList<>());
        if (lugar.getNoPermitido() == null) lugar.setNoPermitido(new ArrayList<>());
        if (lugar.getNoAptoPara() == null) lugar.setNoAptoPara(new ArrayList<>());
        if (lugar.getIncluye() == null) lugar.setIncluye(new ArrayList<>());
        
        try {
            String sqlCat = "SELECT categoria FROM lugar_categorias WHERE id_lugar = ?";
            List<String> categorias = jdbcTemplate.queryForList(sqlCat, String.class, lugarId);
            for (String categoria : categorias) {
                try {
                    lugar.getCategoriaLugar().add(CategoriaLugar.valueOf(categoria));
                } catch (IllegalArgumentException e) {
                }
            }
            
            String sqlAct = "SELECT actividad FROM lugar_actividades WHERE id_lugar = ?";
            List<String> actividades = jdbcTemplate.queryForList(sqlAct, String.class, lugarId);
            for (String actividad : actividades) {
                try {
                    lugar.getActividadesLugar().add(ActividadesLugar.valueOf(actividad));
                } catch (IllegalArgumentException e) {
                }
            }
            
            String sqlIdi = "SELECT idioma FROM lugar_idiomas WHERE id_lugar = ?";
            List<String> idiomas = jdbcTemplate.queryForList(sqlIdi, String.class, lugarId);
            for (String idioma : idiomas) {
                try {
                    lugar.getIdiomasTour().add(IdiomaTour.valueOf(idioma));
                } catch (IllegalArgumentException e) {
                }
            }
            
            try {
                lugar.setActividadesProgramadas(jdbcTemplate.queryForList(
                    "SELECT actividad FROM actividades_programadas WHERE id_lugar = ?", String.class, lugarId));
            } catch (Exception e) {
                lugar.setActividadesProgramadas(new ArrayList<>());
            }
            
            try {
                lugar.setPermitido(jdbcTemplate.queryForList(
                    "SELECT item FROM permitido WHERE id_lugar = ?", String.class, lugarId));
            } catch (Exception e) {
                lugar.setPermitido(new ArrayList<>());
            }
            
            try {
                lugar.setNoPermitido(jdbcTemplate.queryForList(
                    "SELECT item FROM no_permitido WHERE id_lugar = ?", String.class, lugarId));
            } catch (Exception e) {
                lugar.setNoPermitido(new ArrayList<>());
            }
            
            try {
                lugar.setNoAptoPara(jdbcTemplate.queryForList(
                    "SELECT restriccion FROM no_apto_para WHERE id_lugar = ?", String.class, lugarId));
            } catch (Exception e) {
                lugar.setNoAptoPara(new ArrayList<>());
            }
            
            try {
                lugar.setIncluye(jdbcTemplate.queryForList(
                    "SELECT item FROM incluye WHERE id_lugar = ?", String.class, lugarId));
            } catch (Exception e) {
                lugar.setIncluye(new ArrayList<>());
            }
            
        } catch (Exception e) {
        }
    }

    private static class LugarRowMapper implements RowMapper<Lugar> {
        @Override
        public Lugar mapRow(ResultSet rs, int rowNum) throws SQLException {
            Lugar lugar = new Lugar();
            lugar.setId_lugar(rs.getLong("id_lugar"));
            lugar.setNombre(rs.getString("nombre"));
            
            // Mapear slug con manejo seguro
            try {
                lugar.setSlug(rs.getString("slug"));
            } catch (SQLException e) {
                // Si la columna slug no existe aún, ignorar
            }
            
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