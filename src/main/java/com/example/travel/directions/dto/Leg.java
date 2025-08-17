package com.example.travel.directions.dto;

import lombok.Data;
import java.util.List;

@Data
public class Leg {
    private TimeObject arrivalTime;
    private TimeObject departureTime;
    private ValueText distance;
    private ValueText duration;
    private String endAddress;
    private LatLng endLocation;
    private String startAddress;
    private LatLng startLocation;
    private List<Step> steps;

    // traffic_speed_entry and via_waypoint are arrays; we can store them if needed:
    // private List<?> trafficSpeedEntry;
    // private List<?> viaWaypoint;

    // Getters, Setters, Constructors...
}

