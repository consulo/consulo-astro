// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.lang.parser;

import consulo.language.ast.ASTNode;
import consulo.language.ast.IElementType;
import consulo.language.ast.TokenSet;
import consulo.language.parser.PsiBuilder;
import consulo.language.parser.PsiParser;
import consulo.language.version.LanguageVersion;
import consulo.xml.language.psi.XmlTokenType;

public class AstroParser implements PsiParser {
    @Override
    public ASTNode parse(IElementType root, PsiBuilder builder, LanguageVersion languageVersion) {
        builder.enforceCommentTokens(TokenSet.EMPTY);
        builder.registerWhitespaceToken(XmlTokenType.XML_REAL_WHITE_SPACE);
        PsiBuilder.Marker file = builder.mark();
        new AstroParsing(builder).parseDocument();
        file.done(root);
        return builder.getTreeBuilt();
    }
}
