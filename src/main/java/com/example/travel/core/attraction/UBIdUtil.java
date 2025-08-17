package com.example.travel.core.attraction;

import com.example.travel.core.enums.PostType;
import com.example.travel.model.Destination;

public class UBIdUtil {

    public static String buildArticleHeaderUbId (Destination destination, PostType postType) {

        return postType.name() + "-" +destination.getUbId();

    }

}
