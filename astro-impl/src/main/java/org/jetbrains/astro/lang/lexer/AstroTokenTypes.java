// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.lang.lexer;

import com.intellij.lang.javascript.JSElementType;
import consulo.language.ast.IElementType;

public interface AstroTokenTypes {
    IElementType FRONTMATTER_SEPARATOR = new AstroTokenType("ASTRO:FRONTMATTER_SEPARATOR");

    /**
     * The text of the frontmatter in the tokens of {@code _AstroLexer}; the lexers of the parser and the highlighter
     * replace it by {@link org.jetbrains.astro.lang.parser.AstroStubElementTypes#FRONTMATTER_SCRIPT}.
     */
    IElementType FRONTMATTER_SCRIPT = new AstroTokenType("ASTRO:FRONTMATTER_SCRIPT");

    /**
     * The braces of an expression of the template.
     */
    IElementType XML_LBRACE = new JSElementType("XML_LBRACE");
    IElementType XML_RBRACE = new JSElementType("XML_RBRACE");
}
