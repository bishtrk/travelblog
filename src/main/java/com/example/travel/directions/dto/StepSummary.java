package com.example.travel.directions.dto;

import lombok.Data;

@Data
public class StepSummary {

    private String travelMode;         // e.g. "WALKING", "TRANSIT"
    private String htmlInstructions;   // combined instructions
    private String distance;           // e.g. "0.2 km"
    private String duration;           // e.g. "6 mins"

    // Transit details if applicable
    private String departureStop;
    private String arrivalStop;
    private String headsign;
    private String line;
    private Integer numStops;

    public StepSummary() {}

    public StepSummary(
            String travelMode,
            String htmlInstructions,
            String distance,
            String duration,
            String departureStop,
            String arrivalStop,
            String headsign,
            String line,
            Integer numStops
    ) {
        this.travelMode = travelMode;
        this.htmlInstructions = htmlInstructions;
        this.distance = distance;
        this.duration = duration;
        this.departureStop = departureStop;
        this.arrivalStop = arrivalStop;
        this.headsign = headsign;
        this.line = line;
        this.numStops = numStops;
    }

    // getters / setters ...
}

