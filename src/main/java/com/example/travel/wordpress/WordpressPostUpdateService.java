package com.example.travel.wordpress;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class WordpressPostUpdateService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Autowired
    public WordpressPostUpdateService(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public String updatePostBySlug(String baseUrl, String token, String postSlug, String newContent, String newTitle) throws Exception {
        String searchUrl = buildSearchUrl(baseUrl, postSlug);
        HttpHeaders headers = buildHeaders(token);

        ResponseEntity<String> searchResponse = restTemplate.exchange(searchUrl, HttpMethod.GET, new HttpEntity<>(headers), String.class);

        if (searchResponse.getStatusCode().is2xxSuccessful()) {
            String postId = extractPostIdFromJson(searchResponse.getBody());
            if (postId == null) {
                //postId = extractPostIdFromLinks(searchResponse.getHeaders());

                postId = PostIdExtractor.extractPostIdFromLinks(searchResponse.getHeaders());
            }
            if (postId != null) {
                String updateUrl = baseUrl + "/wp-json/wp/v2/posts/" + postId;
                Map<String, Object> requestBody = new HashMap<>();
                requestBody.put("content", newContent);
                if (newTitle != null && !newTitle.isEmpty()) {
                    requestBody.put("title", newTitle);
                }
                String jsonRequestBody = objectMapper.writeValueAsString(requestBody);

                HttpEntity<String> entity = new HttpEntity<>(jsonRequestBody, headers);
                ResponseEntity<String> updateResponse = restTemplate.exchange(updateUrl, HttpMethod.PUT, entity, String.class);

                if (updateResponse.getStatusCode().is2xxSuccessful()) {
                    return "Successfully updated post " + postId;
                } else {
                    throw new RuntimeException("Failed to update post " + postId + ": " + updateResponse.getBody());
                }
            } else {
                throw new PostNotFoundException("No posts found for the given slug.");
            }
        } else {
            throw new RuntimeException("Post not updated due to an issue: " + searchResponse.getStatusCode() + " " + searchResponse.getBody());
        }
    }

    private String buildSearchUrl(String baseUrl, String postSlug) {
        if (postSlug.contains(baseUrl)) {
            return postSlug;
        } else {
            return UriComponentsBuilder.fromHttpUrl(baseUrl)
                    .path("/wp-json/wp/v2/posts")
                    .queryParam("slug", postSlug)
                    .toUriString();
        }
    }

    private HttpHeaders buildHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", token);
        return headers;
    }

    private String extractPostIdFromJson(String jsonResponse) {
        try {
            JsonNode jsonNode = objectMapper.readTree(jsonResponse);
            if (jsonNode.isArray() && jsonNode.size() > 0) {
                return jsonNode.get(0).get("id").asText();
            } else if (jsonNode.isObject()) {
                return jsonNode.get("id").asText();
            } else {
                return null;
            }
        } catch (JsonProcessingException e) {
            return null;
        }
    }

/*    private String extractPostIdFromLinks(HttpHeaders headers) {
        Link alternateLink = headers.getLink("alternate");
        if (alternateLink != null) {
            String url = alternateLink.getUri().toString();
            Pattern pattern = Pattern.compile("/(\\d+)$");
            Matcher matcher = pattern.matcher(url);
            if (matcher.find()) {
                return matcher.group(1);
            }
        }
        return null;
    }*/
}