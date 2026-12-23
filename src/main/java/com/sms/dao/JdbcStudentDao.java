package com.sms.dao;

import com.sms.model.Student;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * JDBC implementation of StudentDao using Spring JdbcTemplate with parameterized
 * PreparedStatements to prevent SQL injection.
 * Receives JdbcTemplate through constructor injection from applicationContext.xml.
 */
public class JdbcStudentDao implements StudentDao {

    private static final String BASE_SELECT =
            "SELECT student_id, student_name, age, gender, email, mobile, course, address, "
                    + "username, password_hash, created_at FROM students ";

    private static final String INSERT_SQL =
            "INSERT INTO students (student_name, age, gender, email, mobile, course, address, "
                    + "username, password_hash) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String UPDATE_ADMIN_WITH_PASSWORD_SQL =
            "UPDATE students SET student_name = ?, age = ?, gender = ?, email = ?, mobile = ?, "
                    + "course = ?, address = ?, username = ?, password_hash = ? WHERE student_id = ?";

    private static final String UPDATE_ADMIN_WITHOUT_PASSWORD_SQL =
            "UPDATE students SET student_name = ?, age = ?, gender = ?, email = ?, mobile = ?, "
                    + "course = ?, address = ?, username = ? WHERE student_id = ?";

    private static final String UPDATE_CONTACT_ONLY_SQL =
            "UPDATE students SET mobile = ?, address = ? WHERE student_id = ?";

    private static final String DELETE_SQL =
            "DELETE FROM students WHERE student_id = ?";

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<Student> STUDENT_ROW_MAPPER = new RowMapper<>() {
        @Override
        public Student mapRow(ResultSet rs, int rowNum) throws SQLException {
            Student student = new Student();
            student.setStudentId(rs.getInt("student_id"));
            student.setStudentName(rs.getString("student_name"));
            student.setAge(rs.getInt("age"));
            student.setGender(rs.getString("gender"));
            student.setEmail(rs.getString("email"));
            student.setMobile(rs.getString("mobile"));
            student.setCourse(rs.getString("course"));
            student.setAddress(rs.getString("address"));
            student.setUsername(rs.getString("username"));
            student.setPasswordHash(rs.getString("password_hash"));
            student.setCreatedAt(rs.getTimestamp("created_at"));
            return student;
        }
    };

