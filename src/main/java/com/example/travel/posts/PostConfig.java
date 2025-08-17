package com.example.travel.posts;

import lombok.Data;
import java.util.List;

@Data
public class PostConfig {
    private String title;
    private String slug;
    private String postTitleOrig;
    private Long categories;
    private List<String> tags;
    private String postBody;
    // other config fields
}