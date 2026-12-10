package org.jetbrains.astro.lang.expr;

import consulo.annotation.component.ExtensionImpl;

/**
 * @see AstroExpressionLanguageVersion.Kind#SHORTHAND_ATTRIBUTE
 */
@ExtensionImpl
public class AstroShorthandAttributeLanguageVersion extends AstroExpressionLanguageVersion {
    public AstroShorthandAttributeLanguageVersion() {
        super("ASTRO_SHORTHAND_ATTRIBUTE", Kind.SHORTHAND_ATTRIBUTE);
    }
}
