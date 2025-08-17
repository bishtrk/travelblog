package com.example.travel.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "tags")
@Data
public class Tag {

    @Id
    private String id;

    private String ubId;

    private String name;    // e.g. "Museums", "History"
    private Long wpId;      // WordPress tag ID

    private String website;

    private LocalDateTime updatedAt;
    private LocalDateTime createdAt;
}
