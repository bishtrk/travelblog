package com.example.travel.wordpress;

import com.example.travel.wordpress.WordpressCategoryService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.*;
import java.util.stream.Collectors;
import com.example.travel.wordpress.dto.Tag;

@Service
public class WordpressTagService {

    private static final Logger LOGGER = LoggerFactory.getLogger(WordpressCategoryService.class);

    @Autowired
    private RestTemplate restTemplate;

    public Map<String, Long> getExistingTags(String apiUrl, String token) {
        String tagsUrl = apiUrl + "/wp/v2/tags";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Basic " + token);

        HttpEntity<String> entity = new HttpEntity<>(headers);
        ResponseEntity<Tag[]> response = restTemplate.exchange(tagsUrl, HttpMethod.GET, entity, Tag[].class);

        if (response.getStatusCode().is2xxSuccessful()) {
            Tag[] tags = response.getBody();
            if (tags != null) {
                return Arrays.stream(tags)
                        .collect(Collectors.toMap(Tag::getName, Tag::getId));
            }
        } else {
            LOGGER.error("Failed to fetch existing tags: {}", response.getStatusCode());
        }
        return new HashMap<>();
    }

    public List<Long> createTags(Map<String, Object> postMetaDict, List<String> tags) {
        String blogName = (String) postMetaDict.get("blog_name");
        String token = (String) postMetaDict.get("token");
        String apiUrl = "https://" + blogName + ".com/wp-json";
        Map<String, Long> existingTags = getExistingTags(apiUrl, token);
        List<Long> tagIds = new ArrayList<>();

        for (String tagName : tags) {
            tagName = tagName.trim();
            if (existingTags.containsKey(tagName)) {
                tagIds.add(existingTags.get(tagName));
            } else {
                Tag newTag = new Tag();
                newTag.setName(tagName);
                String requestBody = null;
                try {
                    requestBody = new ObjectMapper().writeValueAsString(newTag);
                } catch (JsonProcessingException e) {
                    throw new RuntimeException(e);
                }
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("Authorization", "Basic " + token);
                HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

                ResponseEntity<Tag> createResponse = restTemplate.postForEntity(apiUrl + "/wp/v2/tags", entity, Tag.class);
                if (createResponse.getStatusCode().is2xxSuccessful()) {
                    Tag createdTag = createResponse.getBody();
                    if (createdTag != null) {
                        tagIds.add(createdTag.getId());
                        existingTags.put(tagName, createdTag.getId());
                        LOGGER.info("Tag \"{}\" created successfully with ID {}", tagName, createdTag.getId());
                    } else {
                        LOGGER.error("Failed to create tag \"{}\". No ID returned.", tagName);
                    }
                } else {
                    LOGGER.error("Failed to create tag \"{}\". Status code: {}", tagName, createResponse.getStatusCode());
                }
            }
        }
        return tagIds;
    }
}