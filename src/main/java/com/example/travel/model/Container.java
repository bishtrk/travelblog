package com.example.travel.model;

import com.example.travel.model.enums.ContainerType;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "container")
@Data
public class Container {

    @Id
    private String id;

    //asia or japan or tokyo
    private String name;
    private ContainerType containerType;

    // For hierarchy, store parent Destination’s ID
    private String parentId;

    private String ubId;

    //parent's unique business id
    private String parentUbId;

    private LocalDateTime updatedAt;
    private LocalDateTime createdAt;

}