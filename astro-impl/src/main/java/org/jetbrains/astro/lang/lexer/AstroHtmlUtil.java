// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.lang.lexer;

import consulo.util.lang.ThreeState;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * The HTML rules of the Astro lexer: empty elements and the end tags implied by an opening tag.
 */
public final class AstroHtmlUtil {
    private static final Set<String> EMPTY_TAGS_MAP = Set.of(
        "area", "base", "basefont", "br", "col", "embed", "frame", "hr", "meta", "img", "input", "isindex", "link", "param", "source", "track",
        "wbr"
    );

    private static final Set<String> OPTIONAL_END_TAGS_MAP = Set.of(
        "head",
        "caption", "colgroup", "dd", "dt", "embed", "li", "noembed", "optgroup", "option", "p", "rt", "rp", "tbody", "td", "tfoot", "th",
        "thead", "tr"
    );

    private static final Map<String, Set<String>> AUTO_CLOSE_BY_OPENING_TAG = new HashMap<>();

    static {
        AUTO_CLOSE_BY_OPENING_TAG.put("colgroup", Set.of("colgroup", "tbody", "tfoot", "thead"));
        AUTO_CLOSE_BY_OPENING_TAG.put("dd", Set.of("dd", "dt"));
        AUTO_CLOSE_BY_OPENING_TAG.put("dt", Set.of("dd", "dt"));
        AUTO_CLOSE_BY_OPENING_TAG.put("head", Set.of("body"));
        AUTO_CLOSE_BY_OPENING_TAG.put("li", Set.of("li"));
        AUTO_CLOSE_BY_OPENING_TAG.put("optgroup", Set.of("optgroup"));
        AUTO_CLOSE_BY_OPENING_TAG.put("option", Set.of("optgroup", "option"));
        AUTO_CLOSE_BY_OPENING_TAG.put("p", Set.of("address", "article", "aside", "blockquote", "center", "details", "div", "dl", "fieldset",
            "figcaption", "figure", "footer", "form", "h1", "h2", "h3", "h4", "h5", "h6", "header",
            "hgroup", "hr", "main", "menu", "nav", "ol", "p", "pre", "search", "section", "table", "ul"));
        AUTO_CLOSE_BY_OPENING_TAG.put("rp", Set.of("rp", "rt"));
        AUTO_CLOSE_BY_OPENING_TAG.put("rt", Set.of("rp", "rt"));
        AUTO_CLOSE_BY_OPENING_TAG.put("tbody", Set.of("tbody", "tfoot"));
        AUTO_CLOSE_BY_OPENING_TAG.put("td", Set.of("td", "th"));
        AUTO_CLOSE_BY_OPENING_TAG.put("th", Set.of("td", "th"));
        AUTO_CLOSE_BY_OPENING_TAG.put("thead", Set.of("tbody", "tfoot"));
        AUTO_CLOSE_BY_OPENING_TAG.put("tr", Set.of("tr"));
    }

    private AstroHtmlUtil() {
    }

    public static boolean isSingleHtmlTag(String tagName, boolean caseSensitive) {
        return EMPTY_TAGS_MAP.contains(caseSensitive ? tagName : tagName.toLowerCase());
    }

    public static boolean isTagWithOptionalEnd(String tagName, boolean caseSensitive) {
        return OPTIONAL_END_TAGS_MAP.contains(caseSensitive ? tagName : tagName.toLowerCase());
    }

    public static ThreeState canOpeningTagAutoClose(String tagToClose, String openingTag, boolean caseSensitive) {
        String normalizedTagToClose = caseSensitive ? tagToClose : tagToClose.toLowerCase();
        String normalizedOpeningTag = caseSensitive ? openingTag : openingTag.toLowerCase();
        if (!OPTIONAL_END_TAGS_MAP.contains(normalizedTagToClose)) {
            return ThreeState.NO;
        }
        Set<String> closingTags = AUTO_CLOSE_BY_OPENING_TAG.get(normalizedTagToClose);
        if (closingTags != null && closingTags.contains(normalizedOpeningTag)) {
            return ThreeState.YES;
        }
        return ThreeState.UNSURE;
    }
}
