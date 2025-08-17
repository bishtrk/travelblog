package com.example.travel.core.dto;

import com.example.travel.core.enums.PostStyle;
import com.example.travel.core.enums.PostType;
import lombok.Data;

@Data
public class NewPostRequest {
    private String destUbId;// e.g., "france" or "france_paris"
    private String destinationType; //e.g. country, city
    private String language;           // e.g., "en"
    private PostType postType;         // e.g., THINGS_TO_DO
    private PostStyle postStyle;       // e.g., LISTICLE
    private String website;        // e.g., "MyTravelSite"
    private boolean isAutoPublish;
    private boolean isForcePublish;
}
