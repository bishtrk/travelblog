package com.example.travel.model;

import com.example.travel.model.enums.DestinationType;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "destinations")
@Data
public class Destination {

    @Id
    private String id;

    //asia or japan or tokyo
    private String name;
    private DestinationType destinationType;

    // For hierarchy, store parent Destination’s ID
    private String parentId;

    private String ubId;

    //parent's unique business id
    private String parentUbId;

    // Additional metadata if desired
    // private String isoCode;
    // private Double latitude;
    // private Double longitude;

    private LocalDateTime updatedAt;
    private LocalDateTime createdAt;

}