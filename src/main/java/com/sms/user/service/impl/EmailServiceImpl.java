package com.sms.user.service.impl;

import com.sms.user.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {
    
    private final JavaMailSender mailSender;
    
    @Value("${app.email.from}")
    private String fromEmail;
    
    @Value("${app.frontend.url}")
    private String frontendUrl;
    
    @Override
    @Async
    public void sendVerificationEmail(String to, String token) {
        log.info("==> Sending verification email to: {}", to);
        
        String subject = "Email Verification - SMS";
        String verificationUrl = frontendUrl + "/verify-email?token=" + token;
        
        String htmlContent = String.format("""
            <html>
            <body>
                <h2>Email Verification</h2>
                <p>Thank you for registering with our School Management System.</p>
                <p>Please click the link below to verify your email address:</p>
                <p><a href="%s">Verify Email</a></p>
                <p>This link will expire in 24 hours.</p>
                <p>If you didn't create an account, please ignore this email.</p>
                <br>
                <p>Best regards,<br>SMS Team</p>
            </body>
            </html>
            """, verificationUrl);
        
        sendHtmlEmail(to, subject, htmlContent);
        
        log.info("<== Verification email sent to: {}", to);
    }
    
    @Override
    @Async
    public void sendPasswordResetEmail(String to, String token) {
        log.info("==> Sending password reset email to: {}", to);
        
        String subject = "Password Reset Request - SMS";
        String resetUrl = frontendUrl + "/reset-password?token=" + token;
        
        String htmlContent = String.format("""
            <html>
            <body>
                <h2>Password Reset Request</h2>
                <p>We received a request to reset your password.</p>
                <p>Please click the link below to reset your password:</p>
                <p><a href="%s">Reset Password</a></p>
                <p>This link will expire in 24 hours.</p>
                <p>If you didn't request a password reset, please ignore this email.</p>
                <br>
                <p>Best regards,<br>SMS Team</p>
            </body>
            </html>
            """, resetUrl);
        
        sendHtmlEmail(to, subject, htmlContent);
        
        log.info("<== Password reset email sent to: {}", to);
    }
    
    @Override
    @Async
    public void sendSchoolOnboardingEmail(String to, String schoolName, String subdomain, 
                                          String username, String password) {
        log.info("==> Sending school onboarding email to: {}", to);
        
        String subject = "Welcome to SMS - " + schoolName;
        String loginUrl = "https://" + subdomain + ".sms.com/login";
        
        String htmlContent = String.format("""
            <html>
            <body>
                <h2>Welcome to School Management System!</h2>
                <p>Congratulations! Your school <strong>%s</strong> has been successfully onboarded.</p>
                <h3>Login Credentials:</h3>
                <p><strong>Portal URL:</strong> <a href="%s">%s</a></p>
                <p><strong>Username:</strong> %s</p>
                <p><strong>Temporary Password:</strong> %s</p>
                <p style="color: red;"><strong>Important:</strong> Please change your password after first login.</p>
                <h3>Trial Period:</h3>
                <p>You have 30 days of free trial access to explore all features.</p>
                <h3>Getting Started:</h3>
                <ul>
                    <li>Log in to your portal</li>
                    <li>Complete your school profile</li>
                    <li>Add staff and students</li>
                    <li>Configure academic year and terms</li>
                </ul>
                <p>If you need any assistance, please contact our support team.</p>
                <br>
                <p>Best regards,<br>SMS Team</p>
            </body>
            </html>
            """, schoolName, loginUrl, loginUrl, username, password);
        
        sendHtmlEmail(to, subject, htmlContent);
        
        log.info("<== School onboarding email sent to: {}", to);
    }
    
    private void sendHtmlEmail(String to, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            
            log.debug("HTML email sent successfully to: {}", to);
        } catch (MessagingException e) {
            log.error("Failed to send email to: {} - Error: {}", to, e.getMessage(), e);
            throw new RuntimeException("Failed to send email", e);
        }
    }
}