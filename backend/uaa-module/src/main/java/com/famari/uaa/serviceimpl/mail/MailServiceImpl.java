package com.famari.uaa.serviceimpl.mail;

import com.famari.common.constants.AppConstants;
import com.famari.uaa.config.AppProperties;
import com.famari.uaa.service.mail.MailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Slf4j
@Service
@RequiredArgsConstructor
public class MailServiceImpl implements MailService {

    private final AppProperties appProperties;
    private final ObjectProvider<JavaMailSender> mailSender;

    @Override
    public void send(String to, String subject, String body) {
        JavaMailSender sender = mailSender.getIfAvailable();
        if (!appProperties.getMail().isEnabled() || sender == null) {
            log.info("[MAIL disabled - logged only] To: {} | Subject: {}\n{}", to, subject, body);
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(appProperties.getMail().getFrom());
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            sender.send(message);
        } catch (Exception ex) {
            // Same as PHP: a mail failure is logged and does not stop the action
            log.error("Failed to send email '{}' to {}: {}", subject, to, ex.getMessage());
        }
    }

    @Override
    public void sendWelcome(String to, String name, String temporaryPassword) {
        String body = "Hello " + name + ",\n\n"
                + "An account has been created for you on " + AppConstants.COMPANY_NAME + " system.\n\n"
                + "Login email: " + to + "\n"
                + "Temporary password: " + temporaryPassword + "\n\n"
                + "You will be asked to change this password after your first login.\n"
                + "Login here: " + appProperties.getFrontendUrl() + "/login\n";
        send(to, "Welcome to " + AppConstants.COMPANY_NAME + " - Your Account Has Been Created", body);
    }

    @Override
    public void sendPasswordReset(String to, String name, String token) {
        String link = appProperties.getFrontendUrl() + "/reset-password?token=" + token + "&email=" + encode(to);
        String body = "Hello " + name + ",\n\n"
                + "You are receiving this email because we received a password reset request for your account.\n\n"
                + "Reset your password: " + link + "\n\n"
                + "This link will expire soon. If you did not request a password reset, no further action is required.\n";
        send(to, "Reset Password Notification", body);
    }

    @Override
    public void sendEmailVerification(String to, String name, String token) {
        String link = appProperties.getFrontendUrl() + "/verify-email?token=" + token;
        String body = "Hello " + name + ",\n\n"
                + "Please click the link below to verify your email address.\n\n"
                + link + "\n\n"
                + "If you did not create an account, no further action is required.\n";
        send(to, "Verify Email Address", body);
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
