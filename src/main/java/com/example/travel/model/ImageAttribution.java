package com.example.travel.model;

import lombok.Data;

/**
 * Embedded attribution info for WPImage.
 */
@Data
public class ImageAttribution {

    private String creatorUrl;
    private String creator;
    private String licenseUrl;
    private String foreignLandingUrl;
    private String license;
    private String licenseVersion;
}
