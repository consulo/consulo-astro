// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.lang.parser;

import consulo.language.ast.TokenSet;
import org.jetbrains.astro.lang.expr.AstroExpressionLanguageVersion;

public interface AstroElementTypes {
    /**
     * {@code {...}} in the content of a tag or at the top level
     */
    AstroEmbeddedExpressionElementType ASTRO_EMBEDDED_EXPRESSION =
        new AstroEmbeddedExpressionElementType("ASTRO_EMBEDDED_EXPRESSION", AstroExpressionLanguageVersion.Kind.EXPRESSION);

    /**
     * The value {@code {...}} of {@code attr={...}}
     */
    AstroEmbeddedExpressionElementType ASTRO_ATTRIBUTE_EXPRESSION =
        new AstroEmbeddedExpressionElementType("ASTRO_ATTRIBUTE_EXPRESSION", AstroExpressionLanguageVersion.Kind.ATTRIBUTE);

    /**
     * A spread or shorthand attribute: {@code {...props}}, {@code {title}}
     */
    AstroEmbeddedExpressionElementType ASTRO_SHORTHAND_ATTRIBUTE_EXPRESSION =
        new AstroEmbeddedExpressionElementType("ASTRO_SHORTHAND_ATTRIBUTE_EXPRESSION", AstroExpressionLanguageVersion.Kind.SHORTHAND_ATTRIBUTE);

    /**
     * The value of {@code attr=`...`}
     */
    AstroEmbeddedExpressionElementType ASTRO_TEMPLATE_LITERAL_EXPRESSION =
        new AstroEmbeddedExpressionElementType("ASTRO_TEMPLATE_LITERAL_EXPRESSION", AstroExpressionLanguageVersion.Kind.TEMPLATE_LITERAL);

    TokenSet EMBEDDED_EXPRESSIONS = TokenSet.create(ASTRO_EMBEDDED_EXPRESSION, ASTRO_ATTRIBUTE_EXPRESSION,
        ASTRO_SHORTHAND_ATTRIBUTE_EXPRESSION, ASTRO_TEMPLATE_LITERAL_EXPRESSION);
}
