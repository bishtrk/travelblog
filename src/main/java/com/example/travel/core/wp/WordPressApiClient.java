package com.example.travel.core.wp;

import java.time.LocalDateTime;

import com.example.travel.core.enums.Website;
import com.example.travel.model.Article;
import com.example.travel.model.ArticleHeader;


public interface WordPressApiClient {

        // Category / Tag operations
    Long findCategoryIdByName(String categoryName, Website website);
    Long createCategory(String categoryName, Website website);

    Long findTagIdByName(String tagName, Website website);
    Long createTag(String tagName, Website website);

    // Media / Image
    Long findMediaIdByName(String mediaName, Website website);
    Long uploadMedia(byte[] imageBytes, String fileName, Website website);

    // Post
    Long createPost(ArticleHeader header, Article article, Long catId, Website website, LocalDateTime publishDateTime, boolean forcePublish);
    Long updatePost(Long wpPostId, ArticleHeader header, Article article, Long catId, Website website, LocalDateTime publishDateTime, boolean forcePublish);
}
