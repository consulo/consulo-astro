package org.jetbrains.astro.lang.expr;

import consulo.annotation.component.ExtensionImpl;

/**
 * @see AstroExpressionLanguageVersion.Kind#EXPRESSION
 */
@ExtensionImpl
public class AstroEmbeddedExpressionLanguageVersion extends AstroExpressionLanguageVersion {
    public AstroEmbeddedExpressionLanguageVersion() {
        super("ASTRO_EXPRESSION", Kind.EXPRESSION);
    }
}
