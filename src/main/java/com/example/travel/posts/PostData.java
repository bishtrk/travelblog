package com.example.travel.posts;

import lombok.Data;

@Data
public class PostData {
    private String postTitle;
    private String postIntro;
    private boolean isTechBlog;
    private String postUrl;
    private String postBody;
    // other fields as needed
}