package com.example.travel.core.interlinking;


import com.example.travel.core.attraction.TextBlockRepository;
import com.example.travel.core.enums.PostType;
import com.example.travel.model.*;
import com.example.travel.repository.DestinationRepository;
import com.example.travel.repository.InterlinkingRepository;
import com.example.travel.services.ArticleHeaderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Illustrative service that builds "internal linking" between child destinations,
 * storing references in the Interlinking collection. Also generates a text block
 * referencing these links and attaches it to the relevant article or article header.
 */
@Service
@RequiredArgsConstructor
public class InterlinkingService {

    private final DestinationRepository destinationRepository;
    private final InterlinkingRepository interlinkingRepository;
    private final TextBlockRepository textBlockRepository;
    private final ArticleHeaderService articleHeaderService;
    // or repository if you prefer direct calls

    /**
     * Example method: "generateLinks" for a parent's child destinations.
     * E.g. input: country="France", language="en", postType=THINGS_TO_DO, website="MY_TRAVEL_BLOG"
     */
    @Transactional
    public void generateLinks(String country,
                              String languageCode,
                              PostType postType,
                              String website) {

        // 1) find parent Destination if needed, or directly find child destinations
        //    For example, if you store "France" as ubId "france", fetch all child city destinations:
        List<Destination> childDestinations = destinationRepository.findByParentUbId(country);
        // The above is hypothetical. Or you might do a manual query, e.g. findAllByCountryAndType(country, DestinationType.CITY).

        // 2) Build two identical lists.
        //    In a real scenario, you might filter out some or do other logic.
        List<Destination> sourceList = new ArrayList<>(childDestinations);
        List<Destination> destList = new ArrayList<>(childDestinations);

        // 3) For each item in sourceList, pick a "target" from destList
        for (int i = 0; i < sourceList.size(); i++) {
            Destination sourceDest = sourceList.get(i);

            // a) pick a random or matching target from destList
            //    or if your design says "two identical items" => we might pick the same index or random
            if (destList.isEmpty()) {
                // fallback if no destList left, or pick from original childDestinations
                // your logic here
                continue;
            }
            // For illustration, let's pick item i if it exists in destList
            // or fallback to random
            int index = (i < destList.size()) ? i : new Random().nextInt(destList.size());
            Destination targetDest = destList.get(index);

            // Remove it from destList so it won't be reused
            destList.remove(targetDest);

            // b) Create or update Interlinking doc
            //    We build a "sourceDest" UB ID (like "france_paris")
            String sourceUbId = sourceDest.getUbId();
            // or any logic you have
            // We store a single target in "targetDest" array or we can store multiple
            // For demonstration, let's store just one
            List<String> targetList = Collections.singletonList(targetDest.getUbId());

            Optional<Interlinking> existing = interlinkingRepository.findBySourceDestAndWebsiteAndPostType(
                    sourceUbId, website, postType
            );
            if (existing.isPresent()) {
                Interlinking link = existing.get();
                if (link.isLinkedFlag()) {
                    // skip if already linked
                    continue;
                } else {
                    // update existing doc
                    link.setTargetDest(targetList);
                    link.setLinkedFlag(true);
                    link.setUpdatedAt(LocalDateTime.now());
                    interlinkingRepository.save(link);
                }
            } else {
                // create new doc
                Interlinking newLink = new Interlinking();
                newLink.setSourceDest(sourceUbId);
                newLink.setTargetDest(targetList);
                newLink.setWebsite(website);
                newLink.setPostType(postType);
                newLink.setLinkedFlag(true);
                newLink.setCreatedAt(LocalDateTime.now());
                newLink.setUpdatedAt(LocalDateTime.now());
                interlinkingRepository.save(newLink);
            }

            // c) Generate internal linking content block
            String content = buildLinkingContent(sourceDest, targetDest);
            // d) Save it in a TextBlock doc
            TextBlock block = new TextBlock();
            block.setUbId("link-" + sourceUbId + "-" + targetDest.getUbId());
            // or any unique pattern
            block.setContent(content);
            block.setType("internal_linking");
            block.setLanguageCode(languageCode);
            block.setCreatedAt(LocalDateTime.now());
            block.setUpdatedAt(LocalDateTime.now());
            textBlockRepository.save(block);

            // e) Update the relevant Article (ArticleHeader) so it references this new text block
            //    For instance, find the article for postType + sourceUbId and language
            String articleHeaderUbId = buildArticleHeaderUbId(sourceDest, postType);
            // call your article service or repo to add a reference
            // e.g. articleHeaderService.attachTextBlock(articleHeaderUbId, languageCode, block.getId());
        }
    }

    /**
     * Example method to build a snippet referencing the source + target.
     */
    private String buildLinkingContent(Destination source, Destination target) {
        // In real code, you might pick from a random phrase library.
        // For demonstration, we'll just build a quick sentence:
        return "If you enjoyed exploring " + source.getName() +
                ", you might also love visiting " + target.getName() +
                "! Check it out for more great experiences.";
    }

    /**
     * Example logic to build the article header UBID for a destination + postType.
     * e.g. "THINGS_TO_DO-france_paris"
     */
    public static String buildArticleHeaderUbId(Destination destination, PostType postType) {
        return postType.name() + "-" + destination.getUbId();
    }
}

