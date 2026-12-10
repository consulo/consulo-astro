package org.jetbrains.astro.lang.expr;

import consulo.annotation.component.ExtensionImpl;

/**
 * @see AstroExpressionLanguageVersion.Kind#ATTRIBUTE
 */
@ExtensionImpl
public class AstroAttributeExpressionLanguageVersion extends AstroExpressionLanguageVersion {
    public AstroAttributeExpressionLanguageVersion() {
        super("ASTRO_ATTRIBUTE_EXPRESSION", Kind.ATTRIBUTE);
    }
}
