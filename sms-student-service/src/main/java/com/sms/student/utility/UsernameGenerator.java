// File: sms-student-service/src/main/java/com/sms/student/util/UsernameGenerator.java
package com.sms.student.utility;

public class UsernameGenerator {
    
    /**
     * Generates username from admission number
     * Format: STD{admission_number} or {admission_number}
     * 
     * @param admissionNumber Student's admission number
     * @return Generated username
     */
    public static String generateUsername(String admissionNumber) {
        if (admissionNumber == null || admissionNumber.isBlank()) {
            throw new IllegalArgumentException("Admission number cannot be empty");
        }
        
        // Remove any spaces and convert to lowercase
        String cleanAdmission = admissionNumber.trim().toLowerCase().replaceAll("\\s+", "");
        
        // If admission number doesn't start with alphabets, prefix with 'std'
        if (!cleanAdmission.matches("^[a-z].*")) {
            return "std" + cleanAdmission;
        }
        
        return cleanAdmission;
    }
    
    /**
     * Generates email from username
     * Format: {username}@students.{schooldomain}
     * 
     * @param username Generated username
     * @param schoolDomain School's domain (e.g., "greenwood.edu")
     * @return Generated email
     */
    public static String generateEmail(String username, String schoolDomain) {
        if (schoolDomain == null || schoolDomain.isBlank()) {
            schoolDomain = "school.edu";
        }
        return username + "@students." + schoolDomain;
    }
}