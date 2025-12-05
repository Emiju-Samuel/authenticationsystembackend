package com.emijusamuel.authenticate.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.properties.mail.smtp.from}")
    private String fromEmail;

    public void sendWelcomeEmail(String toEmail, String name) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Welcome to my Authentication Project");

            String htmlContent = "<html><body style='font-family: Arial, sans-serif; color: #333;'>" +
                "<h2 style='color: #4CAF50;'>Welcome to My Authentication System Project!</h2>" +
                "<p>Dear " + name + ",</p>" +
                "<p>Thank you for registering your profile. I'm excited to have you on board!</p>" +
                "<p>If you have any questions, feel free to reach out.</p>" +
                "<br>" +
                "<p>Best regards,</p>" +
                "<p><strong>Emiju Samuel</strong><br>Software Engineer</p>" +
                "</body></html>";

            helper.setText(htmlContent, true);
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send welcome email", e);
        }
    }



    public void sendResetOtpEmail(String toEmail, String otp) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Your Password Reset OTP");

            String htmlContent = "<html><body style='font-family: Arial, sans-serif; color: #333;'>" +
                "<h2 style='color: #FF5722;'>Password Reset Request</h2>" +
                "<p>Dear User,</p>" +
                "<p>You have requested to reset your password. Your OTP is:</p>" +
                "<div style='background-color: #f0f0f0; padding: 10px; border-radius: 5px; font-size: 18px; font-weight: bold; text-align: center;'>" + otp + "</div>" +
                "<p>This OTP expires in 10 minutes. Please use it to proceed with changing your password.</p>" +
                "<p>If you did not request this, please ignore this email.</p>" +
                "<br>" +
                "<p>Best regards,</p>" +
                "<p><strong>Emiju Samuel</strong><br>Software Engineer</p>" +
                "</body></html>";

            helper.setText(htmlContent, true);
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send reset OTP email", e);
        }
    }



    @Async
    public void sendOtpEmail(String toEmail, String otp){
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Account Verification OTP");

            String htmlContent = "<html><body style='font-family: Arial, sans-serif; color: #333;'>" +
                "<h2 style='color: #2196F3;'>Account Verification</h2>" +
                "<p>Dear User,</p>" +
                "<p>Thank you for signing up! To verify your account, please use the OTP below:</p>" +
                "<div style='background-color: #f0f0f0; padding: 15px; border-radius: 5px; margin: 20px 0;'>" +
                "<p style='text-align: center; font-size: 24px; font-weight: bold; letter-spacing: 3px; margin: 0; font-family: monospace;'>" + otp + "</p>" +
                "</div>" +
                "<p><strong>Note:</strong> This OTP expires in 10 minutes.</p>" +
                "<p>If you did not request this verification, please ignore this email.</p>" +
                "<br>" +
                "<p>Best regards,</p>" +
                "<p><strong>Emiju Samuel</strong><br>Software Engineer</p>" +
                "</body></html>";

            helper.setText(htmlContent, true);
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send OTP email", e);
        }
    }

}