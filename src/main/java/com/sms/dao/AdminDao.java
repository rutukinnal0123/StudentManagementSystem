package com.sms.dao;

import com.sms.model.Admin;

import java.util.Optional;

/**
 * Data Access Object interface for administrator records stored in MySQL.
 */
public interface AdminDao {

    Optional<Admin> findByUsername(String username);

    Optional<Admin> findById(int adminId);

    int countAdmins();
}
