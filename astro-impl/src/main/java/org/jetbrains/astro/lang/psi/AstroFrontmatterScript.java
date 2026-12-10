// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.lang.psi;

import consulo.language.ast.IElementType;
import consulo.typescript.language.impl.psi.TypeScriptEmbeddedContentImpl;
import org.jspecify.annotations.Nullable;

/**
 * The frontmatter of an Astro component ({@code ---} TypeScript {@code ---}): TypeScript, parsed lazily. Its top-level declarations are visible in the template.
 */
public class AstroFrontmatterScript extends TypeScriptEmbeddedContentImpl {
    public AstroFrontmatterScript(IElementType type, @Nullable CharSequence buffer) {
        super(type, buffer);
    }

    @Override
    public String toString() {
        return "AstroFrontmatterScript";
    }
}
