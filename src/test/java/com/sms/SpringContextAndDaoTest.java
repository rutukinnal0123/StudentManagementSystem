package com.sms;

import com.sms.dao.AdminDao;
import com.sms.dao.StudentDao;
import com.sms.model.Admin;
import com.sms.model.DashboardStats;
import com.sms.model.Student;
import com.sms.model.StudentAdminForm;
import com.sms.model.StudentRegistrationForm;
import com.sms.service.AdminService;
import com.sms.service.DuplicateResourceException;
import com.sms.service.ResourceNotFoundException;
import com.sms.service.StudentService;
import com.sms.util.PasswordEncoder;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test loading the real Spring Core XML context (applicationContext.xml)
 * backed by an in-memory H2 database in MySQL compatibility mode (test scope ONLY).
 */
class SpringContextAndDaoTest {

    private static ClassPathXmlApplicationContext context;
    private static DataSource dataSource;
    private static JdbcTemplate jdbcTemplate;
    private static PasswordEncoder passwordEncoder;
    private static AdminDao adminDao;
    private static StudentDao studentDao;
    private static AdminService adminService;
    private static StudentService studentService;

    @BeforeAll
    static void initSpringContext() {
        System.setProperty("db.driver", "org.h2.Driver");
        System.setProperty("db.url", "jdbc:h2:mem:sms_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
        System.setProperty("db.username", "sa");
        System.setProperty("db.password", "");

        context = new ClassPathXmlApplicationContext("applicationContext.xml");
        dataSource = context.getBean("dataSource", DataSource.class);
        jdbcTemplate = context.getBean("jdbcTemplate", JdbcTemplate.class);
        passwordEncoder = context.getBean("passwordEncoder", PasswordEncoder.class);
        adminDao = context.getBean("adminDao", AdminDao.class);
        studentDao = context.getBean("studentDao", StudentDao.class);
        adminService = context.getBean("adminService", AdminService.class);
        studentService = context.getBean("studentService", StudentService.class);
    }

    @AfterAll
    static void closeContext() {
        if (context != null) {
            context.close();
        }
        System.clearProperty("db.driver");
        System.clearProperty("db.url");
        System.clearProperty("db.username");
        System.clearProperty("db.password");
    }

    @BeforeEach
    void resetDatabase() {
        new ResourceDatabasePopulator(new ClassPathResource("test-schema.sql")).execute(dataSource);
        String adminHash = passwordEncoder.encode("Admin@123");
        jdbcTemplate.update("INSERT INTO admins (username, password_hash) VALUES (?, ?)", "admin", adminHash);
    }

    @Test
    void allSpringCoreBeansAreWired() {
        assertNotNull(dataSource);
        assertNotNull(jdbcTemplate);
        assertNotNull(passwordEncoder);
        assertEquals(10, passwordEncoder.getCostFactor());
        assertNotNull(adminDao);
        assertNotNull(studentDao);
        assertNotNull(adminService);
        assertNotNull(studentService);
    }

    @Test
    void bcryptPasswordHashingSaltsAndValidatesProperly() {
        String h1 = passwordEncoder.encode("Strong@123");
        String h2 = passwordEncoder.encode("Strong@123");
        assertNotEquals(h1, h2, "Each BCrypt hash must use a unique random salt");
        assertTrue(h1.startsWith("$2a$10$"));
        assertTrue(passwordEncoder.matches("Strong@123", h1));
        assertFalse(passwordEncoder.matches("Wrong@123", h1));
        assertFalse(passwordEncoder.matches("Strong@123", "not-a-bcrypt-hash"));

        // Verify the exact initial admin BCrypt hash shipped in database/student_management.sql
        String sqlAdminHash = "$2a$10$/HX6dNw8ziWIjmpa0hZHK.s5wzXAv0eeDgAgnSjMkLZOjR811dSmG";
        assertTrue(passwordEncoder.matches("Admin@123", sqlAdminHash));
    }

    @Test
    void adminAuthenticationAndSqlInjectionDefense() {
        Optional<Admin> valid = adminService.authenticate("admin", "Admin@123");
        assertTrue(valid.isPresent());
        assertEquals("admin", valid.get().getUsername());

        assertTrue(adminService.authenticate("admin", "Wrong@123").isEmpty());
        assertTrue(adminService.authenticate("' OR '1'='1", "' OR '1'='1").isEmpty());
        assertTrue(adminService.authenticate("admin'--", "anything").isEmpty());
        assertTrue(adminService.authenticate("ADMIN", "Admin@123").isPresent());
    }

    @Test
    void fullStudentRegistrationLoginUpdateAndDeleteLifecycle() {
        // 1. Register student
        StudentRegistrationForm reg = buildRegistrationForm("Aarav Sharma", "aarav.sharma", "aarav@example.edu");
        int studentId = studentService.registerStudent(reg);
        assertTrue(studentId > 0);

        // 2. Duplicate username and email blocked
        assertThrows(DuplicateResourceException.class,
                () -> studentService.registerStudent(buildRegistrationForm("Copy User", "aarav.sharma", "other@example.edu")));
        assertThrows(DuplicateResourceException.class,
                () -> studentService.registerStudent(buildRegistrationForm("Copy Email", "other.user", "aarav@example.edu")));

        // 3. Stored password is a BCrypt hash, never plaintext
        Student saved = studentDao.findById(studentId).orElseThrow();
        assertNotEquals("Student@123", saved.getPasswordHash());
        assertTrue(passwordEncoder.matches("Student@123", saved.getPasswordHash()));

        // 4. Student login + SQL injection rejected
        assertTrue(studentService.authenticate("aarav.sharma", "Student@123").isPresent());
        assertTrue(studentService.authenticate("aarav.sharma", "Wrong@123").isEmpty());
        assertTrue(studentService.authenticate("' OR 1=1 --", "Student@123").isEmpty());

        // 5. Student updates ONLY mobile and address
        studentService.updateContactInfo(studentId, "+91 9111222333", "42 New Hostel Block, Pune");
        Student afterSelfUpdate = studentService.getProfileBySessionId(studentId).orElseThrow();
        assertEquals("+91 9111222333", afterSelfUpdate.getMobile());
        assertEquals("42 New Hostel Block, Pune", afterSelfUpdate.getAddress());
        assertEquals("Aarav Sharma", afterSelfUpdate.getStudentName());
        assertEquals("aarav@example.edu", afterSelfUpdate.getEmail());
        assertEquals("BCA (Bachelor of Computer Applications)", afterSelfUpdate.getCourse());
        assertTrue(passwordEncoder.matches("Student@123", afterSelfUpdate.getPasswordHash()));

        // 6. Admin updates student WITHOUT changing password (blank password preserves existing hash)
        StudentAdminForm editForm = StudentAdminForm.fromStudent(afterSelfUpdate);
        editForm.setCourse("MCA (Master of Computer Applications)");
        editForm.setAge("22");
        editForm.setPassword("");
        adminService.updateStudent(editForm);

        Student afterAdminEdit = adminService.getStudentById(studentId);
        assertEquals("MCA (Master of Computer Applications)", afterAdminEdit.getCourse());
        assertEquals(22, afterAdminEdit.getAge());
        assertTrue(passwordEncoder.matches("Student@123", afterAdminEdit.getPasswordHash()),
                "Blank password on admin edit must keep existing hash");

        // 7. Admin resets password
        editForm.setPassword("ResetPass@99");
        adminService.updateStudent(editForm);
        assertTrue(studentService.authenticate("aarav.sharma", "ResetPass@99").isPresent());
        assertTrue(studentService.authenticate("aarav.sharma", "Student@123").isEmpty());

        // 8. Admin search & dashboard statistics
        StudentAdminForm second = new StudentAdminForm();
        second.setStudentName("Diya Patel");
        second.setAge("20");
        second.setGender("Female");
        second.setEmail("diya@example.edu");
        second.setMobile("9876501234");
        second.setCourse("B.Sc Computer Science");
        second.setAddress("12 River Road, Ahmedabad");
        second.setUsername("diya.patel");
        second.setPassword("DiyaPass@1");
        int secondId = adminService.addStudent(second);

        DashboardStats stats = adminService.getDashboardStats();
        assertEquals(2, stats.getTotalStudents());
        assertEquals(2, stats.getTotalCourses());
        assertEquals(1, stats.getMaleCount());
        assertEquals(1, stats.getFemaleCount());

        List<Student> searchResult = adminService.searchStudents("diya", "");
        assertEquals(1, searchResult.size());
        assertEquals(secondId, searchResult.get(0).getStudentId());

        List<Student> byIdSearch = adminService.searchStudents(String.valueOf(studentId), "");
        assertTrue(byIdSearch.stream().anyMatch(s -> s.getStudentId() == studentId),
                "Numeric search must include the matching student_id");

        List<Student> byMobileSearch = adminService.searchStudents("987650", "");
        assertEquals(1, byMobileSearch.size());
        assertEquals(secondId, byMobileSearch.get(0).getStudentId());

        List<Student> sqlInjectSearch = adminService.searchStudents("' OR '1'='1", "");
        assertTrue(sqlInjectSearch.isEmpty(), "SQL injection payload must be treated as literal search text");

        // 9. Delete student
        adminService.deleteStudent(studentId);
        assertEquals(1, adminService.getDashboardStats().getTotalStudents());
        assertThrows(ResourceNotFoundException.class, () -> adminService.getStudentById(studentId));
        assertThrows(ResourceNotFoundException.class, () -> adminService.deleteStudent(studentId));
    }

    private StudentRegistrationForm buildRegistrationForm(String name, String username, String email) {
        StudentRegistrationForm form = new StudentRegistrationForm();
        form.setStudentName(name);
        form.setAge("20");
        form.setGender("Male");
        form.setEmail(email);
        form.setMobile("+91 9876543210");
        form.setCourse("BCA (Bachelor of Computer Applications)");
        form.setAddress("101 Campus Avenue, Bengaluru");
        form.setUsername(username);
        form.setPassword("Student@123");
        form.setConfirmPassword("Student@123");
        return form;
    }
}
