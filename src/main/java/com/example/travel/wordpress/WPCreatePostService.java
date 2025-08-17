package com.example.travel.wordpress;

import com.example.travel.wordpress.config.PostConfig;
import com.example.travel.wordpress.dto.PostData;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Random;

@Service
public class WPCreatePostService {

    @Autowired
    private PostConfig postConfig;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RestTemplate restTemplate;

    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(WPCreatePostService.class);

    public String createPost(String baseUrl, String token, PostData postData, Integer imageId) throws Exception {
        if (imageId != null && imageId != 0) {
            postData.setFeaturedMedia(imageId);
        }

        // Generate random days and seconds
        Random random = new Random();
        int randomDays = random.nextInt(postConfig.getDaysInFuture() - postConfig.getDaysInFutureFromDay() + 1) + postConfig.getDaysInFutureFromDay();
        int randomSeconds = random.nextInt(86400);

        // Calculate future date
        Instant now = Instant.now();
        Instant futureDate = now.plus(Duration.ofDays(randomDays)).plus(Duration.ofSeconds(randomSeconds));
        OffsetDateTime offsetDateTime = OffsetDateTime.ofInstant(futureDate, ZoneOffset.UTC);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
        String dateStr = offsetDateTime.format(formatter);

        // Set the date in postData
        postData.setDate(dateStr);

        // Prepare headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", token);

        // Prepare post URL
        String postUrl = baseUrl + "/wp-json/wp/v2/posts";
        String jsonRequestBody = objectMapper.writeValueAsString(postData);

        // Make POST request
        ResponseEntity<String> response = restTemplate.postForEntity(postUrl, new org.springframework.http.HttpEntity<>(jsonRequestBody, headers), String.class);

        // Handle response
        if (response.getStatusCode().is2xxSuccessful()) {
            logger.info("Post created successfully with date: {}", dateStr);
            return response.getBody();
        } else {
            // Extract error code and message
            Map<String, Object> errorResponse = objectMapper.readValue(response.getBody(), Map.class);
            String code = (String) errorResponse.get("code");
            logger.error("Error creating post: {}", code);
            throw new PostCreationException(code + " error creating post");
        }
    }
}