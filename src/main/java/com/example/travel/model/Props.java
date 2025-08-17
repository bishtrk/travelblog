package com.example.travel.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class Props {

private String title;

@JsonProperty("Description")
private String description;

@JsonProperty("What's nearby")
private String whatsNearby;

    @JsonProperty("What to see or do")
    private String whatToSeeOrDo;

    @JsonProperty("Don't miss")
    private String dontMiss;

}
