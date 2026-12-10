package org.jetbrains.astro.lang.psi;

import consulo.language.impl.psi.LazyParseablePsiElement;
import org.jetbrains.astro.lang.parser.AstroEmbeddedExpressionElementType;
import org.jspecify.annotations.Nullable;

/**
 * An expression of the template ({@code {...}}, an attribute value, a spread / shorthand attribute): the JavaScript of
 * its kind, parsed when first accessed.
 */
public class AstroEmbeddedExpressionImpl extends LazyParseablePsiElement {
    public AstroEmbeddedExpressionImpl(AstroEmbeddedExpressionElementType type, @Nullable CharSequence buffer) {
        super(type, buffer);
    }

    @Override
    public String toString() {
        return "AstroEmbeddedExpression:" + getElementType();
    }
}
