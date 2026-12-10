// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.inspections;

import consulo.annotation.component.ExtensionImpl;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.xml.codeInspection.DefaultXmlSuppressionProvider;
import org.jetbrains.astro.lang.AstroFileImpl;

import java.util.Set;

/**
 * The HTML checks that don't apply to Astro components: unknown attributes (props of components of other frameworks,
 * directives) and unbound namespace prefixes ({@code client:load}, {@code set:html}).
 */
@ExtensionImpl
public class AstroXmlSuppressionProvider extends DefaultXmlSuppressionProvider {
    private static final Set<String> SUPPRESSED_TOOL_IDS = Set.of("HtmlUnknownAttribute", "XmlUnboundNsPrefix");

    @Override
    public boolean isProviderAvailable(PsiFile file) {
        return file instanceof AstroFileImpl;
    }

    @Override
    public boolean isSuppressedFor(PsiElement element, String inspectionId) {
        return SUPPRESSED_TOOL_IDS.contains(inspectionId) && element.getContainingFile() instanceof AstroFileImpl;
    }
}
