package com.example.travel.wordpress.image;

import com.example.travel.wordpress.image.dto.ImageSearchResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class PixabayService implements ImageSearchService {

    private static final Logger logger = LoggerFactory.getLogger(PixabayService.class);

    @Value("${pixabay.api.key}")
    private String pixabayApiKey;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ImageSearchResult searchImage(String query) {
        ImageSearchResult imageSearchResult = new ImageSearchResult();

        try {
            String url = "https://pixabay.com/api/";
            String params = "key=" + pixabayApiKey + "&q=" + query + "&image_type=photo&orientation=horizontal&per_page=3";
            String encodedUrl = UriComponentsBuilder.fromHttpUrl(url).query(params).encode().toUriString();

            ResponseEntity<String> response = restTemplate.getForEntity(encodedUrl, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                Map<String, Object> jsonData = objectMapper.readValue(response.getBody(), Map.class);
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> hits = (List<Map<String, Object>>) jsonData.get("hits");
                if (!hits.isEmpty()) {
                    imageSearchResult.setImageUrl((String) hits.get(0).get("webformatURL"));
                } else {
                    logger.info("No images found in Pixabay for query: {}", query);
                }
            } else {
                logger.error("Pixabay API request failed with status code: {}", response.getStatusCode());
            }
        } catch (Exception e) {
            logger.error("Error searching Pixabay for query: {}", query, e);
        }
        return imageSearchResult;
    }
}