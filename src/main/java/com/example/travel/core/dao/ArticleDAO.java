package com.example.travel.core.dao;

import com.example.travel.anyblog.generate.dto.ItemBuildPostRequest;
import com.example.travel.core.dto.BuildPostRequest;
import com.example.travel.model.Article;
import com.example.travel.model.ArticleHeader;
import com.example.travel.model.enums.ArticleStatus;
import com.example.travel.repository.ArticleHeaderRepository;
import com.example.travel.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ArticleDAO {

    private final ArticleHeaderRepository articleHeaderRepository;
    private final ArticleRepository articleRepository;


    public Optional<ArticleHeader> buildArticleHeader (ArticleHeader header,
                                                       BuildPostRequest request,
                                                       String finalTitle) {

//        header.setInternalTitle("Internal Post for " + finalTitle);
        header.setSlug(generateSlug(finalTitle)); // e.g., "things-to-do-in-paris"
        header.setWebsite(request.getWebsite().getWebsiteName());       // might come from request
        header.setDestinationId(request.getAggregated().getDestination().getId());
        header.setArticleType(request.getNewPostReq().getPostType());     // or set from request if you stored an enums for article type
//        header.setCategoryIds(null);     // to be synced later or set from request
//        header.setTagIds(null);
//        header.setFeaturedImageId(null); // image sync might come later
//        header.setImageIds(null);
//        header.setCreatedAt(LocalDateTime.now());
        header.setUpdatedAt(LocalDateTime.now());
        // Save it
        ArticleHeader savedHeader = articleHeaderRepository.save(header);

        return Optional.of(savedHeader);
    }

    public Optional<ArticleHeader> buildArticleHeader (ArticleHeader header,
                                                       ItemBuildPostRequest request,
                                                       String finalTitle) {

//        header.setInternalTitle("Internal Post for " + finalTitle);
        header.setSlug(generateSlug(finalTitle)); // e.g., "things-to-do-in-paris"
        header.setWebsite(request.getWebsite().getWebsiteName());       // might come from request

        header.setContainerId(request.getAggregated().getContainer().getId());

        header.setArticleType(request.getNewPostReq().getPostType());     // or set from request if you stored an enums for article type
//        header.setCategoryIds(null);     // to be synced later or set from request
//        header.setTagIds(null);
//        header.setFeaturedImageId(null); // image sync might come later
//        header.setImageIds(null);
//        header.setCreatedAt(LocalDateTime.now());
        header.setUpdatedAt(LocalDateTime.now());
        // Save it
        ArticleHeader savedHeader = articleHeaderRepository.save(header);

        return Optional.of(savedHeader);
    }

    public Optional<Article> buildArticle (ArticleHeader articleHeader,
                                           Article article,
                                               BuildPostRequest request,
                                               String finalTitle,
                                               String combinedBody) {
        // Now create or update Article with localized info

        article.setArticleHeaderId(articleHeader.getId());
        article.setLanguageCode(request.getNewPostReq().getLanguage());
//        article.setWpArticleId(null);  // not yet published to WP
        // Possibly store the same authorId we found earlier or a random one
//        article.setAuthorId(null);     // We'll set in another step or if it’s in the request
        article.setTitle(finalTitle);
//        article.setIntro(null);        // We'll store combined in 'body' or separate fields
        article.setBody(combinedBody);
//        article.setOutro(null);
//        article.setReferenceLinks(null);
        article.setStatus(ArticleStatus.GENERATED);
//        article.setScheduledDate(null);
//        article.setPublishedDate(null);
//        article.setCreatedAt(LocalDateTime.now());
        article.setUpdatedAt(LocalDateTime.now());

        return Optional.of(article);
    }

    public Optional<Article> buildArticle (ArticleHeader articleHeader,
                                           Article article,
                                           ItemBuildPostRequest request,
                                           String finalTitle,
                                           String combinedBody) {
        // Now create or update Article with localized info

        article.setArticleHeaderId(articleHeader.getId());
        article.setLanguageCode(request.getNewPostReq().getLanguage());
//        article.setWpArticleId(null);  // not yet published to WP
        // Possibly store the same authorId we found earlier or a random one
//        article.setAuthorId(null);     // We'll set in another step or if it’s in the request
        article.setTitle(finalTitle);
//        article.setIntro(null);        // We'll store combined in 'body' or separate fields
        article.setBody(combinedBody);
//        article.setOutro(null);
//        article.setReferenceLinks(null);
        article.setStatus(ArticleStatus.GENERATED);
//        article.setScheduledDate(null);
//        article.setPublishedDate(null);
//        article.setCreatedAt(LocalDateTime.now());
        article.setUpdatedAt(LocalDateTime.now());

        return Optional.of(article);
    }

    public Optional<ArticleHeader> createNewArticleHeader (ArticleHeader articleHeader,
                                                           BuildPostRequest request,
                                                           String finalTitle,
                                                           String combinedBody) {

        ArticleHeader header = new ArticleHeader();
        header.setInternalTitle("Internal Post for " + finalTitle);
        header.setSlug(generateSlug(finalTitle)); // e.g., "things-to-do-in-paris"
        header.setWebsite(request.getWebsite().getWebsiteName());       // might come from request
        header.setDestinationId(request.getAggregated().getDestination().getId());
        header.setArticleType(null);     // or set from request if you stored an enums for article type
        header.setCategoryId(null);     // to be synced later or set from request
        header.setTagIds(null);
        header.setFeaturedImageId(null); // image sync might come later
        header.setImageIds(null);
        header.setCreatedAt(LocalDateTime.now());
        header.setUpdatedAt(LocalDateTime.now());
        // Save it
        ArticleHeader savedHeader = articleHeaderRepository.save(header);

        return Optional.of(savedHeader);

    }

    public Optional<Article> createNewArticle (ArticleHeader articleHeader,
                                               BuildPostRequest request,
                                               String finalTitle,
                                               String combinedBody) {
        // Now create or update Article with localized info
        Article article = new Article();
        article.setArticleHeaderId(articleHeader.getId());
        article.setLanguageCode(request.getNewPostReq().getLanguage());
        article.setWpArticleId(null);  // not yet published to WP
        // Possibly store the same authorId we found earlier or a random one
        article.setAuthorId(null);     // We'll set in another step or if it’s in the request
        article.setTitle(finalTitle);
        article.setIntro(null);        // We'll store combined in 'body' or separate fields
        article.setBody(combinedBody);
        article.setOutro(null);
        article.setReferenceLinks(null);
        article.setStatus(ArticleStatus.GENERATED);
        article.setScheduledDate(null);
        article.setPublishedDate(null);
        article.setCreatedAt(LocalDateTime.now());
        article.setUpdatedAt(LocalDateTime.now());

         articleRepository.save(article);

         return Optional.of(article);
    }

    /**
     * Utility: generate a slug from the finalTitle
     * e.g. "10 Best Things to Do in Paris" -> "10-best-things-to-do-in-paris"
     */
    private String generateSlug(String finalTitle) {
        return finalTitle
                .toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")    // replace non-alphanumeric with dashes
                .replaceAll("-+", "-")           // remove multiple dashes
                .replaceAll("^-|-$", "");        // remove leading/trailing dashes
    }
}
