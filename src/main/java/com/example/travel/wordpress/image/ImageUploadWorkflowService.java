package com.example.travel.wordpress.image;

import com.example.travel.wordpress.image.dto.ImageSearchResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ImageUploadWorkflowService {

    @Autowired
    private WPImageService WPImageService;

    @Autowired
    private WordPressImageUploadService wpImageService;

    @Autowired
    private ImageCaptionService captionService;

    @Autowired
    private ImageSearchService imageSearchService;

//    Logger logger = new Log

    public ResponseEntity<String> uploadImageToWordPress(String query, String url, String token) {
        ImageSearchResult result = null;

            result = imageSearchService.searchImage(query);
            if (result != null && result.getImageUrl() != null && !result.getImageUrl().isEmpty()) {
                //TODO
            }

        if (result == null || result.getImageUrl() == null || result.getImageUrl().isEmpty()) {
     //       logger.error("No image found for query: {}", query);
            return new ResponseEntity<>("No image found", HttpStatus.NOT_FOUND);
        }

        // Download and resize the image
        byte[] imageData = WPImageService.downloadAndResizeImage(result.getImageUrl());
        if (imageData == null) {
        //    logger.error("Failed to download and resize image from: {}", result.getImageUrl());
            return new ResponseEntity<>("Failed to process image", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        // Build caption using metadata
        String caption = captionService.buildImageCaption(query, result.getMetadata());

        // Upload image to WordPress with caption
        return wpImageService.uploadImage("image.jpg", url, token, imageData, caption);
    }
}