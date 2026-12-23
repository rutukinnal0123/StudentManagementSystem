package com.sms.model;

/**
 * Restricted form-backing DTO used by StudentController for self-service profile updates.
 *
 * SECURITY: Intentionally contains ONLY `mobile` and `address`.
 * Protected fields (studentId, studentName, age, gender, email, course, username) do NOT
 * exist on this class, preventing HTTP parameter tampering / mass-assignment attacks.
 */
public class StudentProfileUpdateForm {

    private String mobile;
    private String address;

    public StudentProfileUpdateForm() {
    }

    public StudentProfileUpdateForm(String mobile, String address) {
        this.mobile = mobile;
        this.address = address;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
