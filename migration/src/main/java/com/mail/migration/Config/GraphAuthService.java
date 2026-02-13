package com.mail.migration.Config;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;


@Service
public class GraphAuthService {

    @Value("${graph.tenant-id}")
    private String tenantId;

    @Value("${graph.client-id}")
    private String clientId;

    @Value("${graph.client-secret}")
    private String clientSecret;

    private final WebClient webClient = WebClient.create();

    public String getAccessToken() {

        String body =
                "client_id=" + clientId +
                        "&client_secret=" + clientSecret +
                        "&grant_type=client_credentials" +
                        "&scope=https://graph.microsoft.com/.default";

        JsonNode response = webClient.post()
                .uri("https://login.microsoftonline.com/" + tenantId + "/oauth2/v2.0/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        return response.get("access_token").asText();
    }
}







