// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.lang.parser;

import consulo.language.ast.IFileElementType;
import org.jetbrains.astro.lang.AstroLanguage;

public final class AstroFileElementType extends IFileElementType {
    public static final AstroFileElementType INSTANCE = new AstroFileElementType();

    private AstroFileElementType() {
        super("ASTRO_FILE", AstroLanguage.INSTANCE);
    }
}
