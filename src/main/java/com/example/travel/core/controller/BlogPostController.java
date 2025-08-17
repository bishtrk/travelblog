package com.example.travel.core.controller;


import com.example.travel.core.NewPostWorkflowOrchestrator;
import com.example.travel.core.dto.NewPostRequest;
import com.example.travel.core.dto.PostCreationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/blog-posts")
@RequiredArgsConstructor
public class BlogPostController {

    private final NewPostWorkflowOrchestrator newPostWorkflowOrchestrator;

    /**
     * POST /api/blog-posts
     * Accepts a JSON body matching NewPostRequest,
     * returns a PostCreationResponse.
     */
    @PostMapping
    public List<PostCreationResponse> createBlogPost(@RequestBody NewPostRequest request) {
        return newPostWorkflowOrchestrator.createNewPost(request);
    }
}

