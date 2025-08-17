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
public class PexelsService {

    private static final Logger logger = LoggerFactory.getLogger(PexelsService.class);

    @Value("${pexels.api.key}")
    private String pexelsApiKey;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String searchPexelsImage(String query) {
        try {
            String url = "https://api.pexels.com/v1/search";
            String params = "query=" + query + "&orientation=landscape&per_page=5";
            String encodedUrl = UriComponentsBuilder.fromHttpUrl(url).query(params).encode().toUriString();

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", pexelsApiKey);

            ResponseEntity<String> response = restTemplate.exchange(encodedUrl, HttpMethod.GET, new HttpEntity<>(headers), String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                Map<String, Object> jsonData = objectMapper.readValue(response.getBody(), Map.class);
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> photos = (List<Map<String, Object>>) jsonData.get("photos");
                if (!photos.isEmpty()) {
                    Map<String, Object> firstPhoto = photos.get(0);
                    Map<String, String> src = (Map<String, String>) firstPhoto.get("src");
                    return src.get("large");
                } else {
                    logger.info("No photos found in Pexels for query: {}", query);
                }
            } else {
                logger.error("Pexels API request failed with status code: {}", response.getStatusCode());
            }
        } catch (Exception e) {
            logger.error("Error searching Pexels for query: {}", query, e);
        }
        return "";
    }
}