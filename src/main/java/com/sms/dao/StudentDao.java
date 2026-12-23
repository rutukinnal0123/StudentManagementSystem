package com.sms.dao;

import com.sms.model.Student;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Data Access Object interface for CRUD, search, and statistics operations on `students`.
 */
public interface StudentDao {

    int insert(Student student);

    Optional<Student> findById(int studentId);

    Optional<Student> findByUsername(String username);

    List<Student> findAll();

    List<Student> search(String keyword, String course);

    List<Student> findRecent(int limit);

    List<String> findDistinctCourses();

    boolean existsByUsername(String username);

    boolean existsByUsernameExcludingId(String username, int excludeStudentId);

    boolean existsByEmail(String email);

    boolean existsByEmailExcludingId(String email, int excludeStudentId);

    boolean updateByAdmin(Student student, boolean updatePasswordHash);

    boolean updateContactInfo(int studentId, String mobile, String address);

    boolean deleteById(int studentId);

    int countAll();

    Map<String, Integer> countByGender();

    Map<String, Integer> countByCourse();
}
