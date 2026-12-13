
package com.zwine.zwine_email;

import com.google.api.client.http.HttpRequestInitializer;
import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.auth.oauth2.TokenResponse;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.gmail.GmailScopes;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Service
public class GoogleOAuthService {

    private final GoogleAuthorizationCodeFlow flow;
    private final String redirectUri;
    private final String refreshToken;

    public GoogleOAuthService(
            @Value("${google.oauth.client-id}") String clientId,
            @Value("${google.oauth.client-secret}") String clientSecret,
            @Value("${google.oauth.redirect-uri}") String redirectUri,
            @Value("${google.oauth.refresh-token:}") String refreshToken) throws IOException {

        this.redirectUri = redirectUri;
        this.refreshToken = refreshToken;

        NetHttpTransport transport = new NetHttpTransport();

        Files.createDirectories(Path.of("tokens"));

        HttpRequestInitializer oauthRequestInitializer = request -> {
            request.setConnectTimeout(15_000);
            request.setReadTimeout(30_000);
        };

        flow = new GoogleAuthorizationCodeFlow.Builder(
                transport,
                GsonFactory.getDefaultInstance(),
                clientId,
                clientSecret,
                List.of(GmailScopes.GMAIL_SEND))
                .setDataStoreFactory(
                        new FileDataStoreFactory(new File("tokens")))
                .setAccessType("offline")
                .setRequestInitializer(oauthRequestInitializer)
                .build();
    }

    public String buildAuthorizationUrl(String state) {

        return flow.newAuthorizationUrl()
                .setRedirectUri(redirectUri)
                .setAccessType("offline")
                .set("prompt", "consent")
                .setState(state)
                .build();
    }

    public Credential exchangeCode(String code) throws IOException {

        TokenResponse response = flow.newTokenRequest(code)
                .setRedirectUri(redirectUri)
                .execute();

        return flow.createAndStoreCredential(response, "zwine");
    }

    public Credential getStoredCredential() throws IOException {

        if (refreshToken != null && !refreshToken.isBlank()) {

            TokenResponse response = new TokenResponse()
                    .setRefreshToken(refreshToken);

            return flow.createAndStoreCredential(response, "zwine");
        }

        return flow.loadCredential("zwine");
    }
}
