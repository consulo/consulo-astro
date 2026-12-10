// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.lang.lexer;

import com.intellij.lang.javascript.JSTokenTypes;
import consulo.language.ast.IElementType;
import consulo.language.ast.TokenSet;
import consulo.language.lexer.DelegateLexer;
import consulo.language.lexer.Lexer;
import consulo.language.lexer.MergeFunction;
import consulo.language.lexer.MergingLexerAdapterBase;
import consulo.typescript.language.impl.TypeScriptEmbeddedElementTypes;
import consulo.xml.language.psi.XmlTokenType;
import consulo.xml.lexer.HtmlLexer;
import org.jetbrains.astro.lang.expr.AstroExpressionLanguageVersion;
import org.jspecify.annotations.Nullable;

import java.util.Locale;
import java.util.Stack;

/**
 * The lexer of Astro components: the tokens of {@code _AstroLexer} — HTML, the
 * frontmatter as one {@link AstroTokenTypes#FRONTMATTER_SCRIPT} token, the JavaScript tokens of the expressions — with
 * the contents of {@code <script>} / {@code <style>} as one embedded token (consulo-xml's {@link HtmlLexer}).
 * <p>
 * {@code <script>} is TypeScript unless it is {@code is:inline} / {@code define:vars} (JavaScript) or names another
 * {@code type} / {@code lang}. The end of a script / style is found in the text ({@code </script}), and the flex
 * lexer restarts there with the stacks it had at the start tag.
 */
public class AstroLexer extends HtmlLexer {
    public static final int HAS_NON_RESTARTABLE_STATE = 1 << (BASE_STATE_SHIFT + 3);

    private static final String INLINE_DIRECTIVE = "is:inline";
    private static final String DEFINE_VARS_DIRECTIVE = "define:vars";

    private final AstroFlexAdapter myFlexAdapter;
    private final RestartingLexer myRestartingLexer;
    private final int myStartState;
    private final boolean myHighlightMode;

    private @Nullable AstroIntStack myEmbedmentExpressionStack;
    private @Nullable Stack<String> myEmbedmentElementNameStack;
    private boolean mySeenInlineScript;

    public AstroLexer(boolean highlightMode) {
        this(highlightMode, false);
    }

    public AstroLexer(boolean highlightMode, boolean lexJsFragment) {
        this(highlightMode, lexJsFragment ? _AstroLexer.getExpressionInitialState() : 0);
    }

    /**
     * @param startState the state a start in the initial state (0) means: an embedded expression is lexed from the
     *                   state its first token has in a component ({@link #forEmbeddedExpression})
     */
    private AstroLexer(boolean highlightMode, int startState) {
        this(new AstroFlexAdapter(highlightMode, false), highlightMode, startState);
    }

    private AstroLexer(AstroFlexAdapter flexAdapter, boolean highlightMode, int startState) {
        this(flexAdapter, new RestartingLexer(new AstroMergingLexer(flexAdapter, highlightMode), highlightMode), startState);
    }

    private AstroLexer(AstroFlexAdapter flexAdapter, RestartingLexer delegate, int startState) {
        super(delegate, true);
        myRestartingLexer = delegate;
        myFlexAdapter = flexAdapter;
        myStartState = startState;
        myHighlightMode = delegate.isHighlightMode();

        registerHandler(XmlTokenType.XML_TAG_END, lexer -> {
            // the stacks of the flex lexer once a <script> / <style> start tag is closed: restored after its content
            if (hasSeenScript() || hasSeenStyle()) {
                _AstroLexer flex = myFlexAdapter.getFlex();
                myEmbedmentExpressionStack = flex.expressionStack.clone();
                myEmbedmentElementNameStack = AstroFlexAdapter.copy(flex.elementNameStack);
            }
        });
        registerHandler(XmlTokenType.XML_NAME, lexer -> {
            if (hasSeenScript() && !hasSeenTag()) {
                CharSequence name = lexer.getBufferSequence().subSequence(lexer.getTokenStart(), lexer.getTokenEnd());
                if (INLINE_DIRECTIVE.contentEquals(name) || DEFINE_VARS_DIRECTIVE.contentEquals(name)) {
                    mySeenInlineScript = true;
                }
            }
        });
        TokenHandler resetHandler = lexer -> mySeenInlineScript = false;
        registerHandler(XmlTokenType.XML_END_TAG_START, resetHandler);
        registerHandler(XmlTokenType.XML_EMPTY_ELEMENT_END, resetHandler);
    }

