package com.example.travel.directions.model;

import com.example.travel.directions.dto.GeocodedWaypoint;
import com.example.travel.directions.dto.Route;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.List;

@Document(collection = "directions")
@Data
public class Directions {

    @Id
    private String id; // MongoDB document ID

    private String status;
    private List<GeocodedWaypoint> geocodedWaypoints;
    private List<Route> routes;

    // Getters and Setters ...

    // Constructors (default + possibly all-args)...

}

