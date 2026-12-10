// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.lang.lexer;

import consulo.language.ast.IElementType;
import org.jetbrains.astro.lang.AstroLanguage;

public class AstroTokenType extends IElementType {
    public AstroTokenType(String debugName) {
        super(debugName, AstroLanguage.INSTANCE);
    }
}
