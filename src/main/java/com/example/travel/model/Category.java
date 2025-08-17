package com.example.travel.model;

import lombok.Data;
import org.springframework.cglib.core.Local;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "categories")
@Data
public class Category {

    @Id
    private String id;

    private String name;    // "Travel Guides"
    private Long wpId;      // WordPress category ID
    private String ubId;
    
    // Child referencing the parent:
    private String website;

    private LocalDateTime updatedAt;
    private LocalDateTime createdAt;
}
