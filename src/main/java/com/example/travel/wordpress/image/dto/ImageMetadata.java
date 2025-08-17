package com.example.travel.wordpress.image.dto;

import lombok.Data;

@Data
public class ImageMetadata {
    private String imageUrl;
    private String foreignLandingUrl;
    private String creatorUrl;
    private String creator;
    private String licenseUrl;
    private String license;
    private String licenseVersion;

    public ImageMetadata(String imageUrl, String foreignLandingUrl, String creatorUrl, String creator, String licenseUrl, String license, String licenseVersion) {
        this.imageUrl = imageUrl;
        this.foreignLandingUrl = foreignLandingUrl;
        this.creatorUrl = creatorUrl;
        this.creator = creator;
        this.licenseUrl = licenseUrl;
        this.license = license;
        this.licenseVersion = licenseVersion;
    }

    // Getters and setters omitted for brevity
}