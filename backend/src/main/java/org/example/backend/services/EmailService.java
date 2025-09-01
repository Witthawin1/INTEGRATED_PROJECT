package org.example.backend.services;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendVerificationEmail(String toEmail, String token) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        // The subject of the email
        String subject = "Verify Your Email Address";
        helper.setSubject(subject);
        helper.setTo(toEmail);

        // Build the HTML content for a beautiful email
        String verificationUrl = "http://localhost:5173/verify-email?token=" + token;

//        String verificationUrl = "http://intproj24.sit.kmutt.ac.th/ssa3/verify-email?token=" + token;

        String htmlContent = "<html>"
                + "<body style='font-family: Arial, sans-serif; background-color: #f4f4f4; text-align: center; padding: 20px;'>"
                + "<div style='background-color: #ffffff; padding: 30px; border-radius: 8px; max-width: 600px; margin: auto; box-shadow: 0 4px 8px rgba(0,0,0,0.1);'>"
                + "<h1>ยืนยันที่อยู่อีเมลของคุณ</h1>"
                + "<p>ขอบคุณที่สมัครบัญชี โปรดยืนยันอีเมลของคุณโดยคลิกปุ่มด้านล่าง:</p>"
                + "<a href=\"" + verificationUrl + "\" style='background-color: #007bff; color: #ffffff; padding: 12px 25px; border-radius: 5px; text-decoration: none; font-weight: bold; display: inline-block; margin: 20px 0;'>"
                + "ยืนยันอีเมลของฉัน"
                + "</a>"
                + "<p>หากปุ่มไม่ทำงาน โปรดคัดลอกและวางลิงก์นี้ในเบราว์เซอร์ของคุณ:</p>"
                + "<p><a href=\"" + verificationUrl + "\" style='color: #007bff;'>" + verificationUrl + "</a></p>"
                + "</div>"
                + "</body>"
                + "</html>";

        // Set the content of the email as HTML
        helper.setText(htmlContent, true);

        mailSender.send(message);
    }
}
