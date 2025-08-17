package com.example.travel.core.services;

import com.example.travel.core.wp.WordPressApiClient;
import com.example.travel.core.enums.Website;
import com.example.travel.model.ArticleHeader;
import com.example.travel.model.WPImage;
import com.example.travel.model.ImageAttribution;
import com.example.travel.repository.ArticleHeaderRepository;
import com.example.travel.repository.WPImageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Image service:
 * - Finds or uploads images to WP
 * - Updates local WPImage entity
 * - Potentially update referencing entities (ArticleHeader, AttractionHeader, etc.)
 */
@Service
@RequiredArgsConstructor
public class ImageService {

    private final WPImageRepository wpImageRepository;
    private final WordPressApiClient wpApiClient;   // Hypothetical WP client
    private final ArticleHeaderRepository articleHeaderRepository;

    /**
     * Ensure there's an image for the given "searchTerm" (e.g., attraction/destination name).
     * If 'featured' is true, we might later update the Article/AttractionHeader as the featured image.
     *
     * Returns the WP Image ID or null if none found.
     */
    public Long ensureImage(String searchTerm, Website website, boolean featured) {
        // 1) Find the website
        /*if (website == null) {
            throw new RuntimeException("Website not found: " + website);
        }*/

        // 2) Check if we already have a WPImage doc in Mongo for this searchTerm 
        //    (You might store searchTerm or slug in WPImage. We'll just do a naive approach.)
        Optional<WPImage> existing = wpImageRepository.findAll().stream()
            .filter(img -> searchTerm.equalsIgnoreCase(img.getTitle()))
            .findFirst();

        if (existing.isPresent()) {
            // We have it locally
            if (existing.get().getWpImageId() != null) {
                return existing.get().getWpImageId();
            }
            // If no WP id, check WP
            Long existingWpId = wpApiClient.findMediaIdByName(searchTerm, website);
            if (existingWpId != null) {
                existing.get().setWpImageId(existingWpId);
                wpImageRepository.save(existing.get());
                return existingWpId;
            } else {
                // Need to upload
                return uploadNewImage(searchTerm, existing.get(), website);
            }
        } else {
            // No local record
            // 3) Check if WP already has an image with that name
            Long wpMediaId = wpApiClient.findMediaIdByName(searchTerm, website);
            if (wpMediaId != null) {
                // Create local WPImage doc
                WPImage newImage = new WPImage();
                newImage.setTitle(searchTerm);
                newImage.setWpImageId(wpMediaId);
                newImage.setCreatedAt(java.time.LocalDateTime.now());
                newImage.setAttribution(new ImageAttribution()); // or null if no attribution
                wpImageRepository.save(newImage);
                return wpMediaId;
            } else {
                // 4) Otherwise, download from external source & upload
                WPImage localImg = new WPImage();
                localImg.setTitle(searchTerm);
                localImg.setCreatedAt(java.time.LocalDateTime.now());
                localImg.setAttribution(new ImageAttribution()); 
                // fill in attribution if needed

                return uploadNewImage(searchTerm, localImg, website);
            }
        }
    }

    /**
     * Actually upload to WP and store the returned WP media ID.
     */
    private Long uploadNewImage(String searchTerm, WPImage localImg, Website website) {
        // 1) Download from external source e.g. Pixabay
        byte[] imageBytes = downloadImageFromExternal(searchTerm);

        // 2) Upload to WP
        Long newWpId = wpApiClient.uploadMedia(imageBytes, searchTerm + ".jpg", website);

        // 3) Update local doc
        localImg.setWpImageId(newWpId);
        wpImageRepository.save(localImg);

        return newWpId;
    }

    /**
     * Dummy method: pretend we call Pixabay or Pexels 
     * to download an image for searchTerm.
     */
    private byte[] downloadImageFromExternal(String searchTerm) {
        // real logic -> call external API, parse JSON, pick image, download as byte[]
        return new byte[0];
    }

    public void setFeaturedImageForArticleHeader(String articleHeaderId, Long wpImageId) {
        ArticleHeader header = articleHeaderRepository.findById(articleHeaderId)
            .orElseThrow(() -> new RuntimeException("ArticleHeader not found"));
        header.setFeaturedImageId(wpImageId.toString()); // or store a String version
        articleHeaderRepository.save(header);
    }
    
}
