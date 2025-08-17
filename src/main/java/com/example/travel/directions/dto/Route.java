package com.example.travel.directions.dto;


import lombok.Data;

import java.util.List;

@Data
public class Route {
    private Bounds bounds;
    private String copyrights;
    private List<Leg> legs;
    private OverviewPolyline overviewPolyline;
    private String summary;
    private List<String> warnings;
    private List<Integer> waypointOrder;

    // Getters, Setters, Constructors...
}

