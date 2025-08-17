package com.example.travel.posts;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class OutputController {

    @Autowired
    private OutputGeneratorService outputGeneratorService;

    @PostMapping("/generate-output")
    public String generateOutput(@RequestBody List<Post> data, PostMeta postMeta) {
        // Retrieve config properties as needed
        return outputGeneratorService.generateOutputString(data, postMeta);
    }
}