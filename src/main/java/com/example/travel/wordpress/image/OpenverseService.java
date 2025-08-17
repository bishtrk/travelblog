package com.example.travel.wordpress.image;

import com.example.travel.wordpress.image.dto.ImageMetadata;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.core.env.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.io.IOException;

@Service
public class OpenverseService {

    private static final Logger logger = LoggerFactory.getLogger(OpenverseService.class);

    @Value("${openverse.client-id}")
    private String clientId;

    @Value("${openverse.client-secret}")
    private String clientSecret;

    private String accessToken;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ImageMetadata searchImages(String q, String title) {
        if (accessToken == null || accessToken.isEmpty()) {
            accessToken = getAccessToken();
            if (accessToken == null || accessToken.isEmpty()) {
                logger.error("Access token not obtained.");
                return null;
            }
        }

        Map<String, String> params = new HashMap<>();
        if (q != null && !q.isEmpty()) {
            params.put("source", "flickr,wikimedia");
            params.put("q", q);
            params.put("page_size", "10");
            params.put("extension", "jpg");
            params.put("size", "medium");
            params.put("aspect_ratio", "wide");
        } else if (title != null && !title.isEmpty()) {
            params.put("source", "flickr,wikimedia");
            params.put("title", title);
            params.put("page_size", "10");
            params.put("extension", "jpg");
            params.put("size", "medium");
        } else {
            logger.error("Either 'q' or 'title' must be provided.");
            return null;
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + accessToken);

        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        String url = "https://api.openverse.engineering/v1/images";
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class, params);

        if (response.getStatusCode().is2xxSuccessful()) {
            try {
                Map<String, Object> jsonResponse = objectMapper.readValue(response.getBody(), Map.class);
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> results = (List<Map<String, Object>>) jsonResponse.get("results");

                if (results != null && !results.isEmpty()) {
                    Map<String, Object> firstResult = results.get(0);
                    String imageUrl = (String) firstResult.get("url");
                    if (imageUrl == null || imageUrl.isEmpty()) {
                        logger.info("First image URL is empty.");
                        return null;
                    }
                    String foreignLandingUrl = (String) firstResult.get("foreign_landing_url");
                    String creatorUrl = (String) firstResult.get("creator_url");
                    String creator = (String) firstResult.get("creator");
                    String licenseUrl = (String) firstResult.get("license_url");
                    String license = (String) firstResult.get("license");
                    String licenseVersion = (String) firstResult.get("license_version");

                    return new ImageMetadata(imageUrl, foreignLandingUrl, creatorUrl, creator, licenseUrl, license, licenseVersion);
                } else {
                    logger.info("No results found.");
                    return null;
                }
            } catch (IOException e) {
                logger.error("Error parsing JSON response.", e);
                return null;
            }
        } else {
            logger.error("API request failed with status code: " + response.getStatusCode());
            return null;
        }
    }

    private String getAccessToken() {
        String credentials = clientId + ":" + clientSecret;
        String encodedCredentials = Base64.getEncoder().encodeToString(credentials.getBytes());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.set("Authorization", "Basic " + encodedCredentials);

        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        String tokenUrl = "https://api.openverse.engineering/v1/auth_tokens/token/";
        ResponseEntity<String> response = restTemplate.postForEntity(tokenUrl, requestEntity, String.class);

        if (response.getStatusCode().is2xxSuccessful()) {
            try {
                Map<String, String> tokenResponse = objectMapper.readValue(response.getBody(), Map.class);
                return tokenResponse.get("access_token");
            } catch (IOException e) {
                logger.error("Error parsing access token response.", e);
                return null;
            }
        } else {
            logger.error("Failed to obtain access token with status code: " + response.getStatusCode());
            return null;
        }
    }
}