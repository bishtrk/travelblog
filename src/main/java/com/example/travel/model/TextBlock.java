package com.example.travel.model;

import java.time.LocalDateTime;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "text_blocks")
@Data
public class TextBlock {
    @Id
    private String id;

    private String articleId;  // Now references the new Article document

    private String content;
    private String type;         // e.g. "paragraph", "quote", etc.
    private String languageCode;
    private String position;     // e.g. "top", "bottom"

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private String ubId;
}
