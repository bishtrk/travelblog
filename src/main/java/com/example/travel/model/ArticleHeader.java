package com.example.travel.model;

import com.example.travel.core.enums.PostType;
import com.example.travel.model.enums.ArticleType;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "article_headers")
@Data
public class ArticleHeader {

    @Id
    private String id;

    private String internalTitle;
    
    // Removed ArticleStatus (per request)
    // Removed authorId (per request)
    // Added slug
    private String slug;

    //will be the slug
    private String ubId;

    // References to other entities by ID
    private String website;
    private String destinationId;

    // Now storing the enums directly
    private PostType articleType;

    // Category & tag IDs
    private String categoryId;

    private List<String> tagIds;

    // Featured & additional images
    private String featuredImageId;
    private List<String> imageIds;

    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String postTitle;

    private String destinationUbId;

    private String containerUbId;
    private String containerId;

}
