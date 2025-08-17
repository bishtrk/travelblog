package com.example.travel.posts;

import lombok.Data;
import java.util.List;

@Data
public class PostSpecificConfig {
    private List<String> postTitleSuffix;
    private List<String> postTitlePrefix;
    private List<String> common_intro_elements;
    // other specific config fields
}