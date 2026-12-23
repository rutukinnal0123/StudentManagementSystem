package com.sms.service;

import com.sms.model.Admin;
import com.sms.model.DashboardStats;
import com.sms.model.Student;
import com.sms.model.StudentAdminForm;

import java.util.List;
import java.util.Optional;

/**
 * Service interface containing administrator authentication, dashboard statistics,
 * and full CRUD student management operations.
 */
public interface AdminService {

    Optional<Admin> authenticate(String username, String rawPassword);

    DashboardStats getDashboardStats();

    List<Student> getRecentStudents(int limit);

    List<Student> getAllStudents();

    List<Student> searchStudents(String keyword, String course);

    List<String> getDistinctCourses();

    Student getStudentById(int studentId);

    int addStudent(StudentAdminForm form);

    void updateStudent(StudentAdminForm form);

    void deleteStudent(int studentId);
}
