package com.example.travel.wordpress.controller;

import com.example.travel.exceptions.AuthenticationException;
import com.example.travel.wordpress.PostCreationException;
import com.example.travel.wordpress.PostNotFoundException;
import com.example.travel.wordpress.WPCreatePostService;
import com.example.travel.wordpress.WordpressPostUpdateService;
import com.example.travel.wordpress.dto.PostData;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.validation.annotation.Validated;


@Validated
@RestController
@RequestMapping("/wordpress")
public class WordPressController {

    private final WPCreatePostService createPostService;
    private final WordpressPostUpdateService postUpdateService;

    public WordPressController(WPCreatePostService createPostService, WordpressPostUpdateService postUpdateService) {
        this.createPostService = createPostService;
        this.postUpdateService = postUpdateService;
    }

    @PostMapping("/create-post")
    public ResponseEntity<String> createPost(
            @RequestParam String baseUrl,
            @RequestParam String token,
            @RequestBody PostData postData,
            @RequestParam(required = false) Integer imageId) {
        try {
            String result = createPostService.createPost(baseUrl, token, postData, imageId);
            return ResponseEntity.ok(result);
        } catch (PostCreationException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred: " + e.getMessage());
        }
    }

        @PostMapping("/update-post")
    public ResponseEntity<String> updatePost(
            @RequestParam String baseUrl,
            @RequestParam String token,
            @RequestParam String postSlug,
            @RequestParam String newContent,
            @RequestParam(required = false) String newTitle) {
        try {
            String result = postUpdateService.updatePostBySlug(baseUrl, token, postSlug, newContent, newTitle);
            return ResponseEntity.ok(result);
        } catch (PostNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred: " + e.getMessage());
        }
    }

}