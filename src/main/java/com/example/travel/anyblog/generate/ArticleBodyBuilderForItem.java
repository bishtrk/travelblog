package com.example.travel.anyblog.generate;

import com.example.travel.anyblog.generate.dto.ItemAggregateContentResponse;
import com.example.travel.anyblog.generate.dto.ItemType;
import com.example.travel.core.enums.PostStyle;
import com.example.travel.core.enums.PostType;
import com.example.travel.model.Item;
import com.example.travel.model.Props;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Generates the main post body (HTML or Gutenberg blocks)
 * based on the post type/style. 
 */
@Service
@Slf4j
public class ArticleBodyBuilderForItem {

    /**
     * Build the body text (HTML or WP block-based) for the given post style.
     */
    public String buildBody(ItemAggregateContentResponse data, PostType postType, PostStyle postStyle) {
        // "data" has the destination, items, etc.
        StringBuilder sb = new StringBuilder();

        // Example: add an opening paragraph or header
        sb.append("<!-- Start of auto-generated content -->\n");

        // A simple switch on postStyle
        switch (postStyle) {
            case LISTICLE:
                sb.append(buildListicleBody(data, postType));
                break;
            case ARTICLE_WITH_MULTI_H2:
//                sb.append(buildMultiH2Body(data, postType));
                break;
            default:
                log.warn("Unsupported post style: {}. Using fallback approach.", postStyle);
                // fallback
  //              sb.append(buildMultiH2Body(data, postType));
        }

        sb.append("\n<!-- End of auto-generated content -->");
        return sb.toString();
    }

    /**
     * Build a "listicle" style post body. E.g. "10 Best Things to Do in X"
     * We'll loop over the items, output an H2 or H3 for each item, etc.
     */
    private String buildListicleBody(ItemAggregateContentResponse data, PostType postType) {
        StringBuilder sb = new StringBuilder();
//        List<ItemHeader> headers = data.getItemHeaders();
        List<Item> items = data.getItems();

        // We'll create a simple numbered list. 
        int counter = 1;
        for (Item item : items) {
            // find the matching items item
            //Item attr = findLocalizedItem(items, item.getId());

            sb.append("<h2>").append(counter++).append(". ").append(escapeHtml(item.getTitle())).append("</h2>\n");

            switch (item.getType()) {
                case ItemType.LAKE:
                    sb.append(buildLakeItemContent(item));
            }
            }
        return sb.toString();
        }

    private String buildLakeItemContent(Item item) {
        Props props = item.getProps();
        StringBuilder sb = new StringBuilder();
        sb.append("<p>").append(escapeHtml(props.getWhatToSeeOrDo())).append("</p>\n");
        // highlight, recommendation, tip, etc. can be appended
        if (props.getDontMiss() != null) {
            sb.append("<p><strong>Don't Miss:</strong> ")
                    .append(escapeHtml(props.getDontMiss())).append("</p>\n");
        }
        return sb.toString();
    }

    /**
     * Build a style where each item is an <h2>, plus paragraphs below.
     */
    /*private String buildMultiH2Body(AggregateContentResponse data, PostType postType) {
        StringBuilder sb = new StringBuilder();
        List<ItemHeader> headers = data.getItemHeaders();
        List<Item> localized = data.getItems();

        // We'll just create an H2 for each item
        for (ItemHeader hdr : headers) {
            Item attr = findLocalizedItem(localized, hdr.getId());
            sb.append("<h2>").append(escapeHtml(hdr.getName())).append("</h2>\n");
            if (attr != null) {
                sb.append("<p>").append(escapeHtml(attr.getWhatToSeeOrDo())).append("</p>\n");
            } else {
                sb.append("<p>(No localized data)</p>\n");
            }
        }
        return sb.toString();
    }*/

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
