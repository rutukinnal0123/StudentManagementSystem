package com.sms.util;

/**
 * Command-line helper to generate a BCrypt password hash for inserting
 * additional administrator accounts into the MySQL `admins` table.
 *
 * Usage:
 *   java -cp "target/StudentManagementSystem/WEB-INF/classes;target/StudentManagementSystem/WEB-INF/lib/*" \
 *        com.sms.util.AdminPasswordHashGenerator "YourStrongPassword"
 */
public final class AdminPasswordHashGenerator {

    private AdminPasswordHashGenerator() {
    }

    public static void main(String[] args) {
        if (args.length != 1 || args[0].isBlank()) {
            System.err.println("Usage: AdminPasswordHashGenerator <plainPassword>");
            System.exit(1);
        }
        PasswordEncoder encoder = new PasswordEncoder(10);
        String hash = encoder.encode(args[0]);
        System.out.println(hash);
    }
}
