package com.example.travel.directions.model;



import lombok.Data;

import java.util.List;

/**
 * Represents a single location, which can be an origin or a destination.
 * It can hold both city-level data or specific points (like airports, stations).
 */
@Data
public class Location {

    private double lat;
    private double lng;

    // e.g. "Brussels Airport (BRU)", "Gare du Nord", "London", etc.
    private String name;

    // Whether this is an ORIGIN or a DESTINATION
    private LocationEnd locationEnd;

    // e.g. "ChIJ7XVSxL7dw0cR5CV_Dj5OUSQ" from geocoded_waypoints
    private String placeId;

    // Types such as "airport", "establishment", "point_of_interest", etc.
    // You can store them as Strings or as an enum.
    private List<String> locationTypes;

    public Location() {}

    public Location(double lat, double lng, String name, LocationEnd locationEnd,
                    String placeId, List<String> locationTypes) {
        this.lat = lat;
        this.lng = lng;
        this.name = name;
        this.locationEnd = locationEnd;
        this.placeId = placeId;
        this.locationTypes = locationTypes;
    }

    // Getters and setters ...

    // toString, equals, hashCode (optional)
}

