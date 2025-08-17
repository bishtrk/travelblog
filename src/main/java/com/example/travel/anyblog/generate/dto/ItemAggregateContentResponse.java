package com.example.travel.anyblog.generate.dto;

import com.example.travel.core.enums.Website;
import com.example.travel.model.*;
import lombok.Data;

import java.util.List;

/**
 * Holds everything needed to build the post content:
 * - Destination info
 * - Lists of attraction headers (and matching localized attractions)
 * - Possibly a single Category or multiple
 * - Tags
 * - Author 
 * - Website details
 */
@Data
public class ItemAggregateContentResponse {

    private Container container;

    private List<Item> items;

    // For category & tag references
    private Category category;   // or multiple categories, if desired
    private List<Tag> tags;

    // Possibly one or more authors
    private Author author;

    // Website info
    private Website website;
}
