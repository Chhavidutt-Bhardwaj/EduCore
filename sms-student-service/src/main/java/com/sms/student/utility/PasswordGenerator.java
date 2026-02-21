// File: sms-student-service/src/main/java/com/sms/student/util/PasswordGenerator.java
package com.sms.student.utility;

import java.security.SecureRandom;

public class PasswordGenerator {
    
    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final String SPECIAL = "@#$%";
    private static final String ALL_CHARS = UPPERCASE + LOWERCASE + DIGITS + SPECIAL;
    private static final SecureRandom RANDOM = new SecureRandom();
    
    /**
     * Generates a temporary password for new student accounts
     * Format: Student@YYYY (where YYYY is birth year)
     * 
     * @param dateOfBirth Student's date of birth
     * @return Generated temporary password
     */
    public static String generateTemporaryPassword(java.time.LocalDate dateOfBirth) {
        if (dateOfBirth != null) {
            return "Student@" + dateOfBirth.getYear();
        }
        return generateRandomPassword(8);
    }
    
    /**
     * Generates a random secure password
     * 
     * @param length Length of password (minimum 8)
     * @return Random password with mixed characters
     */
    public static String generateRandomPassword(int length) {
        if (length < 8) {
            length = 8;
        }
        
        StringBuilder password = new StringBuilder(length);
        
        // Ensure at least one character from each category
        password.append(UPPERCASE.charAt(RANDOM.nextInt(UPPERCASE.length())));
        password.append(LOWERCASE.charAt(RANDOM.nextInt(LOWERCASE.length())));
        password.append(DIGITS.charAt(RANDOM.nextInt(DIGITS.length())));
        password.append(SPECIAL.charAt(RANDOM.nextInt(SPECIAL.length())));
        
        // Fill the rest randomly
        for (int i = 4; i < length; i++) {
            password.append(ALL_CHARS.charAt(RANDOM.nextInt(ALL_CHARS.length())));
        }
        
        // Shuffle the password
        return shuffleString(password.toString());
    }
    
    private static String shuffleString(String input) {
        char[] characters = input.toCharArray();
        for (int i = characters.length - 1; i > 0; i--) {
            int j = RANDOM.nextInt(i + 1);
            char temp = characters[i];
            characters[i] = characters[j];
            characters[j] = temp;
        }
        return new String(characters);
    }
}