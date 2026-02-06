package com.example.demo.client;

import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.example.demo.model.*;

@Component
public class ApiClient {

    private final RestTemplate restTemplate = new RestTemplate();

    private static final String GENERATE_URL =
            "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    public WebhookResponse generateWebhook() {

        WebhookRequest request =
                new WebhookRequest("John Doe", "33", "john@example.com");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<WebhookRequest> entity =
                new HttpEntity<>(request, headers);

        ResponseEntity<WebhookResponse> response =
                restTemplate.postForEntity(
                        GENERATE_URL,
                        entity,
                        WebhookResponse.class
                );

        return response.getBody();
    }

    public void submitSolution(String webhookUrl, String token, String sql) {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", token);

        SubmissionRequest request = new SubmissionRequest(sql);

        HttpEntity<SubmissionRequest> entity =
                new HttpEntity<>(request, headers);

        restTemplate.postForEntity(webhookUrl, entity, String.class);
    }
}
