package com.sms.model;

import java.io.Serializable;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;

/**
 * Model representing a student record in the MySQL `students` table.
 * Note: passwordHash must never be displayed in JSP views or placed into HttpSession.
 */
public class Student implements Serializable {

    private static final long serialVersionUID = 1L;

    private int studentId;
    private String studentName;
    private int age;
    private String gender;
    private String email;
    private String mobile;
    private String course;
    private String address;
    private String username;
    private String passwordHash;
    private Timestamp createdAt;

    public Student() {
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Formatted registration timestamp for clean display in JSP views.
     */
    public String getFormattedCreatedAt() {
        if (createdAt == null) {
            return "N/A";
        }
        return new SimpleDateFormat("dd MMM yyyy, hh:mm a").format(createdAt);
    }

    /**
     * Derives up to two uppercase initials from the student's name for avatar badges.
     */
    public String getInitials() {
        if (studentName == null || studentName.isBlank()) {
            return "ST";
        }
        String[] parts = studentName.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
    }

    /**
     * Intentionally omits passwordHash from toString() to prevent leakage in logs.
     */
    @Override
    public String toString() {
        return "Student{studentId=" + studentId + ", studentName='" + studentName
                + "', email='" + email + "', course='" + course
                + "', username='" + username + "'}";
    }
}
