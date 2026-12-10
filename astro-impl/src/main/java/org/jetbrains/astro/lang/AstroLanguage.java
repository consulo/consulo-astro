// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.lang;

import consulo.html.language.HTMLLanguage;
import consulo.language.file.LanguageFileType;
import consulo.localize.LocalizeValue;

/**
 * Astro components: an HTML dialect. The frontmatter is embedded TypeScript, the template expressions embedded
 * JavaScript ({@link org.jetbrains.astro.lang.expr.AstroExpressionLanguageVersion}).
 */
public final class AstroLanguage extends HTMLLanguage {
    public static final AstroLanguage INSTANCE = new AstroLanguage();

    private AstroLanguage() {
        super(HTMLLanguage.INSTANCE, "Astro", "text/astro");
    }

    @Override
    public LanguageFileType getAssociatedFileType() {
        return AstroFileType.INSTANCE;
    }

    @Override
    public LocalizeValue getDisplayName() {
        return LocalizeValue.of("Astro");
    }
}
