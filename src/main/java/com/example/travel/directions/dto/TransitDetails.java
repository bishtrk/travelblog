package com.example.travel.directions.dto;

import lombok.Data;


@Data
public class TransitDetails {

    private Stop arrivalStop;
    private TimeObject arrivalTime;
    private Stop departureStop;
    private TimeObject departureTime;
    private String headsign;
    private Line line;
    private int numStops;
    private String tripShortName;


}
