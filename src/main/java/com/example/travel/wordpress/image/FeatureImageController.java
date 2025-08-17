package com.example.travel.wordpress.image;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
public class FeatureImageController {

    @Autowired
    private FeatureImageService featureImageService;

    @PostMapping("/generateFeatureImage")
    public ResponseEntity<Long> generateFeatureImage(
            @RequestParam MultipartFile file,
            @RequestParam String postTitle,
            @RequestParam Map<String, Object> config,
            @RequestParam Map<String, Object> postMetaDict) {

        try {
            Long featureImageId = featureImageService.buildFeatureImageId(
                    file.getBytes(),
                    postTitle,
                    config,
                    postMetaDict);
            return new ResponseEntity<>(featureImageId, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}