// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.lang;

import consulo.annotation.access.RequiredReadAction;
import consulo.language.file.FileViewProvider;
import consulo.virtualFileSystem.fileType.FileType;
import consulo.xml.psi.impl.source.html.HtmlFileImpl;
import org.jetbrains.astro.lang.parser.AstroFileElementType;
import org.jetbrains.astro.lang.psi.AstroFrontmatterScript;
import org.jspecify.annotations.Nullable;

/**
 * An Astro component: an HTML file whose document starts with the TypeScript frontmatter.
 */
public class AstroFileImpl extends HtmlFileImpl {
    public AstroFileImpl(FileViewProvider provider) {
        super(provider, AstroFileElementType.INSTANCE);
    }

    @Override
    public FileType getFileType() {
        return AstroFileType.INSTANCE;
    }

    /**
     * The frontmatter, when the component has one.
     */
    @RequiredReadAction
    public @Nullable AstroFrontmatterScript getFrontmatterScript() {
        var document = getDocument();
        if (document == null) {
            return null;
        }
        for (var child = document.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child instanceof AstroFrontmatterScript script) {
                return script;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return "AstroFile:" + getName();
    }
}
