package com.example.travel.posts;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Map;
import java.util.List;
import java.util.Random;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class PostContentService {

    @Autowired
    private ResourceLoader resourceLoader;

    @Autowired
    private ObjectMapper objectMapper;

    public String appendToPostBody(String postBody, PostData postData) {
        if (postData.getPostIntro() == null) {
            return postBody;
        }

        String introByGpt = splitAndWrapWithTag(postData.getPostIntro(), "<p>");
        return introByGpt + postBody;
    }

    public String getPostTitle(String postTitle, PostSpecificConfig postSpecificConfig, Integer ctr) {
        String postSuffix = getPostSuffix(postSpecificConfig);
        String itemCtr = (ctr != null && ctr != 0) ? String.valueOf(ctr) + " " : "";
        String titlePrefix = getPostPrefix(postSpecificConfig);

        String prefixedTitle = (!titlePrefix.isEmpty() ? " " + titlePrefix + " " : "") + postTitle;
        String finalTitle = itemCtr + prefixedTitle + (!postSuffix.isEmpty() ? " - " + postSuffix : "");

        return finalTitle.trim();
    }

    private String getPostSuffix(PostSpecificConfig postSpecificConfig) {
        if (postSpecificConfig.getPostTitleSuffix() != null && !postSpecificConfig.getPostTitleSuffix().isEmpty()) {
            return postSpecificConfig.getPostTitleSuffix().get(new Random().nextInt(postSpecificConfig.getPostTitleSuffix().size())).trim();
        }
        return "";
    }

    private String getPostPrefix(PostSpecificConfig postSpecificConfig) {
        if (postSpecificConfig.getPostTitlePrefix() != null && !postSpecificConfig.getPostTitlePrefix().isEmpty()) {
            return postSpecificConfig.getPostTitlePrefix().get(new Random().nextInt(postSpecificConfig.getPostTitlePrefix().size())).trim();
        }
        return "";
    }

    private String splitAndWrapWithTag(String input, String tag) {
        String[] paragraphs = input.split("\n");
        StringBuilder sb = new StringBuilder();
        for (String paragraph : paragraphs) {
            sb.append(tag).append(paragraph).append("</p>");
        }
        return sb.toString();
    }

    public Map<String, String> getCommonIntro(String destination, PostSpecificConfig postSpecificConfig) {
        Map<String, Object> masterDict = getMapFromTextFile("master.txt");
        Map<String, List<String>> introDict = loadIntroJson();

        if (postSpecificConfig.getCommon_intro_elements() == null || postSpecificConfig.getCommon_intro_elements().isEmpty()) {
            return Map.of("intro", "", "intro_last_line", "");
        }

        String type = (String) masterDict.get("type");
        List<String> intro1List = introDict.get(type + "_line1");
        List<String> internalLinks = introDict.get(type + "_internal_link");
        List<String> introLastList = introDict.get(type + "_lineLast");

        if (intro1List == null || internalLinks == null || introLastList == null) {
            log.error("Intro data incomplete.");
            return Map.of("intro", "", "intro_last_line", "");
        }

        String introTemplate = intro1List.get(new Random().nextInt(intro1List.size()));
        String internalLink = internalLinks.get(new Random().nextInt(internalLinks.size())).trim();
        String intro = String.format(introTemplate, masterDict.get("parent_entity"), destination);
        intro = intro.replace("<a>", internalLink);
        intro = "<p>" + intro + "</p>";

        String introLastLineTemplate = introLastList.get(new Random().nextInt(introLastList.size()));
        String introLastLine = String.format(introLastLineTemplate, destination);
        introLastLine = "<p>" + introLastLine + "</p>";

        return Map.of("intro", intro, "intro_last_line", introLastLine);
    }

    private Map<String, Object> getMapFromTextFile(String filename) {
        var resource = resourceLoader.getResource("classpath:" + filename);
        // Implement logic to read and parse the text file into a map
        return Map.of(); // Placeholder implementation
    }

    private Map<String, List<String>> loadIntroJson() {
        try {
            var resource = resourceLoader.getResource("classpath:intro.json");
            return objectMapper.readValue(resource.getInputStream(), Map.class);
        } catch (IOException e) {
            log.error("Error loading intro JSON file.", e);
            return Map.of();
        }
    }
}