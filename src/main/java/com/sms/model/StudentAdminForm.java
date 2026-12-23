package com.sms.model;

/**
 * Spring MVC @ModelAttribute form object used by AdminController for adding and editing students.
 * Uses String for age so non-numeric input produces a clean validation message rather than
 * a raw binding error. On edit, password is optional (blank keeps the existing BCrypt hash).
 */
public class StudentAdminForm {

    private Integer studentId;
    private String studentName;
    private String age;
    private String gender;
    private String email;
    private String mobile;
    private String course;
    private String address;
    private String username;
    private String password;

    public static StudentAdminForm fromStudent(Student student) {
        StudentAdminForm form = new StudentAdminForm();
        form.setStudentId(student.getStudentId());
        form.setStudentName(student.getStudentName());
        form.setAge(String.valueOf(student.getAge()));
        form.setGender(student.getGender());
        form.setEmail(student.getEmail());
        form.setMobile(student.getMobile());
        form.setCourse(student.getCourse());
        form.setAddress(student.getAddress());
        form.setUsername(student.getUsername());
        return form;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }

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

    public void clearPassword() {
        this.password = null;
    }
}
