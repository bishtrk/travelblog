package com.example.travel.core.services;

import com.example.travel.core.wp.WordPressApiClient;
import com.example.travel.core.enums.Website;
import com.example.travel.model.Category;
import com.example.travel.model.Tag;
import com.example.travel.repository.CategoryRepository;
import com.example.travel.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service that ensures categories and tags exist in WordPress,
 * then updates local Mongo docs with the 'wpId'.
 */
@Service
@RequiredArgsConstructor
public class CategoryTagSyncService {

    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final WordPressApiClient wpApiClient;
    // Hypothetical class to talk to WordPress

    /**
     * Ensures the given list of category names exist in WP, 
     * updating local category records with the WP ID.
     * 
     * e.g. ensureCategories(["Paris"], "website123")
     */
    public Category ensureCategories(String catName, Website website) {
        if (catName == null ) return null;

/*        Website website = websiteRepository.findById(website)
            .orElseThrow(() -> new RuntimeException("Website not found: " + website));*/

            // 1) Find local category
            Category localCat = findOrCreateLocalCategory(catName, website);

            // 2) If wpId is null, or if we want to re-verify, check WP
            if (localCat.getWpId() == null) {
                Long wpCategoryId = wpApiClient.findCategoryIdByName(catName, website);
                if (wpCategoryId == null) {
                    // Create in WP
                    wpCategoryId = wpApiClient.createCategory(catName, website);
                }
                // Update local doc
                localCat.setWpId(wpCategoryId);
                categoryRepository.save(localCat);
        }

        return localCat;
    }

    /**
     * Ensures the given list of tag names exist in WP,
     * updating local tag records with the WP ID.
     */
    public void ensureTags(List<String> tagNames, Website website) {
        if (tagNames == null || tagNames.isEmpty()) return;

/*
        Website website = websiteRepository.findById(website)
            .orElseThrow(() -> new RuntimeException("Website not found: " + website));
*/

        for (String tagName : tagNames) {
            // 1) Find local tag
            Tag localTag = findOrCreateLocalTag(tagName, website);

            // 2) If no WP ID, check WP
            if (localTag.getWpId() == null) {
                Long wpTagId = wpApiClient.findTagIdByName(tagName, website);
                if (wpTagId == null) {
                    // Create in WP
                    wpTagId = wpApiClient.createTag(tagName, website);
                }
                // Update local doc
                localTag.setWpId(wpTagId);
                tagRepository.save(localTag);
            }
        }
    }

    /**
     * Helper to find or create a local category doc in Mongo.
     */
    private Category findOrCreateLocalCategory(String catName, Website website) {
        // For simplicity, we do a basic find by catName + website
        // Real logic might be more robust with a slug or unique constraints
        return categoryRepository.findAll().stream()
            .filter(c -> website.getWebsiteName().equalsIgnoreCase(c.getWebsite()) && catName.equalsIgnoreCase(c.getName()))
            .findFirst()
            .orElseGet(() -> {
                Category cat = new Category();
                cat.setName(catName);
                cat.setWebsite(website.getWebsiteName());
                return categoryRepository.save(cat);
            });
    }

    /**
     * Helper to find or create a local tag doc.
     */
    private Tag findOrCreateLocalTag(String name, Website website) {
        return tagRepository.findAll().stream()
            .filter(t -> website.getWebsiteName().equalsIgnoreCase(t.getWebsite()) && name.equalsIgnoreCase(t.getName()))
            .findFirst()
            .orElseGet(() -> {
                Tag tag = new Tag();
                tag.setName(name);
                tag.setWebsite(website.getWebsiteName());
                return tagRepository.save(tag);
            });
    }
}
