package com.example.travel.anyblog;


import com.example.travel.anyblog.generate.PostNewArticleFromItem;
import com.example.travel.anyblog.generate.dto.ItemNewPostRequest;
import com.example.travel.core.NewPostWorkflowOrchestrator;
import com.example.travel.core.dto.NewPostRequest;
import com.example.travel.core.dto.PostCreationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/item-posts")
@RequiredArgsConstructor
public class ItemPostController {

    private final PostNewArticleFromItem postNewArticleFromItem;
    /**
     * POST /api/blog-posts
     * Accepts a JSON body matching NewPostRequest,
     * returns a PostCreationResponse.
     */
    @PostMapping
    public List<PostCreationResponse> createBlogPost(@RequestBody ItemNewPostRequest request) {
        return postNewArticleFromItem.createNewPost(request);
    }
}

