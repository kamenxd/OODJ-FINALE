package Service;

import Models.Student;
import java.io.File;
import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;

public class EmailService {

    // --- CONFIGURATION ---
    private static String SENDER_EMAIL = "ambatuuni@gmail.com";
    private static String SENDER_PASSWORD = "ccvhxnxdojsgoiji";

    // 1. Generic Method to Send Email WITH ATTACHMENT
    public static void sendEmailWithAttachment(Student student, String subject, String body, String filePath) {
        // Clean credentials
        SENDER_EMAIL = SENDER_EMAIL.trim();
        SENDER_PASSWORD = SENDER_PASSWORD.replace(" ", "").trim();

        System.out.println("Attempting to send email with attachment to: " + student.getEmail());

        Properties prop = new Properties();
        prop.put("mail.smtp.host", "smtp.gmail.com");
        prop.put("mail.smtp.port", "587");
        prop.put("mail.smtp.auth", "true");
        prop.put("mail.smtp.starttls.enable", "true");
        prop.put("mail.smtp.ssl.protocols", "TLSv1.2");
        prop.put("mail.smtp.ssl.trust", "smtp.gmail.com");

        Session session = Session.getInstance(prop, new javax.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SENDER_EMAIL, SENDER_PASSWORD);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(SENDER_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(student.getEmail()));
            message.setSubject(subject);

            // --- MULTIPART CONTENT (Body + Attachment) ---
            Multipart multipart = new MimeMultipart();

            // Part 1: The Text Body
            MimeBodyPart textPart = new MimeBodyPart();
            textPart.setText(body);
            multipart.addBodyPart(textPart);

            // Part 2: The Attachment (PDF)
            if (filePath != null) {
                MimeBodyPart attachPart = new MimeBodyPart();
                try {
                    attachPart.attachFile(new File(filePath));
                    multipart.addBodyPart(attachPart);
                } catch (Exception e) {
                    System.err.println("Could not attach file: " + filePath);
                }
            }

            message.setContent(multipart);

            // Send
            Transport.send(message);
            System.out.println("✅ EMAIL SENT with Attachment to " + student.getEmail());

        } catch (MessagingException e) {
            System.err.println("❌ FAILED to send email. Error details:");
            e.printStackTrace();
        }
    }

    // 2. Method to Send User Account Email (No Attachment)
    public static void sendUserAccountEmail(String recipientEmail, String userId, String password, String action) {
        // Clean credentials
        SENDER_EMAIL = SENDER_EMAIL.trim();
        SENDER_PASSWORD = SENDER_PASSWORD.replace(" ", "").trim();

        System.out.println("Attempting to send user account email to: " + recipientEmail);

        Properties prop = new Properties();
        prop.put("mail.smtp.host", "smtp.gmail.com");
        prop.put("mail.smtp.port", "587");
        prop.put("mail.smtp.auth", "true");
        prop.put("mail.smtp.starttls.enable", "true");
        prop.put("mail.smtp.ssl.protocols", "TLSv1.2");
        prop.put("mail.smtp.ssl.trust", "smtp.gmail.com");

        Session session = Session.getInstance(prop, new javax.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SENDER_EMAIL, SENDER_PASSWORD);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(SENDER_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject("Course Recovery System - " + action);

            String body = "Dear " + userId + ",\n\n";
            if (action.equals("Account Created")) {
                body += "Your account has been created successfully.\n\n";
                body += "Username: " + userId + "\n";
                body += "Password: " + password + "\n\n";
            } else if (action.equals("Password Reset")) {
                body += "Your password has been reset.\n\n";
                body += "New Password: " + password + "\n\n";
            } else if (action.equals("Password Recovery")) {
                body += "Your password has been recovered.\n\n";
                body += "Temporary Password: " + password + "\n\n";
                body += "Please change your password after logging in.\n\n";
            }
            body += "Best regards,\nCourse Recovery System";

            message.setText(body);

            // Send
            Transport.send(message);
            System.out.println("✅ USER ACCOUNT EMAIL SENT to " + recipientEmail);

        } catch (MessagingException e) {
            System.err.println("❌ FAILED to send user account email. Error details:");
            e.printStackTrace();
        }
    }
}