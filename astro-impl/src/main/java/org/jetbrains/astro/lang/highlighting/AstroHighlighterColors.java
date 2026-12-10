// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.lang.highlighting;

import consulo.codeEditor.DefaultLanguageHighlighterColors;
import consulo.colorScheme.TextAttributesKey;

public interface AstroHighlighterColors {
    TextAttributesKey ASTRO_FRONTMATTER_SEPARATOR =
        TextAttributesKey.createTextAttributesKey("ASTRO.FRONTMATTER_SEPARATOR", DefaultLanguageHighlighterColors.KEYWORD);
}
