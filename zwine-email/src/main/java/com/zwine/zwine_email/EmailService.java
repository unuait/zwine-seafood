
package com.zwine.zwine_email;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.model.Message;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
public class EmailService {

        private final GoogleOAuthService googleOAuthService;

        public EmailService(GoogleOAuthService googleOAuthService) {
                this.googleOAuthService = googleOAuthService;
        }

        public void sendContactEmail(ContactRequest request) throws IOException {

                long start = System.currentTimeMillis();
                System.out.println("[CONTACT] Starting email process");

                Credential credential = googleOAuthService.getStoredCredential();

                System.out.println("[CONTACT] Credential retrieved in "
                                + (System.currentTimeMillis() - start) + " ms");

                if (credential == null || credential.getRefreshToken() == null) {
                        throw new IllegalStateException("Gmail is not connected.");
                }

                Gmail gmail = new Gmail.Builder(
                                new NetHttpTransport(),
                                GsonFactory.getDefaultInstance(),
                                credential)
                                .setApplicationName("Zwine Seafood")
                                .build();

                String safeReplyTo = request.email()
                                .replace("\r", "")
                                .replace("\n", "");

                String emailContent = "To: zwineseafoodsupplies@gmail.com\r\n" +
                                "From: zwineseafoodsupplies@gmail.com\r\n" +
                                "Reply-To: " + safeReplyTo + "\r\n" +
                                "Subject: New website message - Zwine Seafood\r\n" +
                                "MIME-Version: 1.0\r\n" +
                                "Content-Type: text/plain; charset=UTF-8\r\n" +
                                "\r\n" +
                                "New contact form submission\r\n\r\n" +
                                "Name: " + request.name() + "\r\n" +
                                "Email: " + request.email() + "\r\n\r\n" +
                                "Message:\r\n" + request.message();

                String encodedEmail = Base64.getUrlEncoder()
                                .withoutPadding()
                                .encodeToString(emailContent.getBytes(StandardCharsets.UTF_8));

                Message message = new Message();
                message.setRaw(encodedEmail);

                long sendStart = System.currentTimeMillis();

                System.out.println("[CONTACT] Starting Gmail API request");

                gmail.users()
                                .messages()
                                .send("me", message)
                                .execute();

                System.out.println("[CONTACT] Gmail API completed in "
                                + (System.currentTimeMillis() - sendStart) + " ms");

                System.out.println("[CONTACT] Total process time: "
                                + (System.currentTimeMillis() - start) + " ms");
        }

        public void sendContactEmail(ContactRequest request) throws IOException {

                Credential credential = googleOAuthService.getStoredCredential();

                if (credential == null || credential.getRefreshToken() == null) {
                        throw new IllegalStateException(
                                        "Gmail is not connected. Visit /oauth2/authorize first.");
                }

                Gmail gmail = new Gmail.Builder(
                                new NetHttpTransport(),
                                GsonFactory.getDefaultInstance(),
                                credential)
                                .setApplicationName("Zwine Seafood")
                                .build();

                String safeReplyTo = request.email()
                                .replace("\r", "")
                                .replace("\n", "");

                String emailContent = "To: zwineseafoodsupplies@gmail.com\r\n" +
                                "From: zwineseafoodsupplies@gmail.com\r\n" +
                                "Reply-To: " + safeReplyTo + "\r\n" +
                                "Subject: New website message - Zwine Seafood\r\n" +
                                "MIME-Version: 1.0\r\n" +
                                "Content-Type: text/plain; charset=UTF-8\r\n" +
                                "\r\n" +
                                "New contact form submission\r\n\r\n" +
                                "Name: " + request.name() + "\r\n" +
                                "Email: " + request.email() + "\r\n\r\n" +
                                "Message:\r\n" + request.message();

                String encodedEmail = Base64.getUrlEncoder()
                                .withoutPadding()
                                .encodeToString(
                                                emailContent.getBytes(StandardCharsets.UTF_8));

                Message message = new Message();
                message.setRaw(encodedEmail);

                gmail.users()
                                .messages()
                                .send("me", message)
                                .execute();
        }
}
