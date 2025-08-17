package com.example.travel.core.attraction;

import com.example.travel.core.enums.PostType;
import com.example.travel.model.*;
import com.example.travel.model.enums.ArticleStatus;
import com.example.travel.model.enums.DestinationType;
import com.example.travel.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.swing.text.html.Option;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AttractionImportService {

    private final DestinationRepository destinationRepository;
    private final AttractionHeaderRepository attractionHeaderRepository;
    private final AttractionRepository attractionRepository;
    private final ArticleHeaderRepository articleHeaderRepository;
    private final TextBlockRepository textBlockRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final ArticleRepository articleRepository;
    private final AttractionHeaderDAO attractionHeaderDAO;
    private final AttractionDAO attractionDAO;
    private final DestinationHelper destinationHelper;


    private final DestinationDAO destinationDAO;

    /**
     * Main entry point: saves everything in a single transaction.
     */
    @Transactional
    public void saveAttractions(SaveAttractionRequest req,
                                String country,
                                String continent,
                                String postTypeStr,
                                String website,
                                String languageCode,
                                boolean forceUpdate) {

        if(languageCode.isBlank())
            languageCode = "en";

        // Step 1: Destination
        Destination destDoc = destinationDAO.findOrCreateDestination(
                req.getDestination(), country, continent, forceUpdate
        );

        // Step 2: For each attraction in the request
        List<Attraction> attractions = req.getPostContent();
        if (attractions != null) {
            for (Attraction attr : attractions) {
                saveAttractionAndHeader(attr, destDoc, forceUpdate);
            }
        }

        PostType postType = Enum.valueOf(PostType.class, postTypeStr);

        // Step 3: Create/Update ArticleHeader for "postTitle"
        //String articleUbId = formatUbId(req.getPostTitle()+ " " + destDoc.getParentUbId());
        String articleUbId = UBIdUtil.buildArticleHeaderUbId(destDoc, postType);
        ArticleHeader articleHeader = findOrCreateArticleHeader(
                articleUbId, req.getPostTitle(), destDoc.getUbId(), website, forceUpdate
        );

        // Step 4: Create/Update a TextBlock for "postIntro" with ubId = postTitle + "_intro"
/*        String textBlockUbId = formatUbId(req.getPostTitle()) + "_intro";
        findOrCreateTextBlock(
                textBlockUbId,
                req.getPostIntro(),
                "intro",
                "en", // or param if multi-language
                forceUpdate
        );*/

        // Step 5: Create/Update Category with name = destination for this website
        findOrCreateCategory(website, req.getDestination(), forceUpdate);

        // Step 6: Create/Update Tag with name = postTitle for this website
        findOrCreateTag(website, req.getPostTitle(), forceUpdate);

        Optional<Article> articleOpt = articleRepository.findByArticleHeaderId(articleHeader.getId());
        if(articleOpt.isEmpty())
            articleOpt = Optional.of(new Article());
            //TODO - set created at time here
        findOrCreateArticle(articleHeader, articleOpt.get(), req, languageCode);
        articleRepository.save(articleOpt.get());

    }

    private void findOrCreateArticle(ArticleHeader articleHeader, Article article, SaveAttractionRequest sar, String languageCode) {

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

    /* -------------------- Step 1: Destination -------------------- */



    /* -------------------- Step 2: Attraction + AttractionHeader -------------------- */

    private void saveAttractionAndHeader(Attraction attr, Destination destDoc, boolean forceUpdate) {
        // Build ubId for the AttractionHeader: e.g. "germany_aachen_aachen-cathedral"
        String headerUbId = destDoc.getUbId() + "_" + formatUbId(attr.getTitle());
        // upsert the header
        AttractionHeader headerDoc = attractionHeaderDAO.findOrCreateAttractionHeader(headerUbId, attr.getTitle(), destDoc, forceUpdate);

        // Now build the final attraction ubId
        String language = (attr.getLanguageCode() != null) ? attr.getLanguageCode() : "en";
        String attractionUbId = headerUbId + "_" + language;
        attractionDAO.findOrCreateAttraction(attractionUbId, headerDoc, attr, language, forceUpdate);
    }


    /* -------------------- Step 3: ArticleHeader -------------------- */

    private ArticleHeader findOrCreateArticleHeader(String ubId,
                                                    String postTitle,
                                                    String destinationUbId,
                                                    String website,
                                                    boolean forceUpdate) {
        Optional<ArticleHeader> existing = articleHeaderRepository.findByUbId(ubId);
        if (existing.isPresent()) {
            if (forceUpdate) {
                articleHeaderRepository.delete(existing.get());
                return insertNewArticleHeader(ubId, postTitle, destinationUbId, website);
            } else {
                ArticleHeader ah = existing.get();
                ah.setSlug(ubId);
                ah.setPostTitle(postTitle);
                ah.setDestinationUbId(destinationUbId);
                ah.setWebsite(website); // if you store website name
                ah.setUpdatedAt(LocalDateTime.now());
                return articleHeaderRepository.save(ah);
            }
        } else {
            return insertNewArticleHeader(ubId, postTitle, destinationUbId, website);
        }
    }

    private ArticleHeader insertNewArticleHeader(String ubId,
                                                 String postTitle,
                                                 String destinationUbId,
                                                 String website) {
        ArticleHeader ah = new ArticleHeader();
        ah.setUbId(ubId);
        ah.setSlug(ubId);
        ah.setPostTitle(postTitle);
        ah.setDestinationUbId(destinationUbId);
        ah.setWebsite(website);
        ah.setCreatedAt(LocalDateTime.now());
        ah.setUpdatedAt(LocalDateTime.now());
        return articleHeaderRepository.save(ah);
    }

    /* -------------------- Step 4: TextBlock for postIntro -------------------- */

    private void findOrCreateTextBlock(String ubId,
                                       String content,
                                       String type,
                                       String languageCode,
                                       boolean forceUpdate) {
        Optional<TextBlock> existing = textBlockRepository.findByUbId(ubId);
        if (existing.isPresent()) {
            if (forceUpdate) {
                textBlockRepository.delete(existing.get());
                insertNewTextBlock(ubId, content, type, languageCode);
            } else {
                TextBlock tb = existing.get();
                tb.setContent(content);
                tb.setType(type);
                tb.setLanguageCode(languageCode);
                tb.setUpdatedAt(LocalDateTime.now());
                textBlockRepository.save(tb);
            }
        } else {
            insertNewTextBlock(ubId, content, type, languageCode);
        }
    }

    private void insertNewTextBlock(String ubId,
                                    String content,
                                    String type,
                                    String languageCode) {
        TextBlock tb = new TextBlock();
        tb.setUbId(ubId);
        tb.setContent(content);
        tb.setType(type);
        tb.setLanguageCode(languageCode);
        tb.setCreatedAt(LocalDateTime.now());
        tb.setUpdatedAt(LocalDateTime.now());
        textBlockRepository.save(tb);
    }

    /* -------------------- Step 5: Category (destination name) -------------------- */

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

    private String formatUbId(String input) {
        if (input == null) return "";
        return input.toLowerCase().replaceAll("\\s+", "-");
    }
}
