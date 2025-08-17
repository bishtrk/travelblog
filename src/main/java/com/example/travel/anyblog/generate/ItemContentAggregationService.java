package com.example.travel.anyblog.generate;

import com.example.travel.anyblog.generate.dto.ItemAggregateContentResponse;
import com.example.travel.anyblog.generate.dto.ItemNewPostRequest;
import com.example.travel.core.dto.AggregateContentResponse;
import com.example.travel.core.dto.NewPostRequest;
import com.example.travel.core.enums.Website;
import com.example.travel.model.*;
import com.example.travel.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ItemContentAggregationService {

    private final ContainerRepository containerRepository;
    //private final ItemHeaderRepository itemHeaderRepository;
    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final AuthorRepository authorRepository;

    /**
     * Gathers all necessary data from Mongo for building a new post.
     */
    public ItemAggregateContentResponse aggregate(ItemNewPostRequest req) {
        ItemAggregateContentResponse response = new ItemAggregateContentResponse();

        // 1) Get Container
        Container container = containerRepository.findByUbId(req.getDestUbId())
            .orElseThrow(() -> new RuntimeException("Container not found: " + req.getDestUbId()));
        response.setContainer(container);

        // 2) Get Website
        Website website = Website.getByWebsiteName(req.getWebsite());
        if (website == null) {
            throw new RuntimeException("Website not found: " + req.getWebsite());
        }
        response.setWebsite(website);

        // 3) Find ItemHeaders for this container
        List<Item> headers = itemRepository.findByContainerId(container.getId());
        response.setItems(headers);

        // 4) For each header, find the localized Item by language
        //    Collect them into a single list
/*        List<Item> allLocalizedItems = new ArrayList<>();
        for (ItemHeader hdr : headers) {
            List<Item> localizedList = itemRepository.findByItemHeaderIdAndLanguageCode(
                hdr.getId(), req.getLanguage()
            );
            allLocalizedItems.addAll(localizedList);
        }
        response.setItems(allLocalizedItems);*/

        // 5) (Example) fetch or create one Category for the Container
        //    Real logic might differ (maybe multiple categories).
        //    For now, we just assume there's one category that matches the container name
        //    or we fallback to some default. 
        //    If the category doesn't exist, we might create a placeholder. 
        //    This is up to your domain logic.
        Category category = findOrCreateCategory(container.getName(), website.getWebsiteName());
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
