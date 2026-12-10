// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.lang.parser;

import com.intellij.lang.javascript.JSTokenTypes;
import consulo.annotation.component.ExtensionImpl;
import consulo.language.Language;
import consulo.language.ast.ASTNode;
import consulo.language.ast.IFileElementType;
import consulo.language.ast.TokenSet;
import consulo.language.file.FileViewProvider;
import consulo.language.lexer.Lexer;
import consulo.language.parser.PsiParser;
import consulo.language.psi.PsiFile;
import consulo.language.version.LanguageVersion;
import consulo.xml.lang.html.HTMLParserDefinition;
import consulo.xml.language.psi.XmlTokenType;
import org.jetbrains.astro.lang.AstroFileImpl;
import org.jetbrains.astro.lang.AstroLanguage;
import org.jetbrains.astro.lang.lexer.AstroEmbeddingLexer;

/**
 * Astro components are parsed as HTML with the frontmatter and the expressions as lazily parsed elements
 * ({@link AstroEmbeddingLexer}, {@link AstroParsing}).
 */
@ExtensionImpl
public class AstroParserDefinition extends HTMLParserDefinition {
    @Override
    public Language getLanguage() {
        return AstroLanguage.INSTANCE;
    }

    @Override
    public Lexer createLexer(LanguageVersion languageVersion) {
        return new AstroEmbeddingLexer(false);
    }

    @Override
    public PsiParser createParser(LanguageVersion languageVersion) {
        return new AstroParser();
    }

    @Override
    public IFileElementType getFileNodeType() {
        return AstroFileElementType.INSTANCE;
    }

    @Override
    public TokenSet getCommentTokens(LanguageVersion languageVersion) {
        return TokenSet.orSet(XmlTokenType.COMMENTS, TokenSet.create(JSTokenTypes.XML_STYLE_COMMENT_START));
    }

    @Override
    public PsiFile createFile(FileViewProvider viewProvider) {
        return new AstroFileImpl(viewProvider);
    }

    @Override
    public SpaceRequirements spaceExistenceTypeBetweenTokens(ASTNode left, ASTNode right) {
        return SpaceRequirements.MAY;
    }
}
