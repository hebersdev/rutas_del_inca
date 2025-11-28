package rutasDelInca.lugares.dao;

import rutasDelInca.lugares.model.UserRole;
import rutasDelInca.lugares.model.RoleName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class RoleDAOImpl implements RoleDAO {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<UserRole> roleRowMapper = new RowMapper<UserRole>() {
        @Override
        public UserRole mapRow(ResultSet rs, int rowNum) throws SQLException {
            UserRole role = new UserRole();
            role.setId(rs.getLong("id"));
            role.setName(RoleName.valueOf(rs.getString("name")));
            return role;
        }
    };

    @Override
    public Optional<UserRole> findByName(RoleName name) {
        String sql = "SELECT * FROM roles WHERE name = ?";
        try {
            UserRole role = jdbcTemplate.queryForObject(sql, roleRowMapper, name.name());
            return Optional.ofNullable(role);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public boolean existsByName(RoleName name) {
        String sql = "SELECT COUNT(*) FROM roles WHERE name = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, name.name());
        return count != null && count > 0;
    }

    @Override
    public List<UserRole> findAll() {
        String sql = "SELECT * FROM roles";
        return jdbcTemplate.query(sql, roleRowMapper);
    }

    @Override
    public UserRole save(UserRole role) {
        if (role.getId() == null) {
            // INSERT
            String sql = "INSERT INTO roles (name) VALUES (?)";
            KeyHolder keyHolder = new GeneratedKeyHolder();
            
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, role.getName().name());
                return ps;
            }, keyHolder);
            
            if (keyHolder.getKey() != null) {
                role.setId(keyHolder.getKey().longValue());
            }
        } else {
            // UPDATE
            String sql = "UPDATE roles SET name = ? WHERE id = ?";
            jdbcTemplate.update(sql, role.getName().name(), role.getId());
        }
        return role;
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM roles WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }
}