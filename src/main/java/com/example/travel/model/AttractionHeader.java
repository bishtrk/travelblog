package com.example.travel.model;

//import jakarta.persistence.Id;
import com.mongodb.lang.NonNull;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "attraction_headers")
@Data
public class AttractionHeader {

    @Id
    private String id;

    ////destination_attraction e.g. paris_eiffel-tower
    private String ubId;

    private String name;           // e.g. "Louvre Museum"
    private String type;           // e.g. "museum", "park"

    private String timings;        // e.g. "Mon-Fri: 9am to 6pm"
    private String entranceFees;   // e.g. "$10 for adults"

    private double latitude;
    private double longitude;

    private Double rating;            // e.g. 4.5
    private Integer popularityRanking; 
    private Integer reviewCount;

    // Instead of referencing attractions, we store the parent's ID in `Attraction`
    private String destinationId;  

    // If multiple images:
    private List<String> imageIds;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private String destinationUbId;

}
