package com.example.travel.core;

import com.example.travel.core.dto.*;
import com.example.travel.core.services.CategoryTagSyncService;
import com.example.travel.core.services.ImageService;
import com.example.travel.core.wp.WPPostSchedulerService;
import com.example.travel.model.AttractionHeader;
import com.example.travel.model.Category;
import com.example.travel.model.Destination;
import com.example.travel.repository.DestinationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Orchestrates the creation of a new blog post from start to finish.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NewPostWorkflowOrchestrator {

    private final ContentAggregationService contentAggregationService;
    private final ContentBuilderService contentBuilderService;
    private final BuildPostService buildPostService;
    private final CategoryTagSyncService categoryTagSyncService;
    private final ImageService imageService;
    private final WPPostSchedulerService wpPostSchedulerService;

    private final boolean ENABLE_IMAGES= false;
    private final DestinationRepository destinationRepository;

    public List<PostCreationResponse> createNewPost(NewPostRequest request) {

        List<PostCreationResponse> responses = new ArrayList<>();
        String destinationType = request.getDestinationType();

        if (destinationType.equalsIgnoreCase("country")) {
            List<Destination> list = destinationRepository.findByParentUbId(request.getDestUbId());
            for (Destination dest: list) {
                request.setDestUbId(dest.getUbId());
                responses.add(createNewPostSingle(request));
            }
        }
        if (destinationType.equalsIgnoreCase("city")) {
            responses.add(createNewPostSingle(request));
        }

        return responses;
    }

    /**
     * Creates a brand-new post.
     * Steps:
     *  1) Aggregate data
     *  2) Build content body
     *  3) Build post (ArticleHeader, Article in Mongo) -> status=GENERATED
     *  4) Sync category/tags in WP (optional)
     *  5) Ensure images for each attraction (or featured)
     *  6) Possibly schedule or publish post in WP
     */
    public PostCreationResponse createNewPostSingle(NewPostRequest req) {
        log.info("Starting new post creation: {}", req);

        // Step 1: Aggregate data
        AggregateContentResponse aggregated = contentAggregationService.aggregate(req);

        log.info("Aggregated data for destination={}, #attractions={}",
                aggregated.getDestination().getName(), aggregated.getAttractions().size());

        // Step 2: Build post body
        String postBody = contentBuilderService.buildBody(
                aggregated,
                req.getPostType(),
                req.getPostStyle()
        );

        String intro = "Welcome to our new travel post about " + aggregated.getDestination().getName() + "!";
        String outro = "Hope you enjoyed this post and plan your trip soon!";

        // Step 3: Build & save post (ArticleHeader + Article)
        BuildPostRequest buildReq = new BuildPostRequest();
        buildReq.setNewPostReq(req);
        buildReq.setGeneratedBody(postBody);
        buildReq.setAttractionCount(aggregated.getAttractions().size());
        buildReq.setWebsite(aggregated.getWebsite());
        buildReq.setAggregated(aggregated);

        //intro is supposedly already populated in Article but we will using this intro if it is not.
//        buildReq.setIntro(intro);
        buildReq.setOutro(outro);

        BuildPostResponse buildResp = buildPostService.buildAndSavePost(buildReq);
        log.info("Article created: headerId={}, articleId={}, status={}",
                buildResp.getArticleHeaderId(),
                buildResp.getArticleId(),
                buildResp.getStatus());

//        buildReq.setGeneratedBody(postBody);

        // Step 4: Ensure category/tags exist in WP
        // If you have e.g. one category from aggregation:
        if (aggregated.getCategory() != null) {
            Category category = categoryTagSyncService.ensureCategories(
                    aggregated.getCategory().getName(),
                    aggregated.getWebsite()
            );

            buildResp.getArticleHeader().setCategoryId(category.getId());

        }
        // If you want to ensure multiple tags from aggregated data:
        if (aggregated.getTags() != null && !aggregated.getTags().isEmpty()) {
            List<String> tagNames = aggregated.getTags().stream()
                    .map(t -> t.getName())
                    .collect(Collectors.toList());
            categoryTagSyncService.ensureTags(tagNames, aggregated.getWebsite());

            //TODO set tags on article header entity
        }

        if(ENABLE_IMAGES) {
            // Step 5: Ensure images for each attraction or for the destination
            // e.g., we loop over attractions and call imageService.ensureImage(...)
            for (AttractionHeader ah : aggregated.getAttractionHeaders()) {
                String searchTerm = ah.getName();
                // pass website name from aggregator
                imageService.ensureImage(searchTerm, aggregated.getWebsite(), false);
            }
            // or ensure a featured image for the destination
            imageService.ensureImage(aggregated.getDestination().getName(), aggregated.getWebsite(), true);
        }

        // Step 6 (Optional): schedule or publish post in WP
        // (If you want to do it immediately)
        if (req.isAutoPublish()) {
            // For example, if user wants immediate publish or scheduling
            boolean forcePublish = req.isForcePublish();
            int daysInFuture = 14; // or from config
            wpPostSchedulerService.scheduleOrPublishArticle(
                    buildResp,
                    forcePublish,
                    daysInFuture
            );
        }

        // Return final response
        PostCreationResponse pcr = new PostCreationResponse();
        pcr.setArticleHeaderId(buildResp.getArticleHeaderId());
        pcr.setArticleId(buildResp.getArticleId());
        pcr.setFinalTitle(buildResp.getFinalTitle());
        pcr.setStatus(buildResp.getStatus());
        return pcr;
    }
}
