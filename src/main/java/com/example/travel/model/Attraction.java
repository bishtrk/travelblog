package com.example.travel.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "attractions")
@Data
public class Attraction {

    @Id
    private String id;

    private String title;           // e.g. "Louvre Museum"

    @JsonProperty("What to see or do")
    private String whatToSeeOrDo;

    @JsonProperty("Don't miss")
    private String dontMiss;

    @JsonProperty("What is it")
    private String whatIsIt;

    @JsonProperty("Insider travel tips")
    private String insiderTravelTips;

    private String languageCode;      // e.g. "en", "es"

    //destination_attraction_languagecode
    private String ubId;

    // Link to the "header" document (AttractionHeader)
    private String attractionHeaderId;

    /*    private String description;
    private String highlight;
    private String recommendation;
    private String tip;*/

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String attractionHeaderUbId;

}
