package com.example.travel.model;

import com.example.travel.core.enums.PostType;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Stores a record linking a source destination to one or more target destinations,
 * for a given website + postType. We track whether it's fully "linked" or not.
 */
@Document(collection = "interlinking")
@Data
@CompoundIndex(name = "unique_source_website_posttype",
        def = "{'sourceDest': 1, 'website': 1, 'postType': 1}",
        unique = true)
public class Interlinking {

    @Id
    private String id;

    // The "source" destination (ubId or name). e.g. "france_paris"
    private String sourceDest;

    // The "targets" we link to. Could be just 2 items or many
    private List<String> targetDest;

    // Additional columns
    private String website;      // e.g. "MY_TRAVEL_BLOG"
    private PostType postType;   // e.g. THINGS_TO_DO, etc.

    private boolean linkedFlag;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

