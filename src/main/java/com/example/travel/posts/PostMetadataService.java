package com.example.travel.posts;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.Map;

@Slf4j
@Service
public class PostMetadataService {

    public void configurePostMetadata(PostConfig postConfig, PostData postData, PostMeta postMeta) {
        String postTitle = replaceForbiddenCharacters(postData.getPostTitle()).replace("'", "");
        postConfig.setSlug(postTitle.replace(" ", "-"));
        postConfig.setPostTitleOrig(postData.getPostTitle());

        Long category_id = createOrGetCategory(postMeta);
        postConfig.setCategories(category_id);

        if (!postMeta.getPostTags().isEmpty()) {
            addPostTags(postMeta, postConfig);
        }
    }

    private String replaceForbiddenCharacters(String input) {
        return input.replaceAll("[^a-zA-Z0-9 ]", "");
    }

    private Long createOrGetCategory(PostMeta postMeta) {
        // Implement category creation or retrieval logic
        return 1L; // Placeholder implementation
    }

    private void addPostTags(PostMeta postMeta, PostConfig postConfig) {
        postConfig.setTags(postMeta.getPostTags());
    }
}