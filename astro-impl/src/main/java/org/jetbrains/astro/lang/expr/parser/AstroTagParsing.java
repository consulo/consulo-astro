// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.lang.expr.parser;

import com.intellij.lang.javascript.JSElementTypes;
import com.intellij.lang.javascript.JSTokenTypes;
import consulo.javascript.language.JavaScriptLanguage;
import consulo.language.ast.IElementType;
import consulo.language.parser.PsiBuilder;
import consulo.xml.language.psi.XmlElementType;
import consulo.xml.language.psi.XmlTokenType;
import consulo.xml.localize.XmlErrorLocalize;
import org.jetbrains.astro.lang.lexer.AstroHtmlUtil;
import org.jetbrains.astro.lang.lexer.AstroLexer;
import org.jetbrains.astro.lang.lexer.AstroTokenTypes;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;

/**
 * The HTML tags in an embedded expression ({@code {items.map(item => <li class={item.kind}>{item.name}</li>)}}): JSX
 * literal tags
 * ({@code XML_LITERAL_EXPRESSION}) with attributes, whose embedded expressions are {@code EMBEDDED_EXPRESSION}
 * elements parsed in place (not the lazily parsed {@code XML_JS_SCRIPT} of JSX).
 */
final class AstroTagParsing {
    private final AstroExpressionParser.AstroExpressionParsing myExpressionParsing;
    private final Deque<String> myOpenTags = new ArrayDeque<>();

    AstroTagParsing(AstroExpressionParser.AstroExpressionParsing expressionParsing) {
        myExpressionParsing = expressionParsing;
    }

    /**
     * Parses a tag, and the tags that follow it once an opening tag ends it ({@code <p>a<p>b}): they belong to the same
     * primary expression.
     */
    void parseTags(PsiBuilder builder) {
        while (parseTag(builder) && builder.getTokenType() == XmlTokenType.XML_START_TAG_START) {
        }
    }

    /**
     * @return whether the tag was ended by the opening tag that follows it
     */
    private boolean parseTag(PsiBuilder builder) {
        PsiBuilder.Marker tag = builder.mark();
        builder.advanceLexer();
        String name = "";
        if (builder.getTokenType() == XmlTokenType.XML_NAME) {
            String text = builder.getTokenText();
            name = text != null ? text : "";
            builder.advanceLexer();
        }
        parseHeader(builder);

        if (builder.getTokenType() == XmlTokenType.XML_EMPTY_ELEMENT_END) {
            builder.advanceLexer();
            tag.done(XmlElementType.HTML_TAG);
            return false;
        }
        if (builder.getTokenType() == XmlTokenType.XML_TAG_END) {
            builder.advanceLexer();
        }
        else {
            builder.error(XmlErrorLocalize.tagStartIsNotClosed());
            tag.done(XmlElementType.HTML_TAG);
            return false;
        }
        if (!AstroLexer.isPossiblyComponentTag(name) && AstroHtmlUtil.isSingleHtmlTag(name.toLowerCase(Locale.ROOT), true)) {
            tag.done(XmlElementType.HTML_TAG);
            return false;
        }

        boolean autoClosed;
        myOpenTags.push(name);
        try {
            autoClosed = parseContent(builder, name);
        }
        finally {
            myOpenTags.pop();
        }
        tag.done(XmlElementType.HTML_TAG);
        return autoClosed;
    }

    private void parseHeader(PsiBuilder builder) {
        while (!builder.eof()) {
            IElementType type = builder.getTokenType();
            if (type == XmlTokenType.XML_NAME) {
                PsiBuilder.Marker attribute = builder.mark();
                builder.advanceLexer();
                if (builder.getTokenType() == XmlTokenType.XML_EQ) {
                    builder.advanceLexer();
                    parseAttributeValue(builder);
                }
                attribute.done(XmlElementType.XML_ATTRIBUTE);
            }
            else if (type == AstroTokenTypes.XML_LBRACE) {
                // {...props} / {title}
                PsiBuilder.Marker attribute = builder.mark();
                parseEmbeddedExpression(builder, false);
                while (builder.getTokenType() == XmlTokenType.XML_BAD_CHARACTER) {
                    builder.advanceLexer();
                }
                if (builder.getTokenType() == XmlTokenType.XML_EQ) {
                    builder.advanceLexer();
                    parseAttributeValue(builder);
                }
                attribute.done(XmlElementType.XML_ATTRIBUTE);
            }
            else if (type == XmlTokenType.XML_BAD_CHARACTER || type == JSTokenTypes.XML_STYLE_COMMENT_START) {
                builder.advanceLexer();
            }
            else {
                break;
            }
        }
    }

