package com.example.travel.core.attraction;

import com.example.travel.model.Attraction;
import lombok.Data;

import java.util.List;

@Data
public class SaveAttractionRequest {

    //maps to attractions
    private List<Attraction> postContent;

    private String postTitle;
    private String destination;
    private String postIntro;

}
