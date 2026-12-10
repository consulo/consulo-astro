package org.jetbrains.astro.lang.expr;

import consulo.annotation.component.ExtensionImpl;

/**
 * @see AstroExpressionLanguageVersion.Kind#TEMPLATE_LITERAL
 */
@ExtensionImpl
public class AstroTemplateLiteralLanguageVersion extends AstroExpressionLanguageVersion {
    public AstroTemplateLiteralLanguageVersion() {
        super("ASTRO_TEMPLATE_LITERAL", Kind.TEMPLATE_LITERAL);
    }
}
