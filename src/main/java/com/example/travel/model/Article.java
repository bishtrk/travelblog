package com.example.travel.model;

import com.example.travel.model.enums.ArticleStatus;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "articles")
@Data
public class Article {

    @Id
    private String id;

    // Points back to the parent ArticleHeader
    private String articleHeaderId;
    private String articleHeaderUbId;

    //typically a article's slug + lang code
    private String ubId;

    private String languageCode;
    private Long wpArticleId;

    // Added authorId
    private String authorId;

    // Added title
    private String title;

    // Main content fields
    private String intro;
    private String body;
    private String outro;
    private String referenceLinks;

    // Article-level status & scheduling
    private ArticleStatus status;
    private LocalDateTime scheduledDate;
    private LocalDateTime publishedDate;

    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
