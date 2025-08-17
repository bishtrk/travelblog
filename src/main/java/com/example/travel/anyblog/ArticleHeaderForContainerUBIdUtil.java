package com.example.travel.anyblog;

import com.example.travel.core.enums.PostType;
import com.example.travel.model.Container;

public class ArticleHeaderForContainerUBIdUtil {

    public static String buildArticleHeaderUbId(Container container, PostType postType) {

        return postType.name() + "-" +container.getUbId();

    }

}
