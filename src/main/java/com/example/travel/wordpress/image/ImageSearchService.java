package com.example.travel.wordpress.image;

import com.example.travel.wordpress.image.dto.ImageSearchResult;

public interface ImageSearchService {
    ImageSearchResult searchImage(String query);
}