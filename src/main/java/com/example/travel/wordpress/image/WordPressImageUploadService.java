package com.example.travel.wordpress.image;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

import java.io.IOException;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.HashMap;
import java.nio.charset.StandardCharsets;

@Slf4j
@Service
public class WordPressImageUploadService {

    @Autowired
    private RestTemplate restTemplate;

    public ResponseEntity<String> uploadImage(String filename, String url, String token, byte[] data, String caption) {
        long timestamp = System.currentTimeMillis() / 1000;

        // File part headers
        HttpHeaders fileHeaders = new HttpHeaders();
        fileHeaders.setContentType(MediaType.IMAGE_JPEG);
        fileHeaders.setContentDispositionFormData("attachment", filename);
        fileHeaders.add("timestamp", String.valueOf(timestamp));

        // Request headers
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.set("Authorization", "Basic " + Base64.getEncoder().encodeToString(token.getBytes(StandardCharsets.UTF_8)));
        requestHeaders.set("User-Agent", "Mozilla/5.0 (Windows NT 6.1; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/58.0.3029.110 Safari/537.36");
        requestHeaders.set("Cache-Control", "no-cache");

        // File part
        ByteArrayResource resource = new ByteArrayResource(data);
        HttpEntity<ByteArrayResource> fileEntity = new HttpEntity<>(resource, fileHeaders);

        // Form data
        MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();
        formData.add("file", fileEntity);

        // Create request entity
        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(formData, requestHeaders);

        try {
            // Send POST request
            ResponseEntity<String> response = restTemplate.postForEntity(url + "/wp-json/wp/v2/media", requestEntity, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                // Parse JSON response
                ObjectMapper mapper = new ObjectMapper();
                Map<String, Object> jsonResponse = mapper.readValue(response.getBody(), new TypeReference<Map<String, Object>>() {});
                Long imageId = (Long) jsonResponse.get("id");
                String image_url = (String) ((Map<String, Object>) jsonResponse.get("guid")).get("rendered");

                log.info("Image uploaded with id {} and URL {}", imageId, image_url);

                // Update image caption
                updateImageCaption(url, token, imageId, caption);

                return response;
            } else {
                log.error("Error uploading image: {} - {}", response.getStatusCode(), response.getBody());
                return response;
            }
        } catch (RestClientException | IOException e) {
            log.error("An error occurred calling /wp-json/wp/v2/media", e);
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public ResponseEntity<String> uploadImageAlt(String filename, String url, String token, byte[] data, String caption) {
        // Generate a cache-busting timestamp
        long timestamp = Instant.now().toEpochMilli();

        // Set up headers for the POST request
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_JPEG);
        headers.setCacheControl("no-cache");
        headers.setContentDispositionFormData("attachment", filename + "; timestamp=" + timestamp);
        headers.set("Authorization", "Basic " + token);
        headers.set("User-Agent", "Mozilla/5.0 (Windows NT 6.1; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/58.0.3029.110 Safari/537.36");

        // Prepare the request entity
        HttpEntity<byte[]> requestEntity = new HttpEntity<>(data, headers);

        try {
            // Send POST request to upload the image
            ResponseEntity<String> response = restTemplate.postForEntity(url + "/wp-json/wp/v2/media", requestEntity, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                // Extract image URL and ID from the JSON response
                String imageId = response.getBody().split("id\":(\\d+),")[1];

//                TODO IMP - fix the issue
//                String imageUrl = response.getBody().split("guid\":{.*?rendered\":\"([^"]+)\"")[1];

                String imageUrl = "";
                // Update the image caption
                updateImage(url, token, imageId, caption);

                System.out.println("Image uploaded with ID " + imageId + " and URL " + imageUrl);
                return new ResponseEntity<>("Image uploaded successfully.", HttpStatus.OK);
            } else {
                System.out.println("Error uploading image: " + response.getStatusCode() + " " + filename);
                System.out.println(response.getBody());
                return new ResponseEntity<>("Error uploading image.", HttpStatus.INTERNAL_SERVER_ERROR);
            }
        } catch (Exception e) {
            System.out.println("An error occurred calling /wp-json/wp/v2/media");
            e.printStackTrace();
            return new ResponseEntity<>("An error occurred while uploading the image.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Placeholder for the updateImage method
    private void updateImage(String url, String token, String imageId, String caption) {
        // Implementation to update the image caption goes here
        // This method should send a PATCH request to update the image metadata
    }

    private void updateImageCaption(String url, String token, Long imageId, String caption) {
        // Encode the token
        String encodedToken = Base64.getEncoder().encodeToString(token.getBytes(StandardCharsets.UTF_8));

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

        try {
            // Send the PUT request
            ResponseEntity<String> response = restTemplate.exchange(apiUrl, HttpMethod.PUT, requestEntity, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("Image caption updated successfully for id {}", imageId);
            } else {
                log.error("Error updating image caption for id {}: {}", imageId, response.getBody());
            }
        } catch (RestClientException e) {
            log.error("An error occurred updating image caption for id {}", imageId, e);
        }
    }
}