
package com.zwine.zwine_email;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.http.HttpRequestInitializer;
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

                // Step 1: Retrieve Google credentials
                Credential credential = googleOAuthService.getStoredCredential();

                System.out.println("[CONTACT] Credential retrieved in "
                                + (System.currentTimeMillis() - start) + " ms");

                if (credential == null || credential.getRefreshToken() == null) {
                        throw new IllegalStateException(
                                        "Gmail is not connected. Visit /oauth2/authorize first.");
                }

                // Step 2: Configure HTTP timeouts
                HttpRequestInitializer requestInitializer = requestToSend -> {
                        credential.initialize(requestToSend);
                        requestToSend.setConnectTimeout(15_000);
                        requestToSend.setReadTimeout(30_000);
                        requestToSend.setNumberOfRetries(0);
                };

                // Step 3: Initialize Gmail client
                Gmail gmail = new Gmail.Builder(
                                new NetHttpTransport(),
                                GsonFactory.getDefaultInstance(),
                                requestInitializer)
                                .setApplicationName("Zwine Seafood")
                                .build();

                // Step 4: Prepare email content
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

                // Step 5: Send email through Gmail API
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
}
