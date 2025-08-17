package com.example.travel.directions.dto;

import lombok.Data;

@Data
public class Stop {
    private LatLng location;
    private String name;
}
