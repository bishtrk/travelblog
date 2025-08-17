package com.example.travel.core.dto;


import com.example.travel.model.enums.ArticleStatus;
import lombok.Data;

/**
 * Returned by the orchestrator (and hence the controller)
 * so the client knows which article was created.
 */
@Data
public class PostCreationResponse {
    private String articleHeaderId;
    private String articleId;
    private String finalTitle;
    private ArticleStatus status;
}

