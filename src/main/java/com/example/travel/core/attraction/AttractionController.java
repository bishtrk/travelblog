package com.example.travel.core.attraction;

import com.example.travel.core.attraction.AttractionImportService;
import com.example.travel.core.attraction.SaveAttractionRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AttractionController {

    private final AttractionImportService attractionImportService;

    @PostMapping("/attractions")
    public ResponseEntity<?> saveAttractions(
            @RequestParam String country,
            @RequestParam String continent,
            @RequestParam String website,
            @RequestParam(defaultValue = "false") boolean forceUpdate,
            @RequestParam(defaultValue = "en") String languageCode,
            @RequestParam String postType,
            @RequestBody SaveAttractionRequest request
    ) {
        attractionImportService.saveAttractions(request, country, continent, postType, website, languageCode, forceUpdate);
        return ResponseEntity.ok("Attractions saved successfully!");
    }
}
