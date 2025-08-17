package com.example.travel.core.dto;

import com.example.travel.core.enums.Website;
import lombok.Data;

@Data
public class BuildPostRequest {
    private NewPostRequest newPostReq;  // from step 1
    private String generatedBody;       // from ArticleBodyBuilderForItem
    private String intro;               // if you have a default or user-provided intro
    private String outro;
    private int attractionCount;        // can be used in building the final title
    private Website website;
    private AggregateContentResponse aggregated;
}
