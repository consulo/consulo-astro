// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.lang.expr.parser;

import com.intellij.lang.javascript.JSTokenTypes;
import consulo.astro.localize.AstroLocalize;
import consulo.javascript.ecmascript.lang.parsing.EcmaScriptParser;
import consulo.javascript.ecmascript.lang.parsing.EcmaScriptParsingContext;
import consulo.javascript.lang.parsing.ExpressionParsing;
import consulo.javascript.lang.parsing.JavaScriptParsingContext;
import consulo.javascript.localize.JavaScriptLocalize;
import consulo.language.ast.ASTNode;
import consulo.language.ast.IElementType;
import consulo.language.ast.TokenSet;
import consulo.language.parser.PsiBuilder;
import consulo.language.version.LanguageVersion;
import org.jetbrains.astro.lang.expr.AstroExpressionLanguageVersion;
import org.jetbrains.astro.lang.lexer.AstroTokenTypes;

/**
 * The parser of an embedded expression of the template: {@code {} expression {@code }}, or a template literal. The
 * expression is a direct child of the embedded element (no expression statement); the HTML tags in it are parsed by
 * {@link AstroTagParsing}.
 */
public class AstroExpressionParser extends EcmaScriptParser {
    /**
     * The comments of JavaScript and the HTML comments of the expressions (not the text of the tags, which
     * {@code JSTokenTypes.COMMENTS} has).
     */
    private static final TokenSet COMMENTS = TokenSet.create(JSTokenTypes.C_STYLE_COMMENT, JSTokenTypes.END_OF_LINE_COMMENT,
        JSTokenTypes.DOC_COMMENT, JSTokenTypes.XML_STYLE_COMMENT, JSTokenTypes.XML_STYLE_COMMENT_START);

    private final AstroExpressionLanguageVersion.Kind myKind;

    public AstroExpressionParser(AstroExpressionLanguageVersion.Kind kind) {
        myKind = kind;
    }

    @Override
    public JavaScriptParsingContext createParsingContext() {
        return new EcmaScriptParsingContext() {
            @Override
            protected ExpressionParsing createExpressionParsing() {
                return new AstroExpressionParsing(this);
            }
        };
    }

    @Override
    public ASTNode parse(IElementType root, PsiBuilder originalBuilder, LanguageVersion languageVersion) {
        originalBuilder.enforceCommentTokens(COMMENTS);
        JavaScriptParsingContext context = createParsingContext();
        PsiBuilder builder = createBuilder(originalBuilder);
        AstroExpressionParsing expressionParsing = (AstroExpressionParsing) context.getExpressionParsing();

        PsiBuilder.Marker rootMarker = builder.mark();
        if (myKind == AstroExpressionLanguageVersion.Kind.TEMPLATE_LITERAL) {
            if (!expressionParsing.parseAssignmentExpression(builder)) {
                builder.error(JavaScriptLocalize.javascriptParserMessageExpectedExpression());
            }
        }
        else {
            expressionParsing.parseBracedExpressionContent(builder, myKind == AstroExpressionLanguageVersion.Kind.EXPRESSION);
        }
        if (!builder.eof()) {
            PsiBuilder.Marker error = builder.mark();
            while (!builder.eof()) {
                builder.advanceLexer();
            }
            error.error(JavaScriptLocalize.javascriptParserMessageExpectedEof());
        }
        rootMarker.done(root);
        return builder.getTreeBuilt();
    }

    /**
     * Expressions with HTML tags as primary expressions.
     */
    public static class AstroExpressionParsing extends consulo.javascript.ecmascript.lang.parsing.EcmaScriptExpressionParsing {
        private final AstroTagParsing myTagParsing = new AstroTagParsing(this);

        public AstroExpressionParsing(EcmaScriptParsingContext context) {
            super(context);
        }

        @Override
        protected boolean parsePrimaryExpression(PsiBuilder builder) {
            if (builder.getTokenType() == JSTokenTypes.XML_START_TAG_START) {
                myTagParsing.parseTags(builder);
                return true;
            }
            return super.parsePrimaryExpression(builder);
        }

        /**
         * {@code {} expression {@code }}, without an element of its own.
         */
        void parseBracedExpressionContent(PsiBuilder builder, boolean supportsEmptyExpression) {
            if (builder.getTokenType() == AstroTokenTypes.XML_LBRACE) {
                builder.advanceLexer();
            }
            else {
                builder.error(JavaScriptLocalize.javascriptParserMessageExpectedLbrace());
            }
            if (builder.getTokenType() == AstroTokenTypes.XML_RBRACE || builder.eof()) {
                if (!supportsEmptyExpression) {
                    builder.error(AstroLocalize.astroParsingErrorEmptyExpression());
                }
            }
            else if (!parseAssignmentExpression(builder)) {
                builder.error(JavaScriptLocalize.javascriptParserMessageExpectedExpression());
            }

            if (builder.getTokenType() == AstroTokenTypes.XML_RBRACE) {
                builder.advanceLexer();
                return;
            }
            builder.error(JavaScriptLocalize.javascriptParserMessageExpectedRbrace());
            while (builder.getTokenType() != AstroTokenTypes.XML_RBRACE && !builder.eof()) {
                if (builder.getTokenType() == JSTokenTypes.XML_END_TAG_START && myTagParsing.isEndOfOpenTag(builder)) {
                    return;
                }
                if (!parseAssignmentExpression(builder)) {
                    builder.advanceLexer();
                }
            }
            if (builder.getTokenType() == AstroTokenTypes.XML_RBRACE) {
                builder.advanceLexer();
            }
        }
    }
}
