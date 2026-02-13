package com.mail.migration.Service;

import com.mail.migration.Config.GraphAuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Base64;
import java.util.Map;

@Service
public class DestinationOutlookService {

    @Value("${microsoft.user-email}")
    private String userEmail;

    private final GraphAuthService authService;
    private final WebClient webClient = WebClient.create();

    public DestinationOutlookService(GraphAuthService authService) {
        this.authService = authService;
    }

    // STEP 1: create message
    public String createMessage(String subject, String bodyHtml) {

        String token = authService.getAccessToken();

        Map<String, Object> payload = Map.of(
                "subject", subject,
                "body", Map.of(
                        "contentType", "HTML",
                        "content", bodyHtml
                )
        );

        Map response = webClient.post()
                .uri("https://graph.microsoft.com/v1.0/users/{id}/mailFolders/inbox/messages", userEmail)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        return response.get("id").toString();
    }

    public void addAttachment(String messageId, String name, byte[] data, String contentType) {

        String token = authService.getAccessToken();

        Map<String, Object> attachment = Map.of(
                "@odata.type", "#microsoft.graph.fileAttachment",
                "name", name,
                "contentType", contentType,
                "contentBytes", Base64.getEncoder().encodeToString(data)
        );

        webClient.post()
                .uri("https://graph.microsoft.com/v1.0/users/{id}/messages/{msgId}/attachments",
                        userEmail, messageId)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(attachment)
                .retrieve()
                .toBodilessEntity()
                .block();
    }
}