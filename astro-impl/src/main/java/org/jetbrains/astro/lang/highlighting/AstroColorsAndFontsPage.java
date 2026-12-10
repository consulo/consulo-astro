// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.lang.highlighting;

import consulo.annotation.component.ExtensionImpl;
import consulo.application.Application;
import consulo.astro.localize.AstroLocalize;
import consulo.colorScheme.TextAttributesKey;
import consulo.colorScheme.setting.AttributesDescriptor;
import consulo.colorScheme.setting.ColorDescriptor;
import consulo.language.editor.colorScheme.setting.ColorSettingsPage;
import consulo.language.editor.highlight.SyntaxHighlighter;
import consulo.localize.LocalizeValue;
import org.jspecify.annotations.Nullable;

import java.util.Map;

@ExtensionImpl
public class AstroColorsAndFontsPage implements ColorSettingsPage {
    private static final AttributesDescriptor[] ATTRS = {
        new AttributesDescriptor(AstroLocalize.astroColorsFrontmatterSeparator(), AstroHighlighterColors.ASTRO_FRONTMATTER_SEPARATOR),
    };

    @Override
    public LocalizeValue getDisplayName() {
        return AstroLocalize.astroColorsTitle();
    }

    @Override
    public AttributesDescriptor[] getAttributeDescriptors() {
        return ATTRS;
    }

    @Override
    public ColorDescriptor[] getColorDescriptors() {
        return ColorDescriptor.EMPTY_ARRAY;
    }

    @Override
    public SyntaxHighlighter getHighlighter() {
        return new AstroFileHighlighter(Application.get());
    }

    @Override
    public String getDemoText() {
        return """
            ---
            export interface Props {
              title: string
            }
            const {title} = Astro.props
            ---
            This is a demo of {title}.""";
    }

    @Override
    public @Nullable Map<String, TextAttributesKey> getAdditionalHighlightingTagToDescriptorMap() {
        return null;
    }
}
