package com.example.travel.directions.model;


import com.example.travel.directions.dto.GeocodedWaypoint;
import com.example.travel.directions.dto.Route;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.List;

/**
 * Represents the entire Google Directions JSON.
 */
@Document(collection = "detailed_directions")
@Data
public class DetailedDirections {

    @Id
    private String id;

    private String status;
    private List<GeocodedWaypoint> geocodedWaypoints;
    private List<Route> routes;

    // Constructors, getters, setters omitted

    // Inner classes or separate classes for:
    //   GeocodedWaypoint, Route, Leg, Step, TransitDetails, etc.
    // ...
}

