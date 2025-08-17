package com.example.travel.posts;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class OutputGeneratorService {

    @Autowired
    private ConfigProperties config;

    @Autowired
    private ResourceLoader resourceLoader;

    public String generateOutputString(List<Post> data, PostMeta postMeta) {
        String blogName = postMeta.getBlogName();
        String postTitle = data.get(0).getPostTitle();
        String destination = "";
        if (data.get(0).getDestination() != null) {
            destination = data.get(0).getDestination();
        }
        config.setDestination(destination);

        String outputStr = "";
        int ctr = 0;

        // Load intro JSON and master map
        Map<String, String> introDict = loadIntroJson();
        Map<String, String> masterDict = getMapFromTextFile("input/master.txt");

        List<String> keyNamesBlankList = Arrays.asList(config.getMakeKeyNamesBlank().toLowerCase().split(", "));
        List<String> makeValueForTheKeyBoldList = Arrays.asList(config.getMakeValueForTheKeyBold().split(", "));
        List<String> h2Items = Arrays.asList(config.getH2Items().split(", "));
        List<String> h3Items = Arrays.asList(config.getH3Items().split(", "));
        List<String> skipContentKeys = Arrays.asList(config.getSkipContentKey().split(", "));
        List<String> headingItems = Arrays.asList(config.getHeadingItems().split(", "));

        for (Post post : data) {
            for (Map<String, String> content : post.getPostContent()) {
                for (Map.Entry<String, String> entry : content.entrySet()) {
                    String key = entry.getKey();
                    String value = entry.getValue();
                    if (key.equalsIgnoreCase("brief:") || key.equalsIgnoreCase("brief")) {
                        continue;
                    }
                    if (skipContentKeys.contains(key.strip())) {
                        continue;
                    }
                    if (key.equals("Thing") || key.equals("title")) {
                        ctr++;
//                        outputStr = buildItemTitleNImage(key, config, value, ctr, outputStr);
                        continue;
                    }
                    if (!value.isEmpty()) {
                        // TODO
                       // outputStr = buildItemContent(key, config, value, ctr, outputStr);
                    }
                }
                if (config.isInsertFillerWithKw() && ctr % config.getInsertFillerWithKwAfterEveryXAttraction() == 0) {
                    String fillerWithKw = getRandomFillerWithKws().replace("destination", destination);
                    outputStr += fillerWithKw + "<br>";
                }
                outputStr += "<br>";
            }
        }
        return outputStr;
    }

    private Map<String, String> loadIntroJson() {
        // Implementation to load intro JSON
        return new HashMap<>();
    }

    private Map<String, String> getMapFromTextFile(String filePath) {
        // Implementation to load map from text file
        return new HashMap<>();
    }

    private String buildItemTitleNImage(String key, ConfigProperties config, String content, int ctr, String outputStr) {
        // Implementation for building item title and image
        return outputStr;
    }

    public String buildItemContent(String key, ConfigProperties config, String content, int ctr, boolean buildOnlyImageUrls, int imagesLimit, String blogName, PostMeta postMeta, List<String> h2Items, List<String> h3Items, List<String> makeValueForTheKeyBoldList, List<String> keyNamesBlankList, String postTitle, String outputStr) {
        String contentVal = content.trim();

        // Specific replacements for 'springteacher'
        if ("springteacher".equals(blogName)) {
            contentVal = contentVal.replace("<", "&lt;")
                                   .replace(">", "&gt;");
        }

        contentVal = paragraphFormatter(contentVal);

        if (!"springteacher".equals(blogName)) {
            contentVal = contentVal.replace("\n", "<p></p>");
        }

        // Replace h2 items
        for (String item : h2Items) {
            contentVal = contentVal.replace(item, "<h2>" + item + "</h2>");
        }

        // Replace h3 items
        for (String item : h3Items) {
            contentVal = contentVal.replace(item, "<h3>" + item + "</h3>");
        }

        // Remove items from makeValueForTheKeyBoldList
        for (String item : makeValueForTheKeyBoldList) {
            contentVal = contentVal.replace(item, "");
        }

        // Append to outputStr based on conditions
        if (config.isHideAllKeys() || keyNamesBlankList.contains(key.toLowerCase())) {
            outputStr += contentVal + "<br><br>";
        } else {
            if ("Day Number".equals(key)) {
                key = postTitle + " - " + key.replace("Number", "");
                outputStr += "<h2>" + key + " " + contentVal + "</h2><br><br>";
            } else {
                if ("springteacher".equals(blogName)) {
                    key = key.replace(":", "");
                } else {
                    key = key + ":";
                }
                outputStr += "<b>" + key + "</b> " + contentVal + "<br><br>";
            }
        }

        return outputStr;
    }

    private String paragraphFormatter(String content) {
        // Implement paragraph formatting logic here
        // For example, wrapping paragraphs in <p> tags
        return content; // Placeholder implementation
    }

    private String getRandomFillerWithKws() {
        // Implementation to get a random filler with keywords
        return "";
    }

    public String generateOutputStringAlt(List<Post> data, PostMeta postMeta) {
        String blogName = postMeta.getBlogName();
        String postTitle = data.get(0).getPostTitle();
        String destination = data.get(0).getDestination() != null ? data.get(0).getDestination() : "";

        config.setDestination(destination);

        String outputStr = "";
        int ctr = 0;

        Map<String, String> introDict = loadIntroJson();
        Map<String, String> masterDict = getMapFromTextFile("input/master.txt");

        List<String> keyNamesBlankList = Arrays.asList(config.getMakeKeyNamesBlank().toLowerCase().split(", "));
        List<String> makeValueForTheKeyBoldList = Arrays.asList(config.getMakeValueForTheKeyBold().split(", "));
        List<String> h2Items = Arrays.asList(config.getH2Items().split(", "));
        List<String> h3Items = Arrays.asList(config.getH3Items().split(", "));
        List<String> skipContentKeys = Arrays.asList(config.getSkipContentKey().split(", "));
        List<String> headingItems = Arrays.asList(config.getHeadingItems().split(", "));

        for (Post post : data) {
            for (Map<String, String> content : post.getPostContent()) {
                for (Map.Entry<String, String> entry : content.entrySet()) {
                    String key = entry.getKey();
                    String value = entry.getValue();
                    if (key.equalsIgnoreCase("brief:") || key.equalsIgnoreCase("brief")) {
                        continue;
                    }
                    if (skipContentKeys.contains(key.strip())) {
                        continue;
                    }
                    if (key.equals("Thing") || key.equals("title")) {
                        ctr++;
                        outputStr = buildItemTitleNImage(key, config, value, ctr, outputStr);
                        continue;
                    }
                    if (!value.isEmpty()) {
                        outputStr = buildItemContent(key, config, value, ctr, outputStr);
                    }
                }
                if (config.isInsertFillerWithKw() && ctr % config.getInsertFillerWithKwAfterEveryXAttraction() == 0) {
                    String fillerWithKw = getRandomFillerWithKws().replace("destination", destination);
                    outputStr += fillerWithKw + "<br>";
                }
                outputStr += "<br>";
            }
        }
        return outputStr;
    }

    private String buildItemTitleNImageAlt(String key, ConfigProperties config, String content, int ctr, String outputStr) {
        config.setImageQuery(content.trim());

        String imageHtml = "";
        if (config.isBuildOnlyImageUrls()) {
            String imageUrl = buildImageUrl(config.getBlogName(), config);
            imageHtml = "<br>" + generateFigureHtml(imageUrl, config.getImageQuery(), config.getImageQuery());
        } else if (config.getImagesLimit() > 0 && ctr < config.getImagesLimit()) {
            imageHtml = getImageHtml(config, content);
        }

        String listCounter = "";
        if (config.isListicle()) {
            listCounter = ctr + ". ";
        }

        outputStr += "<h2>" + listCounter + content.trim() + "</h2>" + imageHtml;

        return outputStr;
    }

    private String buildItemContent(String key, ConfigProperties config, String content, int ctr, String outputStr) {
        String contentVal = content.trim();

        if ("springteacher".equals(config.getBlogName())) {
            contentVal = contentVal.replace("<", "&lt;")
                    .replace(">", "&gt;");
        }

        contentVal = paragraphFormatter(contentVal);

        if (!"springteacher".equals(config.getBlogName())) {
            contentVal = contentVal.replace("\n", "<p></p>");
        }

        for (String item : config.getH2Items().split(", ")) {
            contentVal = contentVal.replace(item, "<h2>" + item + "</h2>");
        }

        for (String item : config.getH3Items().split(", ")) {
            contentVal = contentVal.replace(item, "<h3>" + item + "</h3>");
        }

        for (String item : config.getMakeValueForTheKeyBold().split(", ")) {
            contentVal = contentVal.replace(item, "");
        }

        //TODO
        /*if (config.isHideAllKeys() || config.getKeyNamesBlank().toLowerCase().split(", ").contains(key.toLowerCase())) {
            outputStr += contentVal + "<br><br>";
        } else {
            if ("Day Number".equals(key)) {
                key = config.getPostTitle() + " - " + key.replace("Number", "");
                outputStr += "<h2>" + key + " " + contentVal + "</h2><br><br>";
            } else {
                if ("springteacher".equals(config.getBlogName())) {
                    key = key.replace(":", "");
                } else {
                    key = key + ":";
                }
                outputStr += "<b>" + key + "</b> " + contentVal + "<br><br>";
            }
        }*/
        return outputStr;
    }

    private String buildImageUrl(String blogName, ConfigProperties config) {
        String imageQuery = config.getImageQuery()
                .replace(" ", "-")
                .replaceAll("-+", "-")
                .replace("'", "")
                .replace("(", "")
                .replace(")", "")
                .replace("\"", "");
        String destination = config.getDestination().replace(" ", "-").toLowerCase();
        return "https://" + blogName + ".com/wp-content/uploads/" + imageQuery + "-" + destination + ".jpg";
    }

    private String generateFigureHtml(String imageUrl, String caption, String altText) {
        return "<figure><img src=\"" + imageUrl + "\" alt=\"" + altText + "\"><figcaption>" + caption + "</figcaption></figure>";
    }

    private String getImageHtml(ConfigProperties config, String content) {
        // Implementation to retrieve image HTML
        return "";
    }
}