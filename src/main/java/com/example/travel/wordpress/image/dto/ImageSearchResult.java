package com.example.travel.wordpress.image.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
public class ImageSearchResult {
    private String imageUrl;
    private Map<String, Object> metadata;
}
