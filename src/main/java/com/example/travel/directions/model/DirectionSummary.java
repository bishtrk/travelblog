package com.example.travel.directions.model;

import com.example.travel.directions.dto.LegSummary;
import com.example.travel.model.Destination;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DBRef;

import java.util.List;


@NoArgsConstructor
@RequiredArgsConstructor
@AllArgsConstructor

@Data
@Document(collection = "directions_summary")
public class DirectionSummary {

    @Id
    private String id;

    private Destination originRef;

    private Location origin;
    private Location destination;

    // Keep the friendly names here too for quick access
    private String originName;
    private String destinationName;

    // Summarized legs
    private List<LegSummary> legs;

    public DirectionSummary(Destination originRef,
                            String originName, String destinationName,
                            List<LegSummary> legs) {
        this.originRef = originRef;
        this.originName = originName;
        this.destinationName = destinationName;
        this.legs = legs;
    }
}

