package com.example.travel.core;

import com.example.travel.core.dto.AggregateContentResponse;
import com.example.travel.core.enums.PostStyle;
import com.example.travel.core.enums.PostType;
import com.example.travel.model.AttractionHeader;
import com.example.travel.model.Attraction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Generates the main post body (HTML or Gutenberg blocks)
 * based on the post type/style. 
 */
@Service
@Slf4j
public class ContentBuilderService {

    /**
     * Build the body text (HTML or WP block-based) for the given post style.
     */
    public String buildBody(AggregateContentResponse data, PostType postType, PostStyle postStyle) {
        // "data" has the destination, attractions, etc.
        StringBuilder sb = new StringBuilder();

        // Example: add an opening paragraph or header
        sb.append("<!-- Start of auto-generated content -->\n");

        // A simple switch on postStyle
        switch (postStyle) {
            case LISTICLE:
                sb.append(buildListicleBody(data, postType));
                break;
            case ARTICLE_WITH_MULTI_H2:
                sb.append(buildMultiH2Body(data, postType));
                break;
            default:
                log.warn("Unsupported post style: {}. Using fallback approach.", postStyle);
                // fallback
                sb.append(buildMultiH2Body(data, postType));
        }

        sb.append("\n<!-- End of auto-generated content -->");
        return sb.toString();
    }

    /**
     * Build a "listicle" style post body. E.g. "10 Best Things to Do in X"
     * We'll loop over the attractions, output an H2 or H3 for each item, etc.
     */
    private String buildListicleBody(AggregateContentResponse data, PostType postType) {
        StringBuilder sb = new StringBuilder();
        List<AttractionHeader> headers = data.getAttractionHeaders();
        List<Attraction> localized = data.getAttractions();

        // We'll create a simple numbered list. 
        int counter = 1;
        for (AttractionHeader hdr : headers) {
            // find the matching localized attraction
            Attraction attr = findLocalizedAttraction(localized, hdr.getId());
            sb.append("<h2>").append(counter++).append(". ").append(escapeHtml(hdr.getName())).append("</h2>\n");
            
            if (attr != null) {
                sb.append("<p>").append(escapeHtml(attr.getWhatToSeeOrDo())).append("</p>\n");
                // highlight, recommendation, tip, etc. can be appended
                if (attr.getDontMiss() != null) {
                    sb.append("<p><strong>Don't Miss:</strong> ")
                      .append(escapeHtml(attr.getDontMiss())).append("</p>\n");
                }
            } else {
                // fallback if no localized version found
                sb.append("<p>No localized info available.</p>\n");
            }
        }
        return sb.toString();
    }

    /**
     * Build a style where each attraction is an <h2>, plus paragraphs below.
     */
    private String buildMultiH2Body(AggregateContentResponse data, PostType postType) {
        StringBuilder sb = new StringBuilder();
        List<AttractionHeader> headers = data.getAttractionHeaders();
        List<Attraction> localized = data.getAttractions();

        // We'll just create an H2 for each attraction
        for (AttractionHeader hdr : headers) {
            Attraction attr = findLocalizedAttraction(localized, hdr.getId());
            sb.append("<h2>").append(escapeHtml(hdr.getName())).append("</h2>\n");
            if (attr != null) {
                sb.append("<p>").append(escapeHtml(attr.getWhatToSeeOrDo())).append("</p>\n");
            } else {
                sb.append("<p>(No localized data)</p>\n");
            }
        }
        return sb.toString();
    }

    /**
     * Helper to find the matching localized Attraction for a given AttractionHeader.
     */
    private Attraction findLocalizedAttraction(List<Attraction> list, String attractionHeaderId) {
        return list.stream()
            .filter(a -> attractionHeaderId.equals(a.getAttractionHeaderId()))
            .findFirst()
            .orElse(null);
    }

    /**
     * Very simple HTML escape. For real usage, you might use org.apache.commons.lang3.StringEscapeUtils 
     * or something similar.
     */
    private String escapeHtml(String text) {
        if (text == null) return "";
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;");
    }
}
