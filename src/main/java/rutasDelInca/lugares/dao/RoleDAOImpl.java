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

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class RoleDAOImpl implements RoleDAO {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public RoleDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<UserRole> findByName(RoleName name) {
        String sql = "SELECT * FROM roles WHERE name = ?";
        try {
            UserRole role = jdbcTemplate.queryForObject(sql, new RoleRowMapper(), name.name());
            return Optional.of(role);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<UserRole> findAll() {
        String sql = "SELECT * FROM roles";
        return jdbcTemplate.query(sql, new RoleRowMapper());
    }

    @Override
    public UserRole save(UserRole role) {
        if (role.getId() == null) {
            return insert(role);
        } else {
            return update(role);
        }
    }

    @Override
    public Optional<UserRole> findById(Long id) {
        String sql = "SELECT * FROM roles WHERE id = ?";
        try {
            UserRole role = jdbcTemplate.queryForObject(sql, new RoleRowMapper(), id);
            return Optional.of(role);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    private UserRole insert(UserRole role) {
        String sql = "INSERT INTO roles (name) VALUES (?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, role.getName().name());
            return ps;
        }, keyHolder);

        role.setId(keyHolder.getKey().longValue());
        return role;
    }

    private UserRole update(UserRole role) {
        String sql = "UPDATE roles SET name = ? WHERE id = ?";
        jdbcTemplate.update(sql, role.getName().name(), role.getId());
        return role;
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