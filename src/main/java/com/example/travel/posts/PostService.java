package com.example.travel.posts;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
public class PostService {

    @Autowired
    private PostMetadataService postMetadataService;

    @Autowired
    private PostContentService postContentService;

    @Autowired
    private UrlParsingService urlParsingService;

    public PostConfig buildPostConfiguration(
            PostData postData,
            PostMeta postMeta,
            PostSpecificConfig postSpecificConfig,
            String masterPromptFile,
            Integer ctr) {

        PostConfig postConfig = new PostConfig();

        // Configure post metadata
        postMetadataService.configurePostMetadata(postConfig, postData, postMeta);

        // Determine title based on isTechBlog
        if (postData.isTechBlog()) {
            ctr = null;
        }
        String postTitleGenerated = postContentService.getPostTitle(postData.getPostTitle(), postSpecificConfig, ctr);
        postConfig.setTitle(postTitleGenerated);

        // Append common intro to post body
        String destination = urlParsingService.findDestinationFromPostUrl(postData.getPostUrl());
        Map<String, String> introParts = postContentService.getCommonIntro(destination, postSpecificConfig);
        String postBody = postData.getPostBody();
        String appendedBody = postContentService.appendToPostBody(postBody, postData);
        appendedBody = introParts.get("intro") + appendedBody + introParts.get("intro_last_line");
        postConfig.setPostBody(appendedBody);

        return postConfig;
    }

    public Map<String, Object> buildPostElements(
            String postTitle,
            boolean isTechBlog,
            boolean isFlexiJsonBlog,
            Map<String, Object> postConfig,
            Map<String, Object> data,
            Map<String, Object> postMetaDict,
            String masterPromptFile,
            Integer ctr) {

        // Replace forbidden characters in postTitle
        postTitle = replaceForbiddenCharacters((String) data.get("postTitle"));
        postTitle = postTitle.replace("'", "");

        // Create or get existing category
        Object category_id = createOrGetCategory(postMetaDict);
        if (category_id != null) {
            postConfig.put("categories", category_id);
        }

        // Add post tags if available
        if (data.containsKey("postTags")) {
            addPostTags(data, postConfig, postMetaDict);
        }

        // Set slug
        postConfig.put("slug", postTitle.replace(" ", "-"));

        // Set original post title
        postConfig.put("post_title_orig", data.get("postTitle"));

        // Determine title based on isTechBlog
        if (isTechBlog) {
            ctr = null;
        }
        String postTitleGenerated = getPostTitle(postTitle, masterPromptFile, ctr);
        postConfig.put("title", postTitleGenerated);

        return postConfig;
    }

    public String appendToPostBody(String postBody, Map<String, Object> data) {

        if (!data.containsKey("postIntro")) {
            return postBody;
        }

        String introByGpt = splitAndWrapWithTag((String) data.get("postIntro"), "<p>");

        // Currently, my_intro and my_intro_last_line are empty
        String myIntro = "";
        String myIntroLastLine = "";

        // TODO: Implement postConclusion if needed

        String postFinal = myIntro + introByGpt + myIntroLastLine + postBody;
        return postFinal;
    }

    // Helper methods

    private String replaceForbiddenCharacters(String input) {
        // Implement forbidden character replacement logic
        return input.replaceAll("[^a-zA-Z0-9 ]", "");
    }

    private Object createOrGetCategory(Map<String, Object> postMetaDict) {
        // Implement category creation or retrieval logic
        // For demonstration, return a dummy category ID
        return 1;
    }

    private void addPostTags(Map<String, Object> data, Map<String, Object> postConfig, Map<String, Object> postMetaDict) {
        // Implement tag addition logic
        // For demonstration, set an empty list
        postConfig.put("tags", new java.util.ArrayList<>());
    }

    private String getPostTitle(String postTitle, String masterPromptFile, Integer ctr) {
        // Implement title generation logic
        // For demonstration, return the original postTitle
        return postTitle;
    }

    private String splitAndWrapWithTag(String input, String tag) {
        // Split the input into paragraphs and wrap each with the tag
        String[] paragraphs = input.split("\n");
        StringBuilder sb = new StringBuilder();
        for (String paragraph : paragraphs) {
            sb.append(tag).append(paragraph).append("</p>");
        }
        return sb.toString();
    }
}