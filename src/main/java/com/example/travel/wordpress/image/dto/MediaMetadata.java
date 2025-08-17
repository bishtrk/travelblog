package com.example.travel.wordpress.image.dto;

public class MediaMetadata {
    private Long mediaId;
    private String imageUrl;
    private boolean imageExists;
    private String mediaCaption;

    public MediaMetadata(Long mediaId, String imageUrl, boolean imageExists, String mediaCaption) {
        this.mediaId = mediaId;
        this.imageUrl = imageUrl;
        this.imageExists = imageExists;
        this.mediaCaption = mediaCaption;
    }

    // Getters and setters
}