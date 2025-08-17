package com.example.travel.anyblog.generate.dto;

import com.example.travel.model.Article;
import com.example.travel.model.ArticleHeader;
import com.example.travel.model.enums.ArticleStatus;
import lombok.Data;

@Data
public class ItemBuildPostResponse {
    private String articleHeaderId;
    private String articleId;
    private String finalTitle;
    ArticleStatus status;  // e.g., GENERATED

    private ArticleHeader articleHeader;
    private Article article;
}
