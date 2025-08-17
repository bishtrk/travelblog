package com.example.travel.core.dto;

import com.example.travel.core.enums.Website;
import com.example.travel.model.Destination;
import com.example.travel.model.AttractionHeader;
import com.example.travel.model.Attraction;
import com.example.travel.model.Category;
import com.example.travel.model.Tag;
import com.example.travel.model.Author;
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
public class AggregateContentResponse {

    private Destination destination;
    private List<AttractionHeader> attractionHeaders;
    private List<Attraction> attractions; 

    // For category & tag references
    private Category category;   // or multiple categories, if desired
    private List<Tag> tags;

    // Possibly one or more authors
    private Author author;

    // Website info
    private Website website;
}
