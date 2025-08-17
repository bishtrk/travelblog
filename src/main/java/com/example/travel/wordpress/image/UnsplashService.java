package com.example.travel.wordpress.image;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class UnsplashService {

    private static final Logger logger = LoggerFactory.getLogger(UnsplashService.class);

    @Value("${unsplash.client.id}")
    private String unsplashClientId;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String searchUnsplashImage(String query) {
        try {
            String url = "https://api.unsplash.com/search/photos";
            String params = "query=" + query + "&orientation=landscape";
            String encodedUrl = UriComponentsBuilder.fromHttpUrl(url).query(params).encode().toUriString();

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Client-ID " + unsplashClientId);

            ResponseEntity<String> response = restTemplate.exchange(encodedUrl, HttpMethod.GET, new HttpEntity<>(headers), String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                Map<String, Object> jsonData = objectMapper.readValue(response.getBody(), Map.class);
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> results = (List<Map<String, Object>>) jsonData.get("results");
                if (!results.isEmpty()) {
                    Map<String, Object> firstPhoto = results.get(0);
                    Map<String, String> urls = (Map<String, String>) firstPhoto.get("urls");
                    return urls.get("regular");
                } else {
                    logger.info("No photos found in Unsplash for query: {}", query);
                }
            } else {
                logger.error("Unsplash API request failed with status code: {}", response.getStatusCode());
            }
        } catch (Exception e) {
            logger.error("Error searching Unsplash for query: {}", query, e);
        }
        return "";
    }
}