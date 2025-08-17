package com.example.travel.posts;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class Post {
    private String postTitle;
    private String destination;
    private List<Map<String, String>> postContent;
    private String postTags;

}