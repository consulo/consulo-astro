// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.lang;

import consulo.astro.icon.AstroIconGroup;
import consulo.astro.localize.AstroLocalize;
import consulo.language.file.LanguageFileType;
import consulo.localize.LocalizeValue;
import consulo.ui.image.Image;

public final class AstroFileType extends LanguageFileType {
    public static final AstroFileType INSTANCE = new AstroFileType();
    public static final String DEFAULT_EXTENSION = "astro";

    private AstroFileType() {
        super(AstroLanguage.INSTANCE);
    }

    @Override
    public String getId() {
        return "Astro";
    }

    @Override
    public LocalizeValue getDescription() {
        return AstroLocalize.astroFileTypeDescription();
    }

    @Override
    public String getDefaultExtension() {
        return DEFAULT_EXTENSION;
    }

    @Override
    public Image getIcon() {
        return AstroIconGroup.astro();
    }
}
