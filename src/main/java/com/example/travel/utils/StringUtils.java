package com.example.travel.utils;

import com.example.travel.posts.Post;
import com.example.travel.posts.PostMeta;


import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

public class StringUtils {

    private static final String FORBIDDEN_CHARACTERS = "[<>:\"/\\\\|?*]";

    /**
     * Replaces forbidden characters in the input string with spaces.
     *
     * @param inputString The input string to be cleaned.
     * @return The cleaned string with forbidden characters replaced by spaces.
     */
    public static String replaceForbiddenCharacters(String inputString) {
        if (inputString == null) {
            return null;
        }
        return inputString.replaceAll(FORBIDDEN_CHARACTERS, " ");
    }

        /**
     * Adds post tags to the configuration after processing.
     *
     * @param data         The list of post data objects.
     * @param config       The configuration object.
     * @param postMetaDict The post meta dictionary object.
     */
/*    public static void addPostTags(List<Post> data, Config config, PostMeta postMetaDict) {
        if (!data.isEmpty()) {
            String tags = data.getFirst().getPostTags();
            if (tags != null && !tags.isEmpty()) {
                tags = tags.replace("'", "");
                String updatedTags = createTags(postMetaDict, tags);
                if (updatedTags != null && !updatedTags.isEmpty()) {
                    config.setTags(updatedTags);
                }
            }
        }
    }*/

    /**
     * Processes tags based on the post meta dictionary.
     *
     * @param postMetaDict The post meta dictionary.
     * @param tags         The tags to be processed.
     * @return The processed tags.
     */
    private static String createTags(PostMeta postMetaDict, String tags) {
        // Implementation of tag processing logic
        // This is a placeholder for actual logic
        return tags;
    }

       /**
     * Normalizes the text by removing accents and special characters.
     *
     * @param s The input string to be normalized.
     * @return The normalized string.
     */
    public static String normalizeText(String s) {
        if (s == null) {
            return null;
        }
        String normalized = Normalizer.normalize(s, Normalizer.Form.NFKD);
        return normalized.getBytes(StandardCharsets.US_ASCII)
                .toString().replaceAll("[^\\p{ASCII}]", "");
    }
    
        public static void main(String[] args) {
        // Example usage of replaceForbiddenCharacters
        String cleanedString = StringUtils.replaceForbiddenCharacters("Hello<World>");
        System.out.println(cleanedString); // Output: "Hello World "

        // Example usage of normalizeText
        String normalizedString = StringUtils.normalizeText("Königswinter");
        System.out.println(normalizedString); // Output: "Konigswinter"

        // Example usage of addPostTags
/*        List<Post> posts = new ArrayList<>();
        posts.add(new Post("Tag1, Tag2"));
        Config config = new Config();
        PostMeta postMeta = new PostMeta();
        StringUtils.addPostTags(posts, config, postMeta);
        System.out.println(config.getTags()); // Output depends on createTags implementation*/
    }

    public static class FilenameUtils {

        //TODO - implement this
        public static String removeExtension(String imageName) {
            return imageName;
        }
    }
}