// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.codeInsight.refs;

import com.intellij.lang.javascript.psi.JSFunction;
import com.intellij.lang.javascript.psi.JSVariable;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.language.editor.ImplicitUsageProvider;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiNamedElement;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.typescript.language.psi.TypeScriptTypes;
import org.jetbrains.astro.codeInsight.AstroUtil;
import org.jetbrains.astro.lang.AstroFileImpl;
import org.jetbrains.astro.lang.psi.AstroFrontmatterScript;

import java.util.Set;

/**
 * The declarations of a frontmatter used by Astro itself: the {@code Props} interface / type alias (and its import),
 * {@code getStaticPaths}, the {@code prerender} / {@code partial} exports.
 */
@ExtensionImpl
public class AstroImplicitUsageProvider implements ImplicitUsageProvider {
    private static final Set<String> IMPLICITLY_USED_EXPORTS = Set.of("prerender", "partial");
    private static final String GET_STATIC_PATHS = "getStaticPaths";

    @Override
    @RequiredReadAction
    public boolean isImplicitUsage(PsiElement element) {
        if (!(element.getContainingFile() instanceof AstroFileImpl) || PsiTreeUtil.getParentOfType(element, AstroFrontmatterScript.class) == null
            || !(element instanceof PsiNamedElement named)) {
            return false;
        }
        String name = named.getName();
        if (name == null) {
            return false;
        }
        var type = element.getNode() != null ? element.getNode().getElementType() : null;
        if (AstroUtil.ASTRO_PROPS.equals(name)) {
            return type == TypeScriptTypes.INTERFACE_DECLARATION || type == TypeScriptTypes.TYPE_ALIAS_DECLARATION
                || type == TypeScriptTypes.IMPORT_SPECIFIER;
        }
        if (GET_STATIC_PATHS.equals(name)) {
            return element instanceof JSFunction || element instanceof JSVariable;
        }
        return IMPLICITLY_USED_EXPORTS.contains(name) && element instanceof JSVariable;
    }
}
