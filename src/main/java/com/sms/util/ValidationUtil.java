package com.sms.util;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Centralized server-side input validation helper shared across Student and Admin flows.
 * Client-side HTML5/JS validation improves UX, while this class enforces the actual rules.
 */
public final class ValidationUtil {

    public static final int MIN_AGE = 15;
    public static final int MAX_AGE = 100;
    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final int MAX_PASSWORD_BYTES = 72; // BCrypt effective input limit

    public static final Set<String> ALLOWED_GENDERS = Set.of("Male", "Female", "Other");

    public static final List<String> STANDARD_COURSES = Collections.unmodifiableList(Arrays.asList(
            "BCA (Bachelor of Computer Applications)",
            "B.Sc Computer Science",
            "B.Tech Computer Science & Engineering",
            "B.Tech Information Technology",
            "MCA (Master of Computer Applications)",
            "M.Sc Information Technology",
            "BBA (Bachelor of Business Administration)",
            "B.Com (Bachelor of Commerce)",
            "BA (Bachelor of Arts)"
    ));

    private static final Pattern NAME_PATTERN = Pattern.compile("^[\\p{L}][\\p{L}\\s.'-]{1,99}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,20}$");
    private static final Pattern MOBILE_ALLOWED_CHARS = Pattern.compile("^\\+?[0-9\\s-]{7,20}$");
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9._-]{4,50}$");
    private static final Pattern UPPERCASE_PATTERN = Pattern.compile("[A-Z]");
    private static final Pattern LOWERCASE_PATTERN = Pattern.compile("[a-z]");
    private static final Pattern DIGIT_PATTERN = Pattern.compile("[0-9]");
    private static final Pattern SPECIAL_PATTERN = Pattern.compile("[^A-Za-z0-9\\s]");

    private ValidationUtil() {
    }

    public static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    public static String normalizeEmail(String email) {
        return trim(email).toLowerCase();
    }

    public static Map<String, String> validateStudentProfileFields(String studentName,
                                                                   String ageStr,
                                                                   String gender,
                                                                   String email,
                                                                   String mobile,
                                                                   String course,
                                                                   String address,
                                                                   String username) {
        Map<String, String> errors = new LinkedHashMap<>();

        String cleanName = trim(studentName);
        if (cleanName.isEmpty()) {
            errors.put("studentName", "Full name is required.");
        } else if (!NAME_PATTERN.matcher(cleanName).matches()) {
            errors.put("studentName", "Name must be 2 to 100 characters and contain only letters, spaces, dots, hyphens, or apostrophes.");
        }

        validateAge(ageStr, errors);

        String cleanGender = trim(gender);
        if (!ALLOWED_GENDERS.contains(cleanGender)) {
            errors.put("gender", "Please select a valid gender (Male, Female, or Other).");
        }

        String cleanEmail = normalizeEmail(email);
        if (cleanEmail.isEmpty()) {
            errors.put("email", "Email address is required.");
        } else if (cleanEmail.length() > 120 || !EMAIL_PATTERN.matcher(cleanEmail).matches()) {
            errors.put("email", "Please enter a valid email address (max 120 characters).");
        }

        validateMobile(mobile, errors);

        String cleanCourse = trim(course);
        if (cleanCourse.isEmpty()) {
            errors.put("course", "Course is required.");
        } else if (cleanCourse.length() < 2 || cleanCourse.length() > 100) {
            errors.put("course", "Course name must be between 2 and 100 characters.");
        }

        validateAddress(address, errors);

        String cleanUsername = trim(username);
        if (cleanUsername.isEmpty()) {
            errors.put("username", "Username is required.");
        } else if (!USERNAME_PATTERN.matcher(cleanUsername).matches()) {
            errors.put("username", "Username must be 4 to 50 characters (letters, numbers, dot, underscore, or hyphen).");
        }

        return errors;
    }

    public static Integer validateAge(String ageStr, Map<String, String> errors) {
        String cleanAge = trim(ageStr);
        if (cleanAge.isEmpty()) {
            errors.put("age", "Age is required.");
            return null;
        }
        try {
            int age = Integer.parseInt(cleanAge);
            if (age < MIN_AGE || age > MAX_AGE) {
                errors.put("age", "Age must be between " + MIN_AGE + " and " + MAX_AGE + ".");
                return null;
            }
            return age;
        } catch (NumberFormatException ex) {
            errors.put("age", "Age must be a valid whole number.");
            return null;
        }
    }

    public static void validateMobile(String mobile, Map<String, String> errors) {
        String cleanMobile = trim(mobile);
        if (cleanMobile.isEmpty()) {
            errors.put("mobile", "Mobile number is required.");
            return;
        }
        if (!MOBILE_ALLOWED_CHARS.matcher(cleanMobile).matches()) {
            errors.put("mobile", "Mobile number may contain only digits, spaces, hyphens, and an optional leading '+'.");
            return;
        }
        String digitsOnly = cleanMobile.replaceAll("\\D", "");
        if (digitsOnly.length() < 10 || digitsOnly.length() > 15) {
            errors.put("mobile", "Mobile number must contain between 10 and 15 digits.");
        }
    }

    public static void validateAddress(String address, Map<String, String> errors) {
        String cleanAddress = trim(address);
        if (cleanAddress.isEmpty()) {
            errors.put("address", "Address is required.");
        } else if (cleanAddress.length() < 5 || cleanAddress.length() > 500) {
            errors.put("address", "Address must be between 5 and 500 characters.");
        }
    }

    public static void validatePassword(String password, Map<String, String> errors, String fieldName) {
        if (password == null || password.isEmpty()) {
            errors.put(fieldName, "Password is required.");
            return;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            errors.put(fieldName, "Password must be at least " + MIN_PASSWORD_LENGTH + " characters long.");
            return;
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            errors.put(fieldName, "Password must not exceed " + MAX_PASSWORD_BYTES + " bytes.");
            return;
        }
        if (!UPPERCASE_PATTERN.matcher(password).find()
                || !LOWERCASE_PATTERN.matcher(password).find()
                || !DIGIT_PATTERN.matcher(password).find()
                || !SPECIAL_PATTERN.matcher(password).find()) {
            errors.put(fieldName, "Password must include at least one uppercase letter, one lowercase letter, one number, and one special character.");
        }
    }

    public static Map<String, String> validateContactUpdate(String mobile, String address) {
        Map<String, String> errors = new LinkedHashMap<>();
        validateMobile(mobile, errors);
        validateAddress(address, errors);
        return errors;
    }

    public static int parseAge(String ageStr) {
        return Integer.parseInt(trim(ageStr));
    }
}
