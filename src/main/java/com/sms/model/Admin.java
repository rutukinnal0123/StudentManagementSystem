package com.sms.model;

import java.io.Serializable;

/**
 * Model representing an administrator record in the MySQL `admins` table.
 * Note: passwordHash is used only during authentication inside the service layer
 * and is never exposed to JSP views or stored in HttpSession.
 */
public class Admin implements Serializable {

    private static final long serialVersionUID = 1L;

    private int adminId;
    private String username;
    private String passwordHash;

    public Admin() {
    }

    public Admin(int adminId, String username, String passwordHash) {
        this.adminId = adminId;
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public int getAdminId() {
        return adminId;
    }

    public void setAdminId(int adminId) {
        this.adminId = adminId;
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

    /**
     * Intentionally omits passwordHash from toString() to prevent accidental leakage in logs.
     */
    @Override
    public String toString() {
        return "Admin{adminId=" + adminId + ", username='" + username + "'}";
    }
}
