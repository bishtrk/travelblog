package com.example.travel.core.dto.wp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class WpCategoryTagResponse {
    private Long id;
    private String name;
    private String slug;
    private String description;
    private Long parent;
    private Integer count;
    // etc. if needed
}