package com.example.travel.anyblog.generate.dto;

import com.example.travel.core.enums.Website;
import lombok.Data;

@Data
public class ItemBuildPostRequest {
    private ItemNewPostRequest newPostReq;  // from step 1
    private String generatedBody;       // from ArticleBodyBuilderForItem
    private String intro;               // if you have a default or user-provided intro
    private String outro;
    private int itemCount;        // can be used in building the final title
    private Website website;
    private ItemAggregateContentResponse aggregated;
}