    private void parseAttributeValue(PsiBuilder builder) {
        PsiBuilder.Marker value = builder.mark();
        IElementType type = builder.getTokenType();
        if (type == XmlTokenType.XML_ATTRIBUTE_VALUE_START_DELIMITER) {
            builder.advanceLexer();
            while (!builder.eof()) {
                IElementType valueType = builder.getTokenType();
                if (valueType == XmlTokenType.XML_ATTRIBUTE_VALUE_END_DELIMITER) {
                    builder.advanceLexer();
                    break;
                }
                if (valueType != XmlTokenType.XML_ATTRIBUTE_VALUE_TOKEN && valueType != XmlTokenType.XML_CHAR_ENTITY_REF
                    && valueType != XmlTokenType.XML_ENTITY_REF_TOKEN) {
                    builder.error(XmlErrorLocalize.xmlParsingUnclosedAttributeValue());
                    break;
                }
                builder.advanceLexer();
            }
        }
        else if (type == AstroTokenTypes.XML_LBRACE) {
            parseEmbeddedExpression(builder, false);
        }
        else if (type == JSTokenTypes.BACKQUOTE) {
            myExpressionParsing.parseAssignmentExpression(builder);
        }
        else if (type == XmlTokenType.XML_ATTRIBUTE_VALUE_TOKEN) {
            builder.advanceLexer();
        }
        value.done(XmlElementType.XML_ATTRIBUTE_VALUE);
    }

    /**
     * @return whether the content was ended by an opening tag that ends the tag
     */
    private boolean parseContent(PsiBuilder builder, String name) {
        TextMarker text = new TextMarker();
        try {
            return doParseContentItems(builder, name, text);
        }
        finally {
            text.terminate();
        }
    }

    /**
     * The {@code XmlText} of the text tokens of the content.
     */
    private static final class TextMarker {
        private PsiBuilder.@org.jspecify.annotations.Nullable Marker myMarker;

        void start(PsiBuilder builder) {
            if (myMarker == null) {
                myMarker = builder.mark();
            }
        }

        void terminate() {
            if (myMarker != null) {
                myMarker.done(XmlElementType.XML_TEXT);
                myMarker = null;
            }
        }
    }

    private static boolean isTextToken(IElementType type) {
        return type == XmlTokenType.XML_DATA_CHARACTERS || type == XmlTokenType.XML_REAL_WHITE_SPACE
            || type == XmlTokenType.XML_CHAR_ENTITY_REF || type == XmlTokenType.XML_ENTITY_REF_TOKEN
            || type == XmlTokenType.XML_BAD_CHARACTER;
    }

