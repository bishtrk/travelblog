package com.example.travel.posts;

import lombok.Data;
import java.util.List;

@Data
public class PostMeta {
    private String blogName;

    private List<String> postTags;
    // other metadata fields
}