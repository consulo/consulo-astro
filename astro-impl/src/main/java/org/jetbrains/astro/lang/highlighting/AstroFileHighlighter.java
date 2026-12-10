// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.lang.highlighting;

import consulo.application.Application;
import consulo.colorScheme.TextAttributesKey;
import consulo.html.language.HtmlScriptContentProvider;
import consulo.language.Language;
import consulo.language.ast.IElementType;
import consulo.language.editor.highlight.SyntaxHighlighter;
import consulo.language.editor.highlight.SyntaxHighlighterBase;
import consulo.language.editor.highlight.SyntaxHighlighterFactory;
import consulo.language.lexer.LayeredLexer;
import consulo.language.lexer.Lexer;
import consulo.typescript.language.TypeScriptLanguage;
import consulo.xml.ide.highlighter.HtmlFileHighlighter;
import consulo.xml.editor.XmlHighlighterColors;
import consulo.xml.lexer.EmbeddedTokenTypesProvider;
import org.jetbrains.astro.lang.AstroLanguage;
import org.jetbrains.astro.lang.lexer.AstroLexer;
import org.jetbrains.astro.lang.lexer.AstroTokenTypes;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The highlighting of Astro components:
 * the tokens of {@link AstroLexer} in the highlighting mode — HTML and the JavaScript tokens of the expressions — with
 * the frontmatter as TypeScript, scripts and styles in their languages (layers).
 */
public class AstroFileHighlighter extends HtmlFileHighlighter {
    private static final TextAttributesKey[] SEPARATOR_KEYS =
        SyntaxHighlighterBase.pack(XmlHighlighterColors.HTML_CODE, AstroHighlighterColors.ASTRO_FRONTMATTER_SEPARATOR);

    private final Application myApplication;
    private final Map<Language, SyntaxHighlighter> myHighlighters = new ConcurrentHashMap<>();

    public AstroFileHighlighter(Application application) {
        super(application);
        myApplication = application;
    }

    @Override
    public Lexer getHighlightingLexer() {
        LayeredLexer lexer = new LayeredLexer(new AstroLexer(true));
        HtmlScriptContentProvider typeScript = HtmlScriptContentProvider.forLanguage(TypeScriptLanguage.INSTANCE);
        Lexer frontmatterLexer = typeScript != null ? typeScript.getHighlightingLexer() : null;
        if (frontmatterLexer != null) {
            lexer.registerSelfStoppingLayer(frontmatterLexer, new IElementType[]{AstroTokenTypes.FRONTMATTER_SCRIPT}, IElementType.EMPTY_ARRAY);
        }
        for (HtmlScriptContentProvider provider : myApplication.getExtensionList(HtmlScriptContentProvider.class)) {
            Lexer scriptLexer = provider.getHighlightingLexer();
            if (scriptLexer != null) {
                lexer.registerSelfStoppingLayer(scriptLexer, new IElementType[]{provider.getScriptElementType()}, IElementType.EMPTY_ARRAY);
            }
        }
        for (EmbeddedTokenTypesProvider provider : myApplication.getExtensionList(EmbeddedTokenTypesProvider.class)) {
            IElementType elementType = provider.getElementType();
            SyntaxHighlighter highlighter = getHighlighter(elementType.getLanguage());
            if (highlighter != null) {
                lexer.registerSelfStoppingLayer(highlighter.getHighlightingLexer(), new IElementType[]{elementType}, IElementType.EMPTY_ARRAY);
            }
        }
        return lexer;
    }

    @Override
    public TextAttributesKey[] getTokenHighlights(IElementType tokenType) {
        if (tokenType == AstroTokenTypes.FRONTMATTER_SEPARATOR) {
            return SEPARATOR_KEYS;
        }
        Language language = tokenType.getLanguage();
        if (!(language instanceof consulo.html.language.HTMLLanguage) && !(language instanceof consulo.xml.language.XMLLanguage)
            && language != Language.ANY && language != AstroLanguage.INSTANCE) {
            SyntaxHighlighter highlighter = getHighlighter(language);
            if (highlighter != null) {
                return highlighter.getTokenHighlights(tokenType);
            }
        }
        return super.getTokenHighlights(tokenType);
    }

    private @Nullable SyntaxHighlighter getHighlighter(Language language) {
        SyntaxHighlighter highlighter = myHighlighters.get(language);
        if (highlighter == null) {
            highlighter = SyntaxHighlighterFactory.getSyntaxHighlighter(language, null, null);
            if (highlighter != null) {
                myHighlighters.put(language, highlighter);
            }
        }
        return highlighter;
    }
}
