package com.example.travel.wordpress.image;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
public class WordPressService {

    public void updateImageCaption(String url, String token, Long imageId, String caption) {
        // Encode the token
        String encodedToken = Base64.getEncoder().encodeToString(token.getBytes());

        // Set up the headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Basic " + encodedToken);
        headers.set("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/42.0.2311.135 Safari/537.36 Edge/12.246");

        // Construct the JSON payload
        Map<String, Object> captionMap = new HashMap<>();
        captionMap.put("raw", caption);
        captionMap.put("rendered", caption);

        Map<String, Object> data = new HashMap<>();
        data.put("caption", captionMap);

        // Create the request entity
        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(data, headers);

        // Build the API URL
        String apiUrl = url + "/wp-json/wp/v2/media/" + imageId;

        // Send the POST request
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, requestEntity, String.class);

        // Handle the response
        if (response.getStatusCode().is2xxSuccessful()) {
            System.out.println("Image caption updated successfully.");
            System.out.println("Image uploaded with id " + imageId + " and caption " + caption);
        } else {
            System.err.println("Error updating image caption for id " + imageId);
            System.err.println("Response Status Code: " + response.getStatusCode());
            System.err.println("Response Body: " + response.getBody());
        }
    }
}