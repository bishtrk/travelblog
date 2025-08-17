package com.example.travel.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class OAuth2Utils {

    @Value("${oauth2.token.url}")
    private String tokenUrl;

    @Value("${oauth2.client.id}")
    private String clientId;

    @Value("${oauth2.client.secret}")
    private String clientSecret;

    @Value("${api.url}")
    private String apiUrl;

    private RestTemplate restTemplate = new RestTemplate();

    /**
     * Retrieves the access token using client credentials grant.
     *
     * @return TokenResponse containing the access token and related information.
     */
    public TokenResponse getAccessToken() {
        Map<String, String> payload = new HashMap<>();
        payload.put("client_id", clientId);
        payload.put("client_secret", clientSecret);
        payload.put("grant_type", "client_credentials");

        ResponseEntity<TokenResponse> response = restTemplate.postForEntity(tokenUrl, payload, TokenResponse.class);

        if (response.getStatusCode() == HttpStatus.OK) {
            return response.getBody();
        } else {
            throw new RuntimeException("Error retrieving access token: " + response.getStatusCode());
        }
    }

    /**
     * Performs an HTTP GET request with Bearer token authentication.
     *
     * @param token The access token.
     * @param apiEndpoint The API endpoint URL.
     * @return The response entity from the GET request.
     */
    public ResponseEntity<String> httpGet(String token, String apiEndpoint) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        HttpEntity<String> request = new HttpEntity<>(headers);

        return restTemplate.exchange(apiEndpoint, HttpMethod.GET, request, String.class);
    }
}