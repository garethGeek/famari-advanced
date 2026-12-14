package com.famari.uaa.service.mail;

/**
 * Sends plain-text emails. When app.mail.enabled=false the email is written to the log instead
 * (same as PHP MAIL_MAILER=log).
 */
public interface MailService {

    void send(String to, String subject, String body);

    void sendWelcome(String to, String name, String temporaryPassword);

    void sendPasswordReset(String to, String name, String token);

    void sendEmailVerification(String to, String name, String token);
}
