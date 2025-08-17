package com.example.travel.wordpress.dto;

import lombok.Data;

@Data
public class PostData {

    private String title;
    private String content;
    private String status;
    private String date;
    private String slug;
    private Integer author;
    private Integer featuredMedia;
    private boolean isTechBlog;
    private String postTitle;
    private String postUrl;
    private String postBody;
}