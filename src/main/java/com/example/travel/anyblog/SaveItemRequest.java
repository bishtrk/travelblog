package com.example.travel.anyblog;

import com.example.travel.model.Attraction;
import com.example.travel.model.Item;
import com.example.travel.model.Props;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class SaveItemRequest {

    //maps to attractions
    private List<Props> postContent;

    private String postTitle;

    @JsonProperty("destination")
    private String container;
    private String postIntro;

}
