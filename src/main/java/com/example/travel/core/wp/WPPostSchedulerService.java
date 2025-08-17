package com.example.travel.core.wp;

import com.example.travel.core.dto.BuildPostResponse;
import com.example.travel.core.enums.Website;
import com.example.travel.model.Article;
import com.example.travel.model.ArticleHeader;
import com.example.travel.model.Category;
import com.example.travel.model.enums.ArticleStatus;
import com.example.travel.repository.ArticleHeaderRepository;
import com.example.travel.repository.ArticleRepository;
import com.example.travel.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Schedules or publishes posts in WordPress, respecting daily limits.
 */
@Service
@RequiredArgsConstructor
public class WPPostSchedulerService {

    private final WordPressApiClient wpApiClient;
    private final ArticleRepository articleRepository;
    private final ArticleHeaderRepository articleHeaderRepository;
    private final CategoryRepository categoryRepository;

    /**
     * Schedules or publishes an article in WordPress, 
     * updating local DB with scheduled or published status.
     *
     * If 'forcePublish' is true, we ignore scheduling logic 
     * and immediately publish.
     *
     * Days in future / maxPostsPerDay logic is determined by reading:
     *  - website.getMaxPostsPerDay()
     *  - any additional config from arguments 
     */
    public void scheduleOrPublishArticle(BuildPostResponse response, boolean forcePublish, int daysInFuture) {
        // 1) Load the Article
/*
        Article article = articleRepository.findById(articleId)
            .orElseThrow(() -> new RuntimeException("Article not found: " + articleId));
*/
        ArticleHeader header = response.getArticleHeader();

        // 2) Load the parent ArticleHeader
/*
        ArticleHeader header = articleHeaderRepository.findById(article.getArticleHeaderId())
            .orElseThrow(() -> new RuntimeException("ArticleHeader not found: " + article.getArticleHeaderId()));
*/
        Article article = response.getArticle();

        // 3) Load the Website (assuming header holds websiteId)
        if (header.getWebsite() == null) {
            throw new RuntimeException("No websiteId found in ArticleHeader for scheduling");
        }

        Website website = Website.getByWebsiteName(header.getWebsite());
/*
        Website website = websiteRepository.findById(header.getWebsite())
            .orElseThrow(() -> new RuntimeException("Website not found: " + header.getWebsite()));
*/

        Optional<Category> category = categoryRepository.findById(header.getCategoryId());
        Category category1 = category.get();
        Long catId = category1.getWpId();

        // 4) If forcePublish, set publish date to now
        LocalDateTime publishDateTime;
        if (forcePublish) {
            publishDateTime = LocalDateTime.now().plusMinutes(1); 
        } else {
            // 5) Otherwise, find next available slot
            publishDateTime = findNextAvailableSlot(website, daysInFuture);
        }

        // 6) Actually create or update the WordPress post
        //    (If wpArticleId is null, we create a new post. Otherwise, we update the existing one.)
        Long wpPostId;
        if (article.getWpArticleId() == null) {
            // create a new WP post
            wpPostId = wpApiClient.createPost(
                header, 
                article,
                    catId,
                website,
                publishDateTime,
                forcePublish
            );
        } else {
            // update existing post with new date or force publish
            wpPostId = wpApiClient.updatePost(
                article.getWpArticleId(),
                header,
                article,
                    catId,
                website,
                publishDateTime,
                forcePublish
            );
        }

        // 7) Update local article
        article.setWpArticleId(wpPostId);
        article.setScheduledDate(publishDateTime);
        article.setStatus(forcePublish ? ArticleStatus.PUBLISHED : ArticleStatus.SCHEDULED);
        if (forcePublish) {
            article.setPublishedDate(publishDateTime);
        }
        articleRepository.save(article);
    }

    /**
     * Finds the next day/time where the site hasn't exceeded maxPostsPerDay.
     *  - Look up how many articles are scheduled on each day within 'daysInFuture'.
     *  - If we find a day with an open slot, pick e.g. 9am on that day.
     *  - If none found, we keep going beyond daysInFuture until we find a slot.
     */
    private LocalDateTime findNextAvailableSlot(Website website, int daysInFuture) {
        int maxPosts = (website.getMaxPostsPerDay() != null) ? website.getMaxPostsPerDay() : 5;

        // We start from "tomorrow" up to 'daysInFuture' to see if we can schedule
        // If we can't find a day, we keep going
        LocalDateTime now = LocalDateTime.now();
        for (int offset = 0; ; offset++) {
            if (offset > daysInFuture) {
                // if we've gone past daysInFuture, we keep searching 
                // (no limit in this sample)
            }

            LocalDateTime targetDate = now.plusDays(offset).withHour(9).withMinute(0).withSecond(0);

            // count how many articles are scheduled on that day
            int scheduledCount = countScheduledArticlesOnDay(website.getWebsiteName(), targetDate.toLocalDate());
            if (scheduledCount < maxPosts) {
                // We found a day with an available slot
                // Optional: you could schedule at 9am + scheduledCount hours 
                // to space them out, etc.
                return targetDate.plusHours(scheduledCount);
            }
        }
    }

    /**
     * Count how many articles are scheduled on a given date for the website.
     */
    private int countScheduledArticlesOnDay(String websiteName, java.time.LocalDate date) {
        // fetch all article headers for website,
        // join to articles with status=SCHEDULED whose scheduledDate is that day
        // this is a naive approach for demonstration
        List<Article> allArticles = articleRepository.findAll();
        long count = allArticles.stream()
            .filter(a -> a.getScheduledDate() != null)
            .filter(a -> a.getStatus() == ArticleStatus.SCHEDULED)
            .filter(a -> {
                // Check if the parent header has matching websiteName
                Optional<ArticleHeader> hdrOpt = articleHeaderRepository.findById(a.getArticleHeaderId());
                if (hdrOpt.isEmpty()) return false;
                ArticleHeader ah = hdrOpt.get();
                if (!websiteName.equals(ah.getWebsite())) return false;

                // Now check if a.scheduledDate is on the given date
                return a.getScheduledDate().toLocalDate().isEqual(date);
            })
            .count();

        return (int) count;
    }
}
