package com.example.travel.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "authors")
@Data
public class Author {

    @Id
    private String id;

    private String name;   // e.g. "John Doe"
    private Long wpId;     // WordPress author ID
    private String bio;
    private String languageCode;

    private String website;
}
