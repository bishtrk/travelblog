package com.example.travel.directions.dto;

import lombok.Data;

import java.util.List;

@Data
public class Line {

    private List<Agency> agencies;
    private String name;
    private String shortName;
    private Vehicle vehicle;

}