    private boolean doParseContentItems(PsiBuilder builder, String name, TextMarker text) {
        while (!builder.eof()) {
            IElementType type = builder.getTokenType();
            if (type != null && isTextToken(type)) {
                text.start(builder);
                builder.advanceLexer();
                continue;
            }
            if (type == XmlTokenType.XML_COMMENT_START) {
                text.terminate();
                PsiBuilder.Marker comment = builder.mark();
                builder.advanceLexer();
                while (!builder.eof() && builder.getTokenType() != XmlTokenType.XML_COMMENT_END
                    && builder.getTokenType() != XmlTokenType.XML_START_TAG_START && builder.getTokenType() != XmlTokenType.XML_END_TAG_START) {
                    builder.advanceLexer();
                }
                if (builder.getTokenType() == XmlTokenType.XML_COMMENT_END) {
                    builder.advanceLexer();
                }
                comment.done(XmlElementType.XML_COMMENT);
                continue;
            }
            text.terminate();
            if (type == XmlTokenType.XML_START_TAG_START) {
                if (closesOptionalEnd(builder, name)) {
                    // <p>a<p>b: the second p ends the first one
                    return true;
                }
                parseTags(builder);
            }
            else if (type == XmlTokenType.XML_END_TAG_START) {
                PsiBuilder.Marker footer = builder.mark();
                builder.advanceLexer();
                String endName = builder.getTokenType() == XmlTokenType.XML_NAME ? builder.getTokenText() : null;
                if (endName == null || endName.equalsIgnoreCase(name)) {
                    if (endName != null) {
                        builder.advanceLexer();
                    }
                    footer.drop();
                    if (builder.getTokenType() == XmlTokenType.XML_TAG_END) {
                        builder.advanceLexer();
                    }
                    else {
                        builder.error(XmlErrorLocalize.xmlParsingClosingTagIsNotDone());
                    }
                    return false;
                }
                if (isOpen(endName)) {
                    footer.rollbackTo();
                    if (!AstroHtmlUtil.isTagWithOptionalEnd(name, false)) {
                        builder.error(XmlErrorLocalize.namedElementIsNotClosed(name));
                    }
                    return false;
                }
                builder.advanceLexer();
                if (builder.getTokenType() == XmlTokenType.XML_TAG_END) {
                    builder.advanceLexer();
                }
                footer.error(XmlErrorLocalize.xmlParsingClosingTagMatchesNothing());
            }
            else if (type == AstroTokenTypes.XML_LBRACE) {
                parseEmbeddedExpression(builder, true);
            }
            else if (type == null || type == AstroTokenTypes.XML_RBRACE || isExpressionToken(type)) {
                // the expression around the tag goes on: the tag isn't closed
                if (!AstroHtmlUtil.isTagWithOptionalEnd(name, false)) {
                    builder.error(XmlErrorLocalize.namedElementIsNotClosed(name));
                }
                return false;
            }
            else {
                builder.advanceLexer();
            }
        }
        if (!AstroHtmlUtil.isTagWithOptionalEnd(name, false)) {
            builder.error(XmlErrorLocalize.namedElementIsNotClosed(name));
        }
        return false;
    }

    private static boolean closesOptionalEnd(PsiBuilder builder, String name) {
        PsiBuilder.Marker mark = builder.mark();
        builder.advanceLexer();
        String child = builder.getTokenType() == XmlTokenType.XML_NAME ? builder.getTokenText() : null;
        mark.rollbackTo();
        return child != null && AstroHtmlUtil.canOpeningTagAutoClose(name, child, false) == consulo.util.lang.ThreeState.YES;
    }

    private static boolean isExpressionToken(IElementType type) {
        return type.getLanguage() == JavaScriptLanguage.INSTANCE && type != JSTokenTypes.XML_STYLE_COMMENT
            && type != JSTokenTypes.XML_STYLE_COMMENT_START && type != AstroTokenTypes.XML_LBRACE;
    }

    private boolean isOpen(String name) {
        for (String open : myOpenTags) {
            if (open.equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Whether the end tag at the current token closes a tag the expression is in.
     */
    boolean isEndOfOpenTag(PsiBuilder builder) {
        if (myOpenTags.isEmpty()) {
            return false;
        }
        PsiBuilder.Marker mark = builder.mark();
        builder.advanceLexer();
        String name = builder.getTokenType() == XmlTokenType.XML_NAME ? builder.getTokenText() : null;
        mark.rollbackTo();
        return name == null || isOpen(name);
    }

    /**
     * {@code {...}} in a tag: an {@code EMBEDDED_EXPRESSION}.
     */
    private void parseEmbeddedExpression(PsiBuilder builder, boolean supportsEmptyExpression) {
        PsiBuilder.Marker expression = builder.mark();
        myExpressionParsing.parseBracedExpressionContent(builder, supportsEmptyExpression);
        expression.done(JSElementTypes.EMBEDDED_EXPRESSION);
    }
}