    @Override
    public void start(CharSequence buffer, int startOffset, int endOffset, int initialState) {
        myEmbedmentExpressionStack = null;
        myEmbedmentElementNameStack = null;
        mySeenInlineScript = false;
        super.start(buffer, startOffset, endOffset, initialState == 0 ? myStartState : initialState);
    }

    @Override
    public int getState() {
        return super.getState() | (myFlexAdapter.getFlex().isRestartable() ? 0 : HAS_NON_RESTARTABLE_STATE);
    }

    /**
     * In the highlighting mode the names of tags are {@code XML_TAG_NAME}.
     */
    @Override
    public @Nullable IElementType getTokenType() {
        IElementType type = super.getTokenType();
        if (myHighlightMode && type == XmlTokenType.XML_NAME && isHtmlTagState(myRestartingLexer.getState() & BASE_STATE_MASK)) {
            return XmlTokenType.XML_TAG_NAME;
        }
        return type;
    }

    @Override
    protected boolean isHtmlTagState(int state) {
        return _AstroLexer.isHtmlTagNameState(state);
    }

    @Override
    protected boolean isLangAttributeSupported() {
        return true;
    }

    @Override
    protected @Nullable String getMimeTypeForLang(String lang, boolean style) {
        String value = lang.toLowerCase(Locale.ROOT);
        if (style) {
            return switch (value) {
                case "css" -> "text/css";
                case "scss" -> "text/x-scss";
                case "sass" -> "text/x-sass";
                case "less" -> "text/x-less";
                case "styl", "stylus" -> "text/x-stylus";
                case "postcss", "pcss" -> "text/postcss";
                default -> null;
            };
        }
        return switch (value) {
            case "ts", "typescript" -> "application/typescript";
            case "js", "javascript" -> "text/javascript";
            default -> null;
        };
    }

    @Override
    protected @Nullable IElementType getCurrentScriptElementType() {
        if (mySeenInlineScript) {
            // is:inline / define:vars: plain JavaScript of the browser
            return findJavaScriptElementType();
        }
        if (scriptType == null) {
            return TypeScriptEmbeddedElementTypes.EMBEDDED_CONTENT;
        }
        IElementType elementType = super.getCurrentScriptElementType();
        if (elementType == null && "module".equalsIgnoreCase(scriptType.trim())) {
            return findJavaScriptElementType();
        }
        return elementType;
    }

    private @Nullable IElementType findJavaScriptElementType() {
        var provider = findScriptContentProvider(null);
        return provider != null ? provider.getScriptElementType() : null;
    }

    @Override
    protected int skipToTheEndOfTheEmbeddment() {
        if (!hasSeenTag()) {
            return super.skipToTheEndOfTheEmbeddment();
        }
        CharSequence buffer = myRestartingLexer.getBufferSequence();
        int start = myRestartingLexer.getTokenStart();
        int end = indexOfEndTag(buffer, start, getBufferEnd(), hasSeenStyle() ? "</style" : "</script");

        myRestartingLexer.restart(buffer, end, getBufferEnd(), _AstroLexer.getHtmlInitialState());
        _AstroLexer flex = myFlexAdapter.getFlex();
        if (myEmbedmentExpressionStack != null && myEmbedmentElementNameStack != null) {
            flex.expressionStack = myEmbedmentExpressionStack.clone();
            flex.elementNameStack = AstroFlexAdapter.copy(myEmbedmentElementNameStack);
        }
        return end;
    }

    private static int indexOfEndTag(CharSequence buffer, int start, int end, String endTag) {
        for (int i = start; i + endTag.length() <= end; i++) {
            if (buffer.charAt(i) == '<' && regionMatchesIgnoreCase(buffer, i, endTag)) {
                return i;
            }
        }
        return end;
    }

