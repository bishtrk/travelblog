package com.example.travel.core.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SchedulePublishRequest {
    private String articleId;
    private boolean forcePublish;  // override existing schedule
    private LocalDateTime desiredPublishDate;
    // or something to indicate how many days in future, etc.
}