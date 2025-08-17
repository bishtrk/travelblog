package com.example.travel.core.helpers;


public class ArticleHelper {

    /**
     * Utility: combine intro, body, outro into a single large body, or do partial concatenation.
     */
    public static String combineIntroOutro(String intro, String body, String outro) {
        StringBuilder sb = new StringBuilder();
        if (intro != null && !intro.isEmpty()) {
            sb.append("<p>").append(intro).append("</p>\n");
        }
        sb.append(body);
        if (outro != null && !outro.isEmpty()) {
            sb.append("\n<p>").append(outro).append("</p>");
        }
        return sb.toString();
    }
}