    private static boolean regionMatchesIgnoreCase(CharSequence buffer, int offset, String text) {
        for (int i = 0; i < text.length(); i++) {
            if (Character.toLowerCase(buffer.charAt(offset + i)) != text.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    /**
     * The lexer of the text of an embedded expression ({@code {...}} of the content, {@code {...}} of an attribute value,
     * a spread / shorthand attribute {@code {...}}, a template literal attribute value): the tokens {@code _AstroLexer}
     * gives it in a component — JavaScript, with the HTML tags in it.
     */
    public static AstroLexer forEmbeddedExpression(boolean highlightMode, AstroExpressionLanguageVersion.Kind kind) {
        int state = switch (kind) {
            case EXPRESSION -> _AstroLexer.getHtmlInitialState();
            case ATTRIBUTE, TEMPLATE_LITERAL -> _AstroLexer.getAttributeValueStartState();
            case SHORTHAND_ATTRIBUTE -> _AstroLexer.getTagAttributesState();
        };
        return new AstroLexer(highlightMode, state);
    }

    public static boolean isPossiblyComponentTag(CharSequence tagName) {
        return !tagName.isEmpty() && Character.isUpperCase(tagName.charAt(0));
    }

    /**
     * Restarts the tokens after an embedment: consulo-xml's {@code HtmlLexer} advances its delegate past the last token
     * of the embedment, so the token the lexer restarted on is kept by that advance.
     */
    private static class RestartingLexer extends DelegateLexer {
        private final boolean myHighlightMode;
        private boolean mySkipAdvance;

        RestartingLexer(Lexer delegate, boolean highlightMode) {
            super(delegate);
            myHighlightMode = highlightMode;
        }

        boolean isHighlightMode() {
            return myHighlightMode;
        }

        void restart(CharSequence buffer, int startOffset, int endOffset, int initialState) {
            getDelegate().start(buffer, startOffset, endOffset, initialState);
            mySkipAdvance = true;
        }

        @Override
        public void start(CharSequence buffer, int startOffset, int endOffset, int initialState) {
            mySkipAdvance = false;
            super.start(buffer, startOffset, endOffset, initialState);
        }

        @Override
        public void advance() {
            if (mySkipAdvance) {
                mySkipAdvance = false;
                return;
            }
            super.advance();
        }
    }

    /**
     * Merges the runs of tokens of {@code _AstroLexer}.
     */
    private static class AstroMergingLexer extends MergingLexerAdapterBase {
        private static final TokenSet TOKENS_TO_MERGE = TokenSet.create(
            XmlTokenType.XML_COMMENT_CHARACTERS,
            XmlTokenType.XML_WHITE_SPACE,
            XmlTokenType.XML_REAL_WHITE_SPACE,
            XmlTokenType.XML_ATTRIBUTE_VALUE_TOKEN,
            XmlTokenType.XML_DATA_CHARACTERS,
            XmlTokenType.XML_TAG_CHARACTERS,
            JSTokenTypes.STRING_TEMPLATE_PART,
            XmlTokenType.XML_BAD_CHARACTER,
            JSTokenTypes.XML_STYLE_COMMENT
        );

        private final boolean myHighlightMode;
        private final MergeFunction myMergeFunction = this::merge;

        AstroMergingLexer(Lexer original, boolean highlightMode) {
            super(original);
            myHighlightMode = highlightMode;
        }

        @Override
        public MergeFunction getMergeFunction() {
            return myMergeFunction;
        }

        private IElementType merge(IElementType type, Lexer originalLexer) {
            IElementType result = type;
            while (getTokenStart() == originalLexer.getTokenStart()) {
                IElementType next = originalLexer.getTokenType();
                if (next == null) {
                    break;
                }
                result = next;
                originalLexer.advance();
            }
            if (TOKENS_TO_MERGE.contains(result)) {
                while (originalLexer.getTokenType() == result) {
                    originalLexer.advance();
                }
            }
            if (myHighlightMode && result == XmlTokenType.XML_CHAR_ENTITY_REF) {
                while (originalLexer.getTokenType() == XmlTokenType.XML_CHAR_ENTITY_REF) {
                    originalLexer.advance();
                }
                if (originalLexer.getTokenType() == XmlTokenType.XML_ATTRIBUTE_VALUE_TOKEN) {
                    return XmlTokenType.XML_ATTRIBUTE_VALUE_TOKEN;
                }
            }
            return result;
        }
    }
}
