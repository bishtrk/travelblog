package com.example.travel.core.dto;

import lombok.Data;

@Data
public class RepublishRequest {
    private String articleId;
    private String reason;
}
