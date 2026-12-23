package com.sms.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Aggregated statistics displayed on the Admin Dashboard.
 * All metrics are calculated dynamically from live MySQL queries.
 */
public class DashboardStats {

    private final int totalStudents;
    private final int totalCourses;
    private final Map<String, Integer> genderCounts;
    private final Map<String, Integer> courseCounts;

    public DashboardStats(int totalStudents,
                          int totalCourses,
                          Map<String, Integer> genderCounts,
                          Map<String, Integer> courseCounts) {
        this.totalStudents = totalStudents;
        this.totalCourses = totalCourses;
        this.genderCounts = Collections.unmodifiableMap(new LinkedHashMap<>(genderCounts));
        this.courseCounts = Collections.unmodifiableMap(new LinkedHashMap<>(courseCounts));
    }

    public int getTotalStudents() {
        return totalStudents;
    }

    public int getTotalCourses() {
        return totalCourses;
    }

    public Map<String, Integer> getGenderCounts() {
        return genderCounts;
    }

    public Map<String, Integer> getCourseCounts() {
        return courseCounts;
    }

    public int getMaleCount() {
        return genderCounts.getOrDefault("Male", 0);
    }

    public int getFemaleCount() {
        return genderCounts.getOrDefault("Female", 0);
    }

    public int getOtherGenderCount() {
        return genderCounts.getOrDefault("Other", 0);
    }
}
