package com.sms.service;

import com.sms.dao.StudentDao;
import com.sms.model.Student;
import com.sms.model.StudentRegistrationForm;
import com.sms.util.PasswordEncoder;
import com.sms.util.ValidationUtil;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Map;
import java.util.Optional;

/**
 * Implementation of StudentService configured as a Spring Core bean via constructor injection.
 */
public class StudentServiceImpl implements StudentService {

    private final StudentDao studentDao;
    private final PasswordEncoder passwordEncoder;

    public StudentServiceImpl(StudentDao studentDao, PasswordEncoder passwordEncoder) {
        this.studentDao = studentDao;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public int registerStudent(StudentRegistrationForm form) {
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

        if (form.getConfirmPassword() == null || form.getConfirmPassword().isEmpty()) {
            errors.put("confirmPassword", "Please confirm your password.");
        } else if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword())) {
            errors.put("confirmPassword", "Passwords do not match.");
        }

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }

        String normalizedEmail = ValidationUtil.normalizeEmail(form.getEmail());
        String cleanUsername = ValidationUtil.trim(form.getUsername());

        if (studentDao.existsByUsername(cleanUsername)) {
            throw new DuplicateResourceException("username", "That username is already taken. Please choose another.");
        }
        if (studentDao.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("email", "An account with that email address already exists.");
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
            throw new DuplicateResourceException("username", "A student with that username or email already exists.");
        }
    }

    @Override
    public Optional<Student> authenticate(String username, String rawPassword) {
        String cleanUsername = ValidationUtil.trim(username);
        if (cleanUsername.isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            return Optional.empty();
        }
        Optional<Student> studentOpt = studentDao.findByUsername(cleanUsername);
        if (studentOpt.isEmpty()) {
            return Optional.empty();
        }
        Student student = studentOpt.get();
        if (!passwordEncoder.matches(rawPassword, student.getPasswordHash())) {
            return Optional.empty();
        }
        return Optional.of(student);
    }

    @Override
    public Optional<Student> getProfileBySessionId(int sessionStudentId) {
        if (sessionStudentId <= 0) {
            return Optional.empty();
        }
        return studentDao.findById(sessionStudentId);
    }

    @Override
    public void updateContactInfo(int sessionStudentId, String mobile, String address) {
        if (sessionStudentId <= 0) {
            throw new ResourceNotFoundException("Invalid authenticated student session.");
        }
        Map<String, String> errors = ValidationUtil.validateContactUpdate(mobile, address);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }

        boolean updated = studentDao.updateContactInfo(
                sessionStudentId,
                ValidationUtil.trim(mobile),
                ValidationUtil.trim(address)
        );
        if (!updated) {
            throw new ResourceNotFoundException("Your student profile could not be found.");
        }
    }
}
