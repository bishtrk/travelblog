package com.example.travel.posts;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "config")
@Data
public class ConfigProperties {
    private String blogName;
    private String postTitle;
    private String destination;
    private String makeKeyNamesBlank;
    private String makeValueForTheKeyBold;
    private String h2Items;
    private String h3Items;
    private String skipContentKey;
    private String headingItems;
    private boolean insertFillerWithKw;
    private int insertFillerWithKwAfterEveryXAttraction;
    private int imagesLimit;
    private boolean buildOnlyImageUrls;
    private String imageQuery;
    private boolean hideAllKeys;
    private boolean isListicle;
    private String keyNamesBlank;

    public String getKeyNamesBlank;


}