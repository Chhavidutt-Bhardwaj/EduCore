// File: sms-user-service/src/main/java/com/sms/user/service/EmailService.java
package com.sms.user.service;

public interface EmailService {
    void sendVerificationEmail(String to, String token);
    void sendPasswordResetEmail(String to, String token);
    void sendSchoolOnboardingEmail(String to, String schoolName, String subdomain, String username, String password);
}