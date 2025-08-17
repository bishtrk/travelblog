package com.example.travel.wordpress.image;

import com.example.travel.utils.StringUtils;
import com.example.travel.wordpress.image.dto.MediaMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WordPressMetadataService {

    private static final Logger logger = LoggerFactory.getLogger(WordPressMetadataService.class);

    @Autowired
    private RestTemplate restTemplate;

    public MediaMetadata getMediaMetadata(String blogName, String siteUrl, String token, String imageName) {
        // Obtain site configuration
        Map<String, Object> siteConfig = getSiteConfig(blogName);

        // Prepare the image slug
        String imageSlug = StringUtils.FilenameUtils.removeExtension(imageName);

        // Construct the API URL with search parameter and cache-busting timestamp
        long timestamp = System.currentTimeMillis() / 1000;
        String apiUrl = siteUrl + "/wp-json/wp/v2/media?search=" + imageSlug + "&timestamp=" + timestamp;

        // Set up headers with authorization
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String encodedToken = Base64.getEncoder().encodeToString(token.getBytes(StandardCharsets.UTF_8));
        headers.set("Authorization", "Basic " + encodedToken);
        headers.set("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/42.0.2311.135 Safari/537.36 Edge/12.246");

        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(apiUrl, HttpMethod.GET, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                ObjectMapper mapper = new ObjectMapper();
                List<Map<String, Object>> mediaList = mapper.readValue(response.getBody(), new TypeReference<List<Map<String, Object>>>() {});

                if (!mediaList.isEmpty()) {
                    Map<String, Object> media = mediaList.get(0);
                    Long mediaId = (Long) media.get("id");
                    String imageUrl = (String) media.get("source_url");
                    String mediaCaption = "";

                    Map<String, Object> captionMap = (Map<String, Object>) media.get("caption");
                    if (captionMap != null) {
                        String caption = (String) captionMap.get("raw");
                        if (caption == null) {
                            caption = (String) captionMap.get("rendered");
                        }
                        if (caption != null) {
                            caption = caption.replace("<p>", "").replace("</p>", "").replace("\n", "").trim();
                        }
                        mediaCaption = caption;
                    }

                    return new MediaMetadata(mediaId, imageUrl, true, mediaCaption);
                } else {
                    logger.info("Image does not exist: \"{}\"", imageSlug);
                    return new MediaMetadata(null, "", false, "");
                }
            } else {
                logger.error("Media search request failed: {}", response.getStatusCode());
                return new MediaMetadata(null, "", false, "");
            }
        } catch (RestClientException | IOException e) {
            logger.error("An error occurred while fetching media metadata", e);
            return new MediaMetadata(null, "", false, "");
        }
    }

    private Map<String, Object> getSiteConfig(String blogName) {
        // Implementation to retrieve site configuration based on blogName
        // This should return a Map containing configuration details like 'url_image_base'
        return new HashMap<>();
    }
}