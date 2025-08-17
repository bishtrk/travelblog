package com.example.travel.model;

import com.example.travel.anyblog.generate.dto.ItemType;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "items")
@Data
public class Item {
    @Id
    private String id;

    private String title;           // e.g. "Louvre Museum"

    private ItemType type;           // e.g. "museum", "park"
    //destination_attraction_languagecode
    private String ubId;

    private Props props;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private String containerId;
    private String containerUbId;

}
