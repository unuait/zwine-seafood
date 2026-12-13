
package com.zwine.zwine_email;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contact")
@CrossOrigin(origins = {
        "http://localhost:4200",
        "https://zwine-seafood.pages.dev",
        "https://www.zwineseafood.com",
        "https://zwineseafood.com"

})
public class ContactController {

    private final EmailService emailService;

    public ContactController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping
    public ResponseEntity<String> sendMessage(
            @Valid @RequestBody ContactRequest request) {

        try {
            emailService.sendContactEmail(request);
            return ResponseEntity.ok("Message sent successfully!");

        } catch (Exception e) {
            System.err.println("[CONTACT ERROR] Email sending failed:");
            e.printStackTrace();

            return ResponseEntity.internalServerError()
                    .body("Unable to send your message. Please try again later.");
        }
    }
}
