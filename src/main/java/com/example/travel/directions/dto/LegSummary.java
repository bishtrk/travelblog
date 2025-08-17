package com.example.travel.directions.dto;


import lombok.Data;

import java.util.List;
@Data
public class LegSummary {

    private String distance;    // e.g. "14.6 km"
    private String duration;    // e.g. "31 mins"
    private List<StepSummary> steps;

    public LegSummary() {}

    public LegSummary(String distance, String duration, List<StepSummary> steps) {
        this.distance = distance;
        this.duration = duration;
        this.steps = steps;
    }

}

