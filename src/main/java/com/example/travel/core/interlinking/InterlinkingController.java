package com.example.travel.core.interlinking;


import com.example.travel.core.enums.PostType;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/interlinking")
@RequiredArgsConstructor
public class InterlinkingController {

    private final InterlinkingService interlinkingService;

    /**
     * Endpoint to generate interlinking records + text blocks for child destinations.
     *
     * Example usage:
     * POST /api/interlinking/generate?country=France&language=en&postType=THINGS_TO_DO&website=MY_TRAVEL_BLOG
     */
    @PostMapping("/generate")
    public ResponseEntity<String> generateInterlinking(
            @RequestParam String country,
            @RequestParam String language,
            @RequestParam PostType postType,
            @RequestParam String website
    ) {
        interlinkingService.generateLinks(country, language, postType, website);
        return ResponseEntity.ok("Interlinking generation completed for " + country);
    }
}

