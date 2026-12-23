package com.sms.dao;

import com.sms.model.Admin;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of AdminDao using Spring JdbcTemplate backed by PreparedStatements.
 * Receives JdbcTemplate through constructor injection from applicationContext.xml.
 */
public class JdbcAdminDao implements AdminDao {

    private static final String SELECT_BY_USERNAME =
            "SELECT admin_id, username, password_hash FROM admins WHERE LOWER(username) = LOWER(?)";

    private static final String SELECT_BY_ID =
            "SELECT admin_id, username, password_hash FROM admins WHERE admin_id = ?";

    private static final String COUNT_ADMINS =
            "SELECT COUNT(*) FROM admins";

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<Admin> ADMIN_ROW_MAPPER = new RowMapper<>() {
        @Override
        public Admin mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new Admin(
                    rs.getInt("admin_id"),
                    rs.getString("username"),
                    rs.getString("password_hash")
            );
        }
    };

    public JdbcAdminDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Admin> findByUsername(String username) {
        List<Admin> results = jdbcTemplate.query(SELECT_BY_USERNAME, ADMIN_ROW_MAPPER, username);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @Override
    public Optional<Admin> findById(int adminId) {
        List<Admin> results = jdbcTemplate.query(SELECT_BY_ID, ADMIN_ROW_MAPPER, adminId);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @Override
    public int countAdmins() {
        Integer count = jdbcTemplate.queryForObject(COUNT_ADMINS, Integer.class);
        return count == null ? 0 : count;
    }
}
