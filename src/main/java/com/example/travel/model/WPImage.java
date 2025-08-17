package com.example.travel.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "wp_images")
@Data
public class WPImage {

    @Id
    private String id;

    private String orientation;
    private String resolution;
    private String source;
    private Long wpImageId;
    private String caption;
    private String slug;
    private String title;

    // Embedded attribution
    private ImageAttribution attribution;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
