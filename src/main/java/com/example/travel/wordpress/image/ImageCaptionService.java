package com.example.travel.wordpress.image;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ImageCaptionService {

    public String buildImageCaption(String imageQuery, Map<String, Object> imageDict) {
        imageQuery = imageQuery.trim();
        if (imageDict.isEmpty()) {
            return imageQuery;
        }

        String foreignLandingUrl = (String) imageDict.getOrDefault("foreign_landing_url", "");
        String creatorUrl = (String) imageDict.getOrDefault("creator_url", "");
        String creator = (String) imageDict.getOrDefault("creator", "");
        String license = (String) imageDict.getOrDefault("license", "");
        String licenseVersion = (String) imageDict.getOrDefault("license_version", "");

        if (creator.isEmpty()) {
            return imageQuery;
        }

        String licenseInfo = license;
        if (!licenseVersion.isEmpty()) {
            licenseInfo += " " + licenseVersion;
        }

        String attrib;
        if (!foreignLandingUrl.isEmpty()) {
            attrib = String.format("<a href=\"%s\">pic</a> by %s. %s", foreignLandingUrl, creator, licenseInfo);
        } else if (!creatorUrl.isEmpty()) {
            attrib = String.format("<a href=\"%s\">pic</a> by %s. %s", creatorUrl, creator, licenseInfo);
        } else {
            attrib = String.format("by %s. %s", creator, licenseInfo);
        }

        String caption = imageQuery + ". " + attrib;
        return caption;
    }
}