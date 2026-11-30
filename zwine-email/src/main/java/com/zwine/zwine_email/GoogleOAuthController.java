
package com.zwine.zwine_email;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

@RestController
public class GoogleOAuthController {

    private final GoogleOAuthService googleOAuthService;
    private final SecureRandom secureRandom = new SecureRandom();

    public GoogleOAuthController(GoogleOAuthService googleOAuthService) {
        this.googleOAuthService = googleOAuthService;
    }

    @GetMapping("/oauth2/authorize")
    public ResponseEntity<Void> authorize(HttpSession session) {

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String state = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        session.setAttribute("oauth_state", state);

        String authorizationUrl = googleOAuthService.buildAuthorizationUrl(state);

        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(authorizationUrl))
                .build();
    }

    @GetMapping("/oauth2/callback")
    public ResponseEntity<String> callback(
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String error,
            HttpSession session) throws IOException {

        if (error != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Google authorization was not completed: " + error);
        }

        String expectedState = (String) session.getAttribute("oauth_state");

        session.removeAttribute("oauth_state");

        if (expectedState == null || state == null ||
                !MessageDigest.isEqual(
                        expectedState.getBytes(StandardCharsets.UTF_8),
                        state.getBytes(StandardCharsets.UTF_8))) {

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid OAuth state. Please try again.");
        }

        if (code == null || code.isBlank()) {
            return ResponseEntity.badRequest()
                    .body("Authorization code is missing.");
        }

        googleOAuthService.exchangeCode(code);

        return ResponseEntity.ok(
                "Zwine Seafood has successfully connected to Gmail!");
    }
}
