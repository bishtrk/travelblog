package com.example.travel.core.dto.wp;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

/**
 * Represents the body we send to WP when creating/updating a post.
 * We'll only include non-null fields.
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WpPostRequest {

    private String title;
    private String content;
    private String slug;
    private String status;
    private String date;
    private List<Long> categories;  // WP category IDs
    private List<Long> tags;        // WP tag IDs
    private Long author;           // WP author ID
    // etc. other fields as needed

}
