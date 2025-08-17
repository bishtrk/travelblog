package com.example.travel.anyblog.generate;


import com.example.travel.anyblog.generate.dto.*;
import com.example.travel.core.dto.*;
import com.example.travel.core.services.CategoryTagSyncService;
import com.example.travel.core.services.ImageService;
import com.example.travel.core.wp.WPPostSchedulerService;
import com.example.travel.model.Category;
import com.example.travel.model.Container;
import com.example.travel.repository.ContainerRepository;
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
public class PostNewArticleFromItem {

    private final ItemContentAggregationService contentAggregationService;
    private final ArticleBodyBuilderForItem articleBodyBuilderForItem;
    private final ItemBuildPostService buildPostService;
    private final CategoryTagSyncService categoryTagSyncService;
    private final ImageService imageService;
    private final WPPostSchedulerService wpPostSchedulerService;

    private final boolean ENABLE_IMAGES= false;
    private final ContainerRepository containerRepository;

    public List<PostCreationResponse> createNewPost(ItemNewPostRequest request) {

        List<PostCreationResponse> responses = new ArrayList<>();
        String containerType = request.getContainerType();

        if (containerType.equalsIgnoreCase("country")) {
            List<Container> list = containerRepository.findByParentUbId(request.getDestUbId());
            for (Container dest: list) {
                request.setDestUbId(dest.getUbId());
                responses.add(createNewPostSingle(request));
            }
        }
        if (containerType.equalsIgnoreCase("city")) {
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
     *  5) Ensure images for each item (or featured)
     *  6) Possibly schedule or publish post in WP
     */
    public PostCreationResponse createNewPostSingle(ItemNewPostRequest req) {
        log.info("Starting new post creation: {}", req);

        // Step 1: Aggregate data
        ItemAggregateContentResponse aggregated = contentAggregationService.aggregate(req);

        log.info("Aggregated data for container={}, #items={}",
                aggregated.getContainer().getName(), aggregated.getItems().size());

        // Step 2: Build post body
        String postBody = articleBodyBuilderForItem.buildBody(
                aggregated,
                req.getPostType(),
                req.getPostStyle()
        );

        String intro = "Welcome to our new travel post about " + aggregated.getContainer().getName() + "!";
        String outro = "Hope you enjoyed this post and plan your trip soon!";

        // Step 3: Build & save post (ArticleHeader + Article)
        ItemBuildPostRequest buildReq = new ItemBuildPostRequest();
        buildReq.setNewPostReq(req);
        buildReq.setGeneratedBody(postBody);
        buildReq.setItemCount(aggregated.getItems().size());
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

        if(ENABLE_IMAGES) {}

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
