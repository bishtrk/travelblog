package com.example.travel.core.dto.wp;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WpCategoryTagRequest {
    private String name;
    // Optional: slug, description, parent, etc.
}
