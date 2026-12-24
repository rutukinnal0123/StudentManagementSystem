package com.sms;

import com.sms.dao.StudentDao;
import com.sms.model.StudentRegistrationForm;
import com.sms.service.StudentServiceImpl;
import com.sms.service.ValidationException;
import com.sms.util.PasswordEncoder;
import com.sms.util.ValidationUtil;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ServiceAndValidationTest {

    @Test
    void validationCatchesInvalidStudentFields() {
        Map<String, String> errors = ValidationUtil.validateStudentProfileFields(
                "1",
                "12",
                "Unknown",
                "bad-email",
                "12345",
                "",
                "ab",
                "a b"
        );
        assertTrue(errors.containsKey("studentName"));
        assertTrue(errors.containsKey("age"));
        assertTrue(errors.containsKey("gender"));
        assertTrue(errors.containsKey("email"));
        assertTrue(errors.containsKey("mobile"));
        assertTrue(errors.containsKey("course"));
        assertTrue(errors.containsKey("address"));
        assertTrue(errors.containsKey("username"));
    }

    @Test
    void validationAcceptsValidFieldsAndRejectsNonNumericAge() {
        Map<String, String> valid = ValidationUtil.validateStudentProfileFields(
                "Ananya O'Connor-Rao",
                "19",
                "Female",
                "Ananya.Rao@College.Edu",
                "+91 98765-43210",
                "B.Tech Computer Science & Engineering",
                "22B Academic Enclave, Chennai",
                "ananya.rao_22"
        );
        assertTrue(valid.isEmpty(), () -> "Expected no errors, got: " + valid);

        Map<String, String> nonNumericAge = ValidationUtil.validateContactUpdate("9876543210", "Valid street address");
        assertTrue(nonNumericAge.isEmpty());

        StudentDao mockDao = mock(StudentDao.class);
        StudentServiceImpl service = new StudentServiceImpl(mockDao, new PasswordEncoder(4));

        StudentRegistrationForm badForm = new StudentRegistrationForm();
        badForm.setStudentName("Valid Name");
        badForm.setAge("twenty");
        badForm.setGender("Male");
        badForm.setEmail("valid@example.com");
        badForm.setMobile("9876543210");
        badForm.setCourse("BCA");
        badForm.setAddress("123 Main Street");
        badForm.setUsername("validuser");
        badForm.setPassword("weakpass");
        badForm.setConfirmPassword("different");

        ValidationException ex = assertThrows(ValidationException.class, () -> service.registerStudent(badForm));
        assertTrue(ex.getFieldErrors().containsKey("age"));
        assertTrue(ex.getFieldErrors().containsKey("password"));
        assertTrue(ex.getFieldErrors().containsKey("confirmPassword"));
        verifyNoInteractions(mockDao);
    }

    @Test
    void contactUpdateValidationRejectsBadMobileOrShortAddress() {
        Map<String, String> errors = ValidationUtil.validateContactUpdate("abc123", "Hi");
        assertTrue(errors.containsKey("mobile"));
        assertTrue(errors.containsKey("address"));
    }
}
