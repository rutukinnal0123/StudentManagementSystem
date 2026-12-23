package com.sms.service;

import com.sms.model.Student;
import com.sms.model.StudentRegistrationForm;

import java.util.Optional;

/**
 * Service interface containing student registration, authentication, profile lookup,
 * and restricted contact-info update logic.
 */
public interface StudentService {

    int registerStudent(StudentRegistrationForm form);

    Optional<Student> authenticate(String username, String rawPassword);

    Optional<Student> getProfileBySessionId(int sessionStudentId);

    void updateContactInfo(int sessionStudentId, String mobile, String address);
}
