package com.sms.model;

/**
 * Form-backing object for public student self-registration handled by RegisterServlet.
 * Separates raw HTTP form inputs (including String age and confirmPassword) from the domain model.
 */
public class StudentRegistrationForm {

    private String studentName;
    private String age;
    private String gender;
    private String email;
    private String mobile;
    private String course;
    private String address;
    private String username;
    private String password;
    private String confirmPassword;

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getAge() {
        return age;
    }

    public void setAge(String age) {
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    /**
     * Clears sensitive password fields before re-rendering a form after validation errors.
     */
    public void clearPasswords() {
        this.password = null;
        this.confirmPassword = null;
    }
}
