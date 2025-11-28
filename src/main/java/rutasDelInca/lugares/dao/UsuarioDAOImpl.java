package rutasDelInca.lugares.dao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import rutasDelInca.lugares.model.RoleName;
import rutasDelInca.lugares.model.UserRole;
import rutasDelInca.lugares.model.Usuario;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.*;

@Repository
public class UsuarioDAOImpl implements UsuarioDAO {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public UsuarioDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Usuario> findById(Long id) {
        String sql = "SELECT * FROM usuarios WHERE id_usuario = ?";
        try {
            Usuario usuario = jdbcTemplate.queryForObject(sql, new UsuarioRowMapper(), id);
            cargarRoles(usuario);
            return Optional.of(usuario);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<Usuario> findByEmail(String email) {
        String sql = "SELECT * FROM usuarios WHERE email = ?";
        try {
            Usuario usuario = jdbcTemplate.queryForObject(sql, new UsuarioRowMapper(), email);
            cargarRoles(usuario);
            return Optional.of(usuario);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Usuario> findAll() {
        String sql = "SELECT * FROM usuarios";
        List<Usuario> usuarios = jdbcTemplate.query(sql, new UsuarioRowMapper());
        usuarios.forEach(this::cargarRoles);
        return usuarios;
    }

    @Override
    public Usuario save(Usuario usuario) {
        if (usuario.getIdUsuario() == null) {
            return insert(usuario);
        } else {
            return update(usuario);
        }
    }

    private Usuario insert(Usuario usuario) {
        String sql = "INSERT INTO usuarios (nombre, email, password, email_verificado, codigo_verificacion, expiracion_codigo) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id_usuario"}); // ✅ CORREGIDO
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getEmail());
            ps.setString(3, usuario.getPassword());
            ps.setBoolean(4, usuario.getEmailVerificado() != null ? usuario.getEmailVerificado() : false);
            ps.setString(5, usuario.getCodigoVerificacion());
            ps.setTimestamp(6, usuario.getExpiracionCodigo() != null ? 
                            Timestamp.valueOf(usuario.getExpiracionCodigo()) : null);
            return ps;
        }, keyHolder);
        
        usuario.setIdUsuario(keyHolder.getKey().longValue());
        
        // Guardar roles
        if (usuario.getRoles() != null && !usuario.getRoles().isEmpty()) {
            List<Long> roleIds = usuario.getRoles().stream()
                    .map(UserRole::getId)
                    .toList();
            saveRolesForUser(usuario.getIdUsuario(), roleIds);
        }
        
        return usuario;
    }

    private Usuario update(Usuario usuario) {
        String sql = "UPDATE usuarios SET nombre = ?, email = ?, password = ?, " +
                     "email_verificado = ?, codigo_verificacion = ?, expiracion_codigo = ? " +
                     "WHERE id_usuario = ?";
        
        jdbcTemplate.update(sql,
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getPassword(),
                usuario.getEmailVerificado(),
                usuario.getCodigoVerificacion(),
                usuario.getExpiracionCodigo() != null ? Timestamp.valueOf(usuario.getExpiracionCodigo()) : null,
                usuario.getIdUsuario());
        
        deleteRolesForUser(usuario.getIdUsuario());
        if (usuario.getRoles() != null && !usuario.getRoles().isEmpty()) {
            List<Long> roleIds = usuario.getRoles().stream()
                    .map(UserRole::getId)
                    .toList();
            saveRolesForUser(usuario.getIdUsuario(), roleIds);
        }
        
        return usuario;
    }

    @Override
    public void deleteById(Long id) {
        deleteRolesForUser(id);
        String sql = "DELETE FROM usuarios WHERE id_usuario = ?";
        jdbcTemplate.update(sql, id);
    }

    @Override
    public boolean existsByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE email = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email);
        return count != null && count > 0;
    }

    @Override
    public void saveRolesForUser(Long userId, List<Long> roleIds) {
        String sql = "INSERT INTO usuario_roles (usuario_id, role_id) VALUES (?, ?)";
        for (Long roleId : roleIds) {
            jdbcTemplate.update(sql, userId, roleId);
        }
    }

    @Override
    public void deleteRolesForUser(Long userId) {
        String sql = "DELETE FROM usuario_roles WHERE usuario_id = ?";
        jdbcTemplate.update(sql, userId);
    }

    private void cargarRoles(Usuario usuario) {
        String sql = "SELECT r.id, r.name FROM roles r " +
                     "JOIN usuario_roles ur ON r.id = ur.role_id " +
                     "WHERE ur.usuario_id = ?";
        
        List<UserRole> roles = jdbcTemplate.query(sql, new RoleRowMapper(), usuario.getIdUsuario());
        usuario.setRoles(new HashSet<>(roles));
    }

    private static class UsuarioRowMapper implements RowMapper<Usuario> {
        @Override
        public Usuario mapRow(ResultSet rs, int rowNum) throws SQLException {
            Usuario usuario = new Usuario();
            usuario.setIdUsuario(rs.getLong("id_usuario"));
            usuario.setNombre(rs.getString("nombre"));
            usuario.setEmail(rs.getString("email"));
            usuario.setPassword(rs.getString("password"));
            usuario.setEmailVerificado(rs.getBoolean("email_verificado"));
            usuario.setCodigoVerificacion(rs.getString("codigo_verificacion"));
            
            Timestamp expiracion = rs.getTimestamp("expiracion_codigo");
            if (expiracion != null) {
                usuario.setExpiracionCodigo(expiracion.toLocalDateTime());
            }
            return usuario;
        }
    }

    private static class RoleRowMapper implements RowMapper<UserRole> {
        @Override
        public UserRole mapRow(ResultSet rs, int rowNum) throws SQLException {
            UserRole role = new UserRole();
            role.setId(rs.getLong("id"));
            role.setName(RoleName.valueOf(rs.getString("name")));
            return role;
        }
    }
}