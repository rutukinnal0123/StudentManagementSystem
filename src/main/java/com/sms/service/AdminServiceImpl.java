package com.sms.service;

import com.sms.dao.AdminDao;
import com.sms.dao.StudentDao;
import com.sms.model.Admin;
import com.sms.model.DashboardStats;
import com.sms.model.Student;
import com.sms.model.StudentAdminForm;
import com.sms.util.PasswordEncoder;
import com.sms.util.ValidationUtil;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementation of AdminService configured as a Spring Core bean via constructor injection.
 */
public class AdminServiceImpl implements AdminService {

    private final AdminDao adminDao;
    private final StudentDao studentDao;
    private final PasswordEncoder passwordEncoder;

    public AdminServiceImpl(AdminDao adminDao, StudentDao studentDao, PasswordEncoder passwordEncoder) {
        this.adminDao = adminDao;
        this.studentDao = studentDao;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Optional<Admin> authenticate(String username, String rawPassword) {
        String cleanUsername = ValidationUtil.trim(username);
        if (cleanUsername.isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            return Optional.empty();
        }
        Optional<Admin> adminOpt = adminDao.findByUsername(cleanUsername);
        if (adminOpt.isEmpty()) {
            return Optional.empty();
        }
        Admin admin = adminOpt.get();
        if (!passwordEncoder.matches(rawPassword, admin.getPasswordHash())) {
            return Optional.empty();
        }
        return Optional.of(admin);
    }

    @Override
    public DashboardStats getDashboardStats() {
        int totalStudents = studentDao.countAll();
        Map<String, Integer> genderCounts = studentDao.countByGender();
        Map<String, Integer> courseCounts = studentDao.countByCourse();
        return new DashboardStats(totalStudents, courseCounts.size(), genderCounts, courseCounts);
    }

    @Override
    public List<Student> getRecentStudents(int limit) {
        return studentDao.findRecent(limit);
    }

    @Override
    public List<Student> getAllStudents() {
        return studentDao.findAll();
    }

    @Override
    public List<Student> searchStudents(String keyword, String course) {
        return studentDao.search(keyword, course);
    }

    @Override
    public List<String> getDistinctCourses() {
        return studentDao.findDistinctCourses();
    }

    @Override
    public Student getStudentById(int studentId) {
        return studentDao.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student record with ID #" + studentId + " was not found."));
    }

    @Override
    public int addStudent(StudentAdminForm form) {
        Map<String, String> errors = ValidationUtil.validateStudentProfileFields(
                form.getStudentName(),
                form.getAge(),
                form.getGender(),
                form.getEmail(),
                form.getMobile(),
                form.getCourse(),
                form.getAddress(),
                form.getUsername()
        );
        ValidationUtil.validatePassword(form.getPassword(), errors, "password");

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }

        String normalizedEmail = ValidationUtil.normalizeEmail(form.getEmail());
        String cleanUsername = ValidationUtil.trim(form.getUsername());

        if (studentDao.existsByUsername(cleanUsername)) {
            throw new DuplicateResourceException("username", "That username is already registered. Please choose another.");
        }
        if (studentDao.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("email", "That email address is already registered.");
        }

        Student student = new Student();
        student.setStudentName(ValidationUtil.trim(form.getStudentName()));
        student.setAge(ValidationUtil.parseAge(form.getAge()));
        student.setGender(ValidationUtil.trim(form.getGender()));
        student.setEmail(normalizedEmail);
        student.setMobile(ValidationUtil.trim(form.getMobile()));
        student.setCourse(ValidationUtil.trim(form.getCourse()));
        student.setAddress(ValidationUtil.trim(form.getAddress()));
        student.setUsername(cleanUsername);
        student.setPasswordHash(passwordEncoder.encode(form.getPassword()));

        try {
            return studentDao.insert(student);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateResourceException("username", "A student with the same username or email already exists.");
        }
    }

    @Override
    public void updateStudent(StudentAdminForm form) {
        if (form.getStudentId() == null || form.getStudentId() <= 0) {
            throw new ResourceNotFoundException("Invalid student ID for update.");
        }
        int studentId = form.getStudentId();
        // Ensure existing student record exists before updating
        getStudentById(studentId);

        Map<String, String> errors = ValidationUtil.validateStudentProfileFields(
                form.getStudentName(),
                form.getAge(),
                form.getGender(),
                form.getEmail(),
                form.getMobile(),
                form.getCourse(),
                form.getAddress(),
                form.getUsername()
        );

        boolean updatePassword = form.getPassword() != null && !form.getPassword().isEmpty();
        if (updatePassword) {
            ValidationUtil.validatePassword(form.getPassword(), errors, "password");
        }

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }

        String normalizedEmail = ValidationUtil.normalizeEmail(form.getEmail());
        String cleanUsername = ValidationUtil.trim(form.getUsername());

        if (studentDao.existsByUsernameExcludingId(cleanUsername, studentId)) {
            throw new DuplicateResourceException("username", "That username is already used by another student.");
        }
        if (studentDao.existsByEmailExcludingId(normalizedEmail, studentId)) {
            throw new DuplicateResourceException("email", "That email address is already used by another student.");
        }

        Student student = new Student();
        student.setStudentId(studentId);
        student.setStudentName(ValidationUtil.trim(form.getStudentName()));
        student.setAge(ValidationUtil.parseAge(form.getAge()));
        student.setGender(ValidationUtil.trim(form.getGender()));
        student.setEmail(normalizedEmail);
        student.setMobile(ValidationUtil.trim(form.getMobile()));
        student.setCourse(ValidationUtil.trim(form.getCourse()));
        student.setAddress(ValidationUtil.trim(form.getAddress()));
        student.setUsername(cleanUsername);
        if (updatePassword) {
            student.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        }

        try {
            boolean updated = studentDao.updateByAdmin(student, updatePassword);
            if (!updated) {
                throw new ResourceNotFoundException("Student record with ID #" + studentId + " was not found.");
            }
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateResourceException("username", "Another student already uses that username or email.");
        }
    }

    @Override
    public void deleteStudent(int studentId) {
        if (studentId <= 0) {
            throw new ResourceNotFoundException("Invalid student ID.");
        }
        boolean deleted = studentDao.deleteById(studentId);
        if (!deleted) {
            throw new ResourceNotFoundException("Student record with ID #" + studentId + " was not found.");
        }
    }
}
