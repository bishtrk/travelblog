package com.example.travel.anyblog.generate;


import com.example.travel.anyblog.ArticleHeaderForContainerUBIdUtil;
import com.example.travel.anyblog.generate.dto.ItemBuildPostRequest;
import com.example.travel.core.dao.ArticleDAO;
import com.example.travel.core.dto.BuildPostResponse;
import com.example.travel.core.enums.PostStyle;
import com.example.travel.core.enums.PostType;
import com.example.travel.model.Article;
import com.example.travel.model.ArticleHeader;
import com.example.travel.model.Container;
import com.example.travel.model.enums.ArticleStatus;
import com.example.travel.repository.ArticleHeaderRepository;
import com.example.travel.repository.ArticleRepository;
import com.example.travel.repository.ContainerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ItemBuildPostService {

    private final ArticleHeaderRepository articleHeaderRepository;
    private final ArticleRepository articleRepository;
    private final ContainerRepository containerRepository;

    private final ArticleDAO articleDAO;

    /**
     * Builds final post content (intro + body + outro), 
     * builds a final title, and persists in Mongo as "GENERATED".
     */
    public BuildPostResponse buildAndSavePost(ItemBuildPostRequest request) {

/*        // 1) Combine body with intro & outro
        String combinedBody = combineIntroOutro(
            request.getIntro(), 
            request.getGeneratedBody(), 
            request.getOutro()
        );*/

        // 2) Build final title
        String finalTitle = buildTitle(
                request.getAggregated().getContainer().getId(),
            request.getNewPostReq().getPostType(),
            request.getNewPostReq().getPostStyle(),
            request.getItemCount()
        );

        //String ubId = getUbId(request);

        String ubId = ArticleHeaderForContainerUBIdUtil.buildArticleHeaderUbId(request.getAggregated().getContainer(), request.getNewPostReq().getPostType());

        // 3) Create or update ArticleHeader and Article
        Optional<ArticleHeader> articleHeader = articleHeaderRepository.findByUbId(ubId);


//        Optional<Article> articleOpt = Optional.of(article);

        articleHeader = articleDAO.buildArticleHeader(articleHeader.get(), request, finalTitle);
        articleHeaderRepository.save(articleHeader.get());

        Optional<Article> articleOpt = articleRepository.
                findByArticleHeaderIdAndLanguageCode(articleHeader.get().getId(), request.getNewPostReq().getLanguage());

        if(articleOpt.isEmpty()) {
            articleOpt = Optional.of(new Article());
        }
        //TODO - is this status correct?
        articleOpt.get().setStatus(ArticleStatus.GENERATED);
        articleDAO.buildArticle(articleHeader.get(), articleOpt.get(), request, finalTitle, request.getGeneratedBody());
        articleRepository.save(articleOpt.get());

        // 4) Return a response object
        BuildPostResponse response = new BuildPostResponse();
        response.setArticleHeaderId(articleHeader.get().getId());
        response.setArticle(articleOpt.get());
        response.setArticleHeader(articleHeader.get());

        response.setArticleId(articleOpt.get().getId());

        response.setFinalTitle(finalTitle);
        response.setStatus(ArticleStatus.GENERATED);


        return response;
    }


    private String getUbId (ItemBuildPostRequest request) {

        String ubId = null;
        String destname = request.getAggregated().getContainer().getName();
        String destParentName = request.getAggregated().getContainer().getParentUbId();

        String fqdn = destname + "-" + destParentName;
        switch (request.getNewPostReq().getPostType()) {
            case THINGS_TO_DO:
                ubId = "things-to-do-in-" + fqdn.toLowerCase().replaceAll("\\s+", "-");
        }

        return ubId;
    }


    /**
     * Utility: build a final title. 
     * Example logic:
     *  - If postStyle == LISTICLE, prefix "X Best " if we have itemCount
     *  - Use Container's name
     *  - Possibly add a suffix
     */
    private String buildTitle(String containerId, PostType postType, PostStyle style, int itemCount) {
        Optional<Container> destOpt = containerRepository.findById(containerId);
        String destName = destOpt.map(Container::getName).orElse("Unknown Place");

        StringBuilder sb = new StringBuilder();

        // If it's a listicle, we might do: "10 Best Things to Do in Paris"
        if (style == PostStyle.LISTICLE) {
            sb.append(itemCount).append(" Best ");
        }

        // If postType == THINGS_TO_DO, etc.
        switch (postType) {
            case THINGS_TO_DO:
                sb.append("Things to Do in ");
                break;
            case THINGS_TO_DO_RAINY_DAY:
                sb.append("Things to Do on a Rainy Day in ");
                break;
            case THINGS_TO_DO_WINTER:
                sb.append("Things to Do in Winter in ");
                break;
            default:
                sb.append("Travel Tips for ");
        }

        sb.append(destName);

        // Possibly add a suffix if we want
        // e.g. " (You Must Try These!)"
        // sb.append(" (You Must Try These!)");

        return sb.toString();
    }
}
