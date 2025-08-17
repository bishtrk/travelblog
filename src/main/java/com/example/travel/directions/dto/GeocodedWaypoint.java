package com.example.travel.directions.dto;

import lombok.Data;

import java.util.List;

@Data
public class GeocodedWaypoint {
    private String geocoderStatus;
    private String placeId;
    private Boolean partialMatch;    // optional
    private List<String> types;

    // Getters, Setters, Constructors ...
}