    public JdbcStudentDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int insert(Student student) {
        KeyHolder keyHolder = new GeneratedKeyHolder();

        // Explicit PreparedStatementCreator demonstrating JDBC generated primary key retrieval
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(INSERT_SQL, new String[]{"student_id"});
            ps.setString(1, student.getStudentName());
            ps.setInt(2, student.getAge());
            ps.setString(3, student.getGender());
            ps.setString(4, student.getEmail());
            ps.setString(5, student.getMobile());
            ps.setString(6, student.getCourse());
            ps.setString(7, student.getAddress());
            ps.setString(8, student.getUsername());
            ps.setString(9, student.getPasswordHash());
            return ps;
        }, keyHolder);

        Number generatedKey = extractGeneratedId(keyHolder);
        if (generatedKey == null) {
            throw new IllegalStateException("Failed to retrieve auto-generated student_id from database.");
        }
        int generatedId = generatedKey.intValue();
        student.setStudentId(generatedId);
        return generatedId;
    }

    private Number extractGeneratedId(KeyHolder keyHolder) {
        Map<String, Object> keys = keyHolder.getKeys();
        if (keys != null && keys.size() > 1) {
            for (Map.Entry<String, Object> entry : keys.entrySet()) {
                if ("student_id".equalsIgnoreCase(entry.getKey()) && entry.getValue() instanceof Number n) {
                    return n;
                }
            }
            return null;
        }
        return keyHolder.getKey();
    }

    @Override
    public Optional<Student> findById(int studentId) {
        List<Student> list = jdbcTemplate.query(BASE_SELECT + "WHERE student_id = ?", STUDENT_ROW_MAPPER, studentId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    @Override
    public Optional<Student> findByUsername(String username) {
        List<Student> list = jdbcTemplate.query(
                BASE_SELECT + "WHERE LOWER(username) = LOWER(?)", STUDENT_ROW_MAPPER, username);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    @Override
    public List<Student> findAll() {
        return jdbcTemplate.query(BASE_SELECT + "ORDER BY student_id DESC", STUDENT_ROW_MAPPER);
    }

    @Override
    public List<Student> search(String keyword, String course) {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            String trimmed = keyword.trim();
            String likePattern = "%" + trimmed.toLowerCase() + "%";
            Integer numericId = tryParsePositiveInt(trimmed);

            if (numericId != null) {
                sql.append("AND (student_id = ? OR LOWER(student_name) LIKE ? OR LOWER(email) LIKE ? "
                        + "OR LOWER(username) LIKE ? OR LOWER(mobile) LIKE ?) ");
                params.add(numericId);
            } else {
                sql.append("AND (LOWER(student_name) LIKE ? OR LOWER(email) LIKE ? "
                        + "OR LOWER(username) LIKE ? OR LOWER(mobile) LIKE ?) ");
            }
            params.add(likePattern);
            params.add(likePattern);
            params.add(likePattern);
            params.add(likePattern);
        }

        if (course != null && !course.isBlank()) {
            sql.append("AND course = ? ");
            params.add(course.trim());
        }

        sql.append("ORDER BY student_id DESC");
        return jdbcTemplate.query(sql.toString(), STUDENT_ROW_MAPPER, params.toArray());
    }

    @Override
    public List<Student> findRecent(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        return jdbcTemplate.query(
                BASE_SELECT + "ORDER BY created_at DESC, student_id DESC LIMIT ?",
                STUDENT_ROW_MAPPER,
                safeLimit
        );
    }

    @Override
    public List<String> findDistinctCourses() {
        return jdbcTemplate.queryForList(
                "SELECT DISTINCT course FROM students ORDER BY course ASC",
                String.class
        );
    }

    @Override
    public boolean existsByUsername(String username) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM students WHERE LOWER(username) = LOWER(?)",
                Integer.class,
                username
        );
        return count != null && count > 0;
    }

    @Override
    public boolean existsByUsernameExcludingId(String username, int excludeStudentId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM students WHERE LOWER(username) = LOWER(?) AND student_id <> ?",
                Integer.class,
                username,
                excludeStudentId
        );
        return count != null && count > 0;
    }

    @Override
    public boolean existsByEmail(String email) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM students WHERE LOWER(email) = LOWER(?)",
                Integer.class,
                email
        );
        return count != null && count > 0;
    }

    @Override
    public boolean existsByEmailExcludingId(String email, int excludeStudentId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM students WHERE LOWER(email) = LOWER(?) AND student_id <> ?",
                Integer.class,
                email,
                excludeStudentId
        );
        return count != null && count > 0;
    }

    @Override
    public boolean updateByAdmin(Student student, boolean updatePasswordHash) {
        int rows;
        if (updatePasswordHash) {
            rows = jdbcTemplate.update(
                    UPDATE_ADMIN_WITH_PASSWORD_SQL,
                    student.getStudentName(),
                    student.getAge(),
                    student.getGender(),
                    student.getEmail(),
                    student.getMobile(),
                    student.getCourse(),
                    student.getAddress(),
                    student.getUsername(),
                    student.getPasswordHash(),
                    student.getStudentId()
            );
        } else {
            rows = jdbcTemplate.update(
                    UPDATE_ADMIN_WITHOUT_PASSWORD_SQL,
                    student.getStudentName(),
                    student.getAge(),
                    student.getGender(),
                    student.getEmail(),
                    student.getMobile(),
                    student.getCourse(),
                    student.getAddress(),
                    student.getUsername(),
                    student.getStudentId()
            );
        }
        return rows > 0;
    }

    @Override
    public boolean updateContactInfo(int studentId, String mobile, String address) {
        // Strictly updates only permitted student-editable columns.
        int rows = jdbcTemplate.update(UPDATE_CONTACT_ONLY_SQL, mobile, address, studentId);
        return rows > 0;
    }

    @Override
    public boolean deleteById(int studentId) {
        int rows = jdbcTemplate.update(DELETE_SQL, studentId);
        return rows > 0;
    }

    @Override
    public int countAll() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM students", Integer.class);
        return count == null ? 0 : count;
    }

    @Override
    public Map<String, Integer> countByGender() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        jdbcTemplate.query(
                "SELECT gender, COUNT(*) AS total FROM students GROUP BY gender ORDER BY gender ASC",
                rs -> {
                    counts.put(rs.getString("gender"), rs.getInt("total"));
                }
        );
        return counts;
    }

    @Override
    public Map<String, Integer> countByCourse() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        jdbcTemplate.query(
                "SELECT course, COUNT(*) AS total FROM students GROUP BY course ORDER BY total DESC, course ASC",
                rs -> {
                    counts.put(rs.getString("course"), rs.getInt("total"));
                }
        );
        return counts;
    }

    private Integer tryParsePositiveInt(String text) {
        try {
            int val = Integer.parseInt(text);
            return val > 0 ? val : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
