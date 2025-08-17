package com.example.travel.core;

import com.example.travel.core.dto.AggregateContentResponse;
import com.example.travel.core.dto.NewPostRequest;
import com.example.travel.core.enums.Website;
import com.example.travel.model.*;
import com.example.travel.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContentAggregationService {

    private final DestinationRepository destinationRepository;
    private final AttractionHeaderRepository attractionHeaderRepository;
    private final AttractionRepository attractionRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final AuthorRepository authorRepository;

    /**
     * Gathers all necessary data from Mongo for building a new post.
     */
    public AggregateContentResponse aggregate(NewPostRequest req) {
        AggregateContentResponse response = new AggregateContentResponse();

        // 1) Get Destination
        Destination dest = destinationRepository.findByUbId(req.getDestUbId())
            .orElseThrow(() -> new RuntimeException("Destination not found: " + req.getDestUbId()));
        response.setDestination(dest);

        // 2) Get Website
        Website website = Website.getByWebsiteName(req.getWebsite());
        if (website == null) {
            throw new RuntimeException("Website not found: " + req.getWebsite());
        }
        response.setWebsite(website);

        // 3) Find AttractionHeaders for this destination
        List<AttractionHeader> headers = attractionHeaderRepository.findByDestinationId(dest.getId());
        response.setAttractionHeaders(headers);

        // 4) For each header, find the localized Attraction by language
        //    Collect them into a single list
        List<Attraction> allLocalizedAttractions = new ArrayList<>();
        for (AttractionHeader hdr : headers) {
            List<Attraction> localizedList = attractionRepository.findByAttractionHeaderIdAndLanguageCode(
                hdr.getId(), req.getLanguage()
            );
            allLocalizedAttractions.addAll(localizedList);
        }
        response.setAttractions(allLocalizedAttractions);

        // 5) (Example) fetch or create one Category for the Destination
        //    Real logic might differ (maybe multiple categories).
        //    For now, we just assume there's one category that matches the destination name
        //    or we fallback to some default. 
        //    If the category doesn't exist, we might create a placeholder. 
        //    This is up to your domain logic.
        Category category = findOrCreateCategory(dest.getName(), website.getWebsiteName());
        response.setCategory(category);

        // 6) For Tags: you might fetch from Mongo or define some logic
        //    For now, let's say we find tags by website or fallback to an empty list
        List<Tag> tags = tagRepository.findAll(); 
        // If you want to filter by websiteId, or by some logic, do that here
        response.setTags(tags);

        // 7) For Author: find a random author by website & language code
        List<Author> authors = authorRepository.findByWebsiteAndLanguageCode(website.getWebsiteName(), req.getLanguage());
        Author chosenAuthor = authors.isEmpty() ? null : authors.get(new Random().nextInt(authors.size()));
        response.setAuthor(chosenAuthor);

        return response;
    }

    /**
     * Example helper to find or create a Category for the given name + website.
     */
    private Category findOrCreateCategory(String categoryName, String websiteName) {
        // Simple approach: find by name. If none, create a new one.
        // This might need a unique constraint or slug approach in real life.
        List<Category> found = categoryRepository.findAll().stream()
            .filter(c -> c.getWebsite().equals(websiteName)
                      && c.getName().equalsIgnoreCase(categoryName))
            .collect(Collectors.toList());

        if (!found.isEmpty()) {
            return found.get(0);
        }
        // Create new
        Category cat = new Category();
        cat.setName(categoryName);
        cat.setWebsite(websiteName);
        cat.setWpId(null); // WP ID not yet assigned
        return categoryRepository.save(cat);
    }
}
