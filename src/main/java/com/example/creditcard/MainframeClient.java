package com.example.creditcard;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component
public class MainframeClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public MainframeClient(RestTemplate restTemplate, @Value("${mainframe.base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public boolean requestUpgrade(String cardId, String customerId, String tier) {
        String url = baseUrl + "/zos/credit-cards/" + cardId + "/upgrade";
        Map<String, String> body = new HashMap<>();
        body.put("customerId", customerId);
        body.put("targetTier", tier);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);
        ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
        return resp.getStatusCode().is2xxSuccessful();
    }
}
