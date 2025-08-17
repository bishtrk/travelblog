package com.example.travel.directions.dto;

import lombok.Data;

import java.util.List;

@Data
public class Step {
    private ValueText distance;
    private ValueText duration;
    private LatLng endLocation;
    private String htmlInstructions;
    private Polyline polyline;
    private LatLng startLocation;
    private String travelMode;
    private List<Step> steps; // sub-steps (especially for walking steps)

    // Transit details if travel_mode = "TRANSIT"
    private TransitDetails transitDetails;

    // Some steps have building_level, maneuver, etc.:
    private BuildingLevel buildingLevel;
    private String maneuver;

    // Getters, Setters, Constructors...

}
