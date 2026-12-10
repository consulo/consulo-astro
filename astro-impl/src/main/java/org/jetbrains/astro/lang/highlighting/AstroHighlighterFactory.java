// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.lang.highlighting;

import consulo.annotation.component.ExtensionImpl;
import consulo.application.Application;
import consulo.language.Language;
import consulo.language.editor.highlight.SingleLazyInstanceSyntaxHighlighterFactory;
import consulo.language.editor.highlight.SyntaxHighlighter;
import jakarta.inject.Inject;
import org.jetbrains.astro.lang.AstroLanguage;

@ExtensionImpl
public class AstroHighlighterFactory extends SingleLazyInstanceSyntaxHighlighterFactory {
    private final Application myApplication;

    @Inject
    public AstroHighlighterFactory(Application application) {
        myApplication = application;
    }

    @Override
    protected SyntaxHighlighter createHighlighter() {
        return new AstroFileHighlighter(myApplication);
    }

    @Override
    public Language getLanguage() {
        return AstroLanguage.INSTANCE;
    }
}
