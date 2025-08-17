package com.example.travel.wordpress;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import com.example.travel.wordpress.dto.Category;

@Service
public class WordpressCategoryService {

    private static final Logger LOGGER = LoggerFactory.getLogger(WordpressCategoryService.class);

    @Autowired
    private RestTemplate restTemplate;

    public Long createOrGetCategory(Map<String, Object> postMetaDict) {
        String blogName = (String) postMetaDict.get("blog_name");
        String category_name = (String) postMetaDict.get("post_cat");
        String token = (String) postMetaDict.get("token");

        if (blogName == null || category_name == null || token == null) {
            LOGGER.error("Invalid input parameters.");
            return null;
        }

        String urlEncodedCategoryName;
        try {
            urlEncodedCategoryName = URLEncoder.encode(category_name, StandardCharsets.UTF_8.toString());
        } catch (Exception e) {
            LOGGER.error("Error encoding category name: {}", e.getMessage());
            return null;
        }

        String apiUrl = String.format("https://%s.com/wp-json/wp/v2/categories?search=%s", blogName, urlEncodedCategoryName);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Basic " + token);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<Category[]> response = restTemplate.exchange(apiUrl, HttpMethod.GET, entity, Category[].class);
            if (response.getStatusCode().is2xxSuccessful()) {
                List<Category> categories = Arrays.asList(response.getBody());
                if (!categories.isEmpty()) {
                    // Category exists, return its ID
                    return categories.stream().findFirst().get().getId();
                } else {
                    // Category doesn't exist, create it
                    Category newCategory = new Category();
                    newCategory.setName(category_name);
                    String requestBody = new ObjectMapper().writeValueAsString(newCategory);
                    ResponseEntity<Category> createResponse = restTemplate.postForEntity(apiUrl, requestBody, Category.class);
                    if (createResponse.getStatusCode().is2xxSuccessful()) {
                        return createResponse.getBody().getId();
                    } else {
                        LOGGER.error("Failed to create category: {}", createResponse.getStatusCode());
                        return null;
                    }
                }
            } else {
                LOGGER.error("Failed to fetch categories: {}", response.getStatusCode());
                return null;
            }
        } catch (RestClientException | JsonProcessingException e) {
            LOGGER.error("Error handling category operation: {}", e.getMessage());
            return null;
        }
    }

     public Long getCategoryIdByName(String categoryName, String wordpressSite, String username, String password) {
        if (categoryName == null || wordpressSite == null || username == null || password == null) {
            LOGGER.error("Invalid input parameters.");
            return null;
        }

        String encodedCategoryName;
        try {
            encodedCategoryName = URLEncoder.encode(categoryName, StandardCharsets.UTF_8.toString());
        } catch (Exception e) {
            LOGGER.error("Error encoding category name: {}", e.getMessage());
            return null;
        }

        String api_url = wordpressSite + "/wp-json/wp/v2/categories?search=" + encodedCategoryName;
        HttpHeaders headers = new HttpHeaders();
        String auth = username + ":" + password;
        byte[] encodedAuth = Base64.getEncoder().encode(auth.getBytes());
        String authHeader = "Basic " + new String(encodedAuth);
        headers.set("Authorization", authHeader);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(api_url, HttpMethod.GET, entity, String.class);
            if (response.getStatusCode().is2xxSuccessful()) {
                List<Category> categories = Arrays.asList(new ObjectMapper().readValue(response.getBody(), Category[].class));
                for (Category category : categories) {
                    if (category.getName().equals(categoryName)) {
                        return category.getId();
                    }
                }
                return null;
            } else {
                LOGGER.error("Error retrieving categories. Status code: {}", response.getStatusCode());
                return null;
            }
        } catch (RestClientException | JsonProcessingException e) {
            LOGGER.error("Error retrieving categories: {}", e.getMessage());
            return null;
        }
    }

    public List<Long> getCategories(List<String> categoryNames, String blogName, String token) {
        if (categoryNames == null || categoryNames.isEmpty() || blogName == null || token == null) {
            LOGGER.error("Invalid input parameters.");
            return null;
        }

        String urlEncodedCategoryNames = categoryNames.stream()
                .map(categoryName -> {
                    try {
                        return URLEncoder.encode(categoryName, StandardCharsets.UTF_8.toString());
                    } catch (Exception e) {
                        LOGGER.error("Error encoding category name: {}", e.getMessage());
                        return null;
                    }
                })
                .collect(Collectors.joining(","));

        String apiUrl = String.format("https://%s.com/wp-json/wp/v2/categories?search=%s", blogName, urlEncodedCategoryNames);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Basic " + token);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<Category[]> response = restTemplate.exchange(apiUrl, HttpMethod.GET, entity, Category[].class);
            if (response.getStatusCode().is2xxSuccessful()) {
                List<Category> categories = Arrays.asList(response.getBody());
                return categories.stream().map(Category::getId).collect(Collectors.toList());
            } else {
                LOGGER.error("Failed to fetch categories: {}", response.getStatusCode());
                return null;
            }
        } catch (RestClientException e) {
            LOGGER.error("Error fetching categories: {}", e.getMessage());
            return null;
        }
    }




}