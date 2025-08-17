package com.example.travel.anyblog;


import com.example.travel.anyblog.generate.dto.ItemType;
import com.example.travel.core.enums.PostType;
import com.example.travel.model.*;
import com.example.travel.model.enums.ArticleStatus;
import com.example.travel.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ItemImportService {

    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final ArticleRepository articleRepository;
    private final ArticleHeaderRepository articleHeaderRepository;

    private final ContainerRepository containerRepository;
    private final ItemRepository itemRepository;

    private final ItemDAO itemDAO;
    private final ContainerDAO containerDAO;

    /**
     * Main entry point: saves everything in a single transaction.
     */
    @Transactional
    public void saveItems(SaveItemRequest req,
                          String country,
                          String continent,
                          String postTypeStr,
                          String itemTypeStr,
                          String website,
                          String languageCode,
                          boolean forceUpdate) {

        if(languageCode.isBlank())
            languageCode = "en";

        // Step 1: Container
        String destUbId = buildContainerUbId(country, req.getContainer());
        Container destDoc = findOrCreateContainer(
                destUbId, req.getContainer(), country, continent);

        ItemType itemType  = Enum.valueOf(ItemType.class, itemTypeStr);

        // Step 2: For each item in the request
        List<Props> props = req.getPostContent();
        if (props != null) {
            for (Props attr : props) {

                Item item = new Item();
                item.setType(itemType);
                item.setProps(attr);
                item.setTitle(attr.getTitle());
                saveItem(item, destDoc, forceUpdate);
            }
        }

        PostType postType = Enum.valueOf(PostType.class, postTypeStr);

        // Step 3: Create/Update ArticleHeader for "postTitle"
        //String articleHeaderUbId = formatUbId(req.getPostTitle()+ " " + destDoc.getParentUbId());
        String articleHeaderUbId = ArticleHeaderForContainerUBIdUtil.buildArticleHeaderUbId(destDoc, postType);
        ArticleHeader articleHeader = findOrCreateArticleHeader(
                articleHeaderUbId, req.getPostTitle(), destDoc.getUbId(), website, forceUpdate
        );

        //TODO - change category e.g. in case i want it to be item type specific e.g. ParisLakes
        String category = req.getContainer();
        // Step 5: Create/Update Category with name = container for this website
        findOrCreateCategory(website, category, forceUpdate);

        // Step 6: Create/Update Tag with name = postTitle for this website
        findOrCreateTag(website, req.getPostTitle(), forceUpdate);

        Optional<Article> articleOpt = articleRepository.findByArticleHeaderId(articleHeader.getId());
        if(articleOpt.isEmpty())
            articleOpt = Optional.of(new Article());
            //TODO - set created at time here
        findOrCreateArticle(articleHeader, articleOpt.get(), req, languageCode);
        articleRepository.save(articleOpt.get());

    }

    private void findOrCreateArticle(ArticleHeader articleHeader, Article article, SaveItemRequest sar, String languageCode) {

        article.setArticleHeaderId(articleHeader.getId());
        article.setArticleHeaderUbId(articleHeader.getUbId());
//        article.setCreatedAt(LocalDateTime.now());
        article.setStatus(ArticleStatus.DRAFT);
        article.setIntro(sar.getPostIntro());
//        article.setOutro();
        article.setLanguageCode(languageCode);
        article.setUpdatedAt(LocalDateTime.now());
//        article.setUbId();

    }

    /* -------------------- Step 1: Container -------------------- */

    private Container findOrCreateContainer(String ubId,
                                              String cityName,
                                              String country,
                                              String continent) {

        Optional<Container> existing = containerRepository.findByUbId(ubId);
        if (existing.isPresent()) {
            return containerDAO.updateCity(existing.get(), cityName, country, continent);
        }
        else {
            return containerDAO.insertCity(ubId, cityName, country, continent);
        }
    }

    /* -------------------- Step 2: Item + ItemHeader -------------------- */

    private void saveItem(Item item, Container container, boolean forceUpdate) {

        // Build ubId for the Item: e.g. "germany_aachen_aachen-cathedral"
        String itemUbId = container.getUbId() + "_" + formatUbId(item.getTitle());
        itemDAO.findOrCreateItem(itemUbId, item, container);
    }

    /* -------------------- Step 3: ArticleHeader -------------------- */

    private ArticleHeader findOrCreateArticleHeader(String ubId,
                                                    String postTitle,
                                                    String containerUbId,
                                                    String website,
                                                    boolean forceUpdate) {
        Optional<ArticleHeader> existing = articleHeaderRepository.findByUbId(ubId);
        if (existing.isPresent()) {
            if (forceUpdate) {
                articleHeaderRepository.delete(existing.get());
                return insertNewArticleHeader(ubId, postTitle, containerUbId, website);
            } else {
                ArticleHeader ah = existing.get();
                ah.setSlug(ubId);
                ah.setPostTitle(postTitle);
                ah.setContainerUbId(containerUbId);
                ah.setWebsite(website); // if you store website name
                ah.setUpdatedAt(LocalDateTime.now());
                return articleHeaderRepository.save(ah);
            }
        } else {
            return insertNewArticleHeader(ubId, postTitle, containerUbId, website);
        }
    }

    private ArticleHeader insertNewArticleHeader(String ubId,
                                                 String postTitle,
                                                 String containerUbId,
                                                 String website) {
        ArticleHeader ah = new ArticleHeader();
        ah.setUbId(ubId);
        ah.setSlug(ubId);
        ah.setPostTitle(postTitle);
        ah.setContainerUbId(containerUbId);
        ah.setWebsite(website);
        ah.setCreatedAt(LocalDateTime.now());
        ah.setUpdatedAt(LocalDateTime.now());
        return articleHeaderRepository.save(ah);
    }


    /* -------------------- Step 5: Category (container name) -------------------- */

    private void findOrCreateCategory(String website,
                                      String categoryName,
                                      boolean forceUpdate) {
        // Suppose Category has fields: name, website, ubId, etc.
        // You might build ubId = website + "_" + categoryName
        String catUbId = website + "_" + formatUbId(categoryName);
        Optional<Category> existing = categoryRepository.findByUbId(catUbId);
        if (existing.isPresent()) {
            if (forceUpdate) {
                categoryRepository.delete(existing.get());
                insertNewCategory(catUbId, categoryName, website);
            } else {
                Category c = existing.get();
                c.setName(categoryName);
                c.setUpdatedAt(LocalDateTime.now());
                categoryRepository.save(c);
            }
        } else {
            insertNewCategory(catUbId, categoryName, website);
        }
    }

    private void insertNewCategory(String ubId, String name, String website) {
        Category c = new Category();
        c.setUbId(ubId);
        c.setName(name);
        c.setWebsite(website);
        c.setCreatedAt(LocalDateTime.now());
        c.setUpdatedAt(LocalDateTime.now());
        categoryRepository.save(c);
    }

    /* -------------------- Step 6: Tag (postTitle) -------------------- */

    private void findOrCreateTag(String website,
                                 String tagName,
                                 boolean forceUpdate) {
        // e.g. ubId = website + "_" + tagName
        String tagUbId = website + "_" + formatUbId(tagName);
        Optional<Tag> existing = tagRepository.findByUbId(tagUbId);
        if (existing.isPresent()) {
            if (forceUpdate) {
                tagRepository.delete(existing.get());
                insertNewTag(tagUbId, tagName, website);
            } else {
                Tag t = existing.get();
                t.setName(tagName);
                t.setUpdatedAt(LocalDateTime.now());
                tagRepository.save(t);
            }
        } else {
            insertNewTag(tagUbId, tagName, website);
        }
    }

    private void insertNewTag(String ubId, String name, String website) {
        Tag t = new Tag();
        t.setUbId(ubId);
        t.setName(name);
        t.setWebsite(website);
        t.setCreatedAt(LocalDateTime.now());
        t.setUpdatedAt(LocalDateTime.now());
        tagRepository.save(t);
    }

    /* -------------------- Utility: building ubIds etc. -------------------- */
    private String buildContainerUbId(String country, String city) {
        // e.g. "germany_aachen"
        String countryPart = formatUbId(country);
        String cityPart = formatUbId(city);
        return countryPart + "_" + cityPart;
    }

    private String formatUbId(String input) {
        if (input == null) return "";
        return input.toLowerCase().replaceAll("\\s+", "-");
    }
    
}
