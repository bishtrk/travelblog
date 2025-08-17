package com.example.travel.posts;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Map;
import java.util.List;
import java.util.Random;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class PostContentServicev3 {

    @Autowired
    private ResourceLoader resourceLoader;

    @Autowired
    private ObjectMapper objectMapper;

    public String findDestinationFromPostUrl(String url, String separator) {
        if (separator == null) {
            separator = "-";
        }
        Pattern pattern = Pattern.compile("things-to-do-in-(.+)");
        Matcher matcher = pattern.matcher(url);
        if (matcher.find()) {
            String destinationName = matcher.group(1).replaceAll("/", "").replace('-', ' ');
            return destinationName;
        } else {
            log.error("'Destination is blank as things-to-do-in' not found in the URL: " + url);
            return "";
        }
    }

    public Map<String, String> buildCommonIntro(String destination, Map<String, Object> postSpecificDict) {
        Map<String, Object> masterDict = getMapFromTextFile("master.txt");
        Map<String, List<String>> introDict = loadIntroJson();

        if (!postSpecificDict.containsKey("common_intro_elements") || 
            ((List<?>) postSpecificDict.get("common_intro_elements")).isEmpty()) {
            return Map.of("intro", "", "intro_last_line", "");
        }

        String type = (String) masterDict.get("type");
        List<String> intro1List = introDict.get(type + "_line1");
        List<String> internalLinks = introDict.get(type + "_" + "internal_link");
        List<String> introLastList = introDict.get(type + "_" + "lineLast");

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
        // This is a placeholder implementation
        return Map.of();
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