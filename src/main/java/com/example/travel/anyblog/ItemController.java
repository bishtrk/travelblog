package com.example.travel.anyblog;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ItemController {

    private final ItemImportService itemImportService;

    @PostMapping("/items")
    public ResponseEntity<?> saveItems(
            @RequestParam String country,
            @RequestParam String continent,
            @RequestParam String website,
            @RequestParam(defaultValue = "false") boolean forceUpdate,
            @RequestParam(defaultValue = "en") String languageCode,
            @RequestParam String postType, //e.g. TOP_LAKES
            @RequestParam String itemType,
            @RequestBody SaveItemRequest request
    ) {
        itemImportService.saveItems(request, country, continent, postType, itemType, website, languageCode, forceUpdate);
        return ResponseEntity.ok("Items saved successfully!");
    }
}
