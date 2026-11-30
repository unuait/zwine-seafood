
package com.zwine.zwine_email;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendContactEmail(ContactRequest request) {

        SimpleMailMessage mail = new SimpleMailMessage();

        mail.setTo("zwineseafoodsupplies@gmail.com");
        mail.setReplyTo(request.email());
        mail.setSubject("New website message - Zwine Seafood");

        mail.setText(
                "New contact form submission\n\n" +
                        "Name: " + request.name() + "\n" +
                        "Email: " + request.email() + "\n\n" +
                        "Message:\n" + request.message());

        mailSender.send(mail);
    }
}
