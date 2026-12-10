// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.codeInsight;

import com.intellij.lang.javascript.psi.JSNamedElement;
import consulo.annotation.access.RequiredReadAction;
import consulo.application.util.CachedValueProvider;
import consulo.language.psi.PsiElement;
import consulo.language.psi.util.LanguageCachedValueUtil;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiNamedElement;
import consulo.language.psi.resolve.PsiScopeProcessor;
import consulo.language.psi.resolve.ResolveState;
import org.jetbrains.astro.lang.AstroFileImpl;
import org.jetbrains.astro.lang.psi.AstroFrontmatterScript;
import org.jspecify.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class AstroUtil {
    public static final String ASTRO_PKG = "astro";
    public static final String ASTRO_GLOBAL_INTERFACE = "AstroGlobal";
    public static final String ASTRO_IMPLICIT_OBJECT = "Astro";
    public static final String ASTRO_PROPS = "Props";

    public static final String ASTRO_INLINE_DIRECTIVE = "is:inline";
    public static final String ASTRO_DEFINE_VARS_DIRECTIVE = "define:vars";

    public static final String ASTRO_CONFIG_NAME = "astro.config";

    public static final Set<String> ASTRO_CONFIG_FILES = Set.of(
        ASTRO_CONFIG_NAME + ".js",
        ASTRO_CONFIG_NAME + ".cjs",
        ASTRO_CONFIG_NAME + ".mjs",
        ASTRO_CONFIG_NAME + ".ts"
    );

    private AstroUtil() {
    }

    @RequiredReadAction
    public static @Nullable AstroFrontmatterScript frontmatterScript(@Nullable PsiElement element) {
        PsiFile file = element != null ? element.getContainingFile() : null;
        return file instanceof AstroFileImpl astroFile ? astroFile.getFrontmatterScript() : null;
    }

    /**
     * The top-level declarations of the frontmatter (imports, variables, functions, classes, types), by their names:
     * what the template sees.
     */
    @RequiredReadAction
    public static Map<String, PsiElement> getFrontmatterDeclarations(@Nullable AstroFrontmatterScript frontmatter) {
        if (frontmatter == null) {
            return Map.of();
        }
        return LanguageCachedValueUtil.getCachedValue(frontmatter,
            () -> CachedValueProvider.Result.create(computeFrontmatterDeclarations(frontmatter), frontmatter));
    }

    @RequiredReadAction
    private static Map<String, PsiElement> computeFrontmatterDeclarations(AstroFrontmatterScript frontmatter) {
        Map<String, PsiElement> result = new LinkedHashMap<>();
        frontmatter.processDeclarations(new PsiScopeProcessor() {
            @Override
            public boolean execute(PsiElement element, ResolveState state) {
                if (element instanceof PsiNamedElement named && named.getName() != null) {
                    result.putIfAbsent(named.getName(), element);
                }
                return true;
            }
        }, ResolveState.initial(), null, frontmatter);
        return Map.copyOf(result);
    }

    /**
     * The declaration of the frontmatter a component tag names: {@code Card} of {@code <Card>}, {@code Icons} of
     * {@code <Icons.Star>}.
     */
    @RequiredReadAction
    public static @Nullable PsiElement findComponentDeclaration(PsiElement context, String tagName) {
        int dot = tagName.indexOf('.');
        String name = dot >= 0 ? tagName.substring(0, dot) : tagName;
        PsiElement declaration = getFrontmatterDeclarations(frontmatterScript(context)).get(name);
        return declaration instanceof JSNamedElement || declaration instanceof PsiNamedElement ? declaration : null;
    }

    public static boolean isComponentName(String tagName) {
        return !tagName.isEmpty() && (Character.isUpperCase(tagName.charAt(0)) || tagName.indexOf('.') > 0);
    }
}
