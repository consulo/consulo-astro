// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.codeInsight;

import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.javascript.module.resolve.JavaScriptModuleExports;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiNamedElement;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.typescript.language.psi.TypeScriptTypes;
import org.jetbrains.astro.lang.AstroFileImpl;
import org.jetbrains.astro.lang.psi.AstroFrontmatterScript;

import java.util.List;
import java.util.Set;

/**
 * The exports of an Astro component file: the component as the default export ({@code import Card from './Card.astro'}
 * imports the file), and the {@code export}ed declarations of its frontmatter
 * ({@code import { utilFunction } from './Helper.astro'}).
 */
@ExtensionImpl
public class AstroModuleExportsProvider implements JavaScriptModuleExports {
    @Override
    public boolean accepts(PsiFile module) {
        return module instanceof AstroFileImpl;
    }

    @Override
    @RequiredReadAction
    public void collectExports(PsiFile module, String name, List<PsiElement> result, Set<Visit> visited) {
        if (DEFAULT_EXPORT.equals(name)) {
            result.add(module);
            return;
        }
        AstroFrontmatterScript frontmatter = ((AstroFileImpl) module).getFrontmatterScript();
        if (frontmatter == null) {
            return;
        }
        for (PsiElement statement = frontmatter.getFirstChild(); statement != null; statement = statement.getNextSibling()) {
            ASTNode node = statement.getNode();
            PsiElement export = node != null && node.getElementType() == TypeScriptTypes.EXPORT_DECLARATION ? statement
                : PsiTreeUtil.getChildOfType(statement, PsiElement.class) != null && node != null && node.getElementType() == TypeScriptTypes.STATEMENT
                ? findExport(statement) : null;
            if (export == null) {
                continue;
            }
            for (PsiNamedElement declaration : PsiTreeUtil.findChildrenOfType(export, PsiNamedElement.class)) {
                if (name.equals(declaration.getName()) && isExportedDeclaration(export, declaration)) {
                    result.add(declaration);
                    return;
                }
            }
        }
    }

    private static @org.jspecify.annotations.Nullable PsiElement findExport(PsiElement statement) {
        for (PsiElement child = statement.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child.getNode() != null && child.getNode().getElementType() == TypeScriptTypes.EXPORT_DECLARATION) {
                return child;
            }
        }
        return null;
    }

    /**
     * A declaration of the export itself (a function, a class, an interface, a variable), not a member or a parameter.
     */
    @RequiredReadAction
    private static boolean isExportedDeclaration(PsiElement export, PsiNamedElement declaration) {
        for (PsiElement parent = declaration.getParent(); parent != null && parent != export; parent = parent.getParent()) {
            if (parent instanceof PsiNamedElement && parent.getNode() != null
                && parent.getNode().getElementType() != TypeScriptTypes.VARIABLE_DECLARATION
                && parent.getNode().getElementType() != TypeScriptTypes.VAR_STATEMENT) {
                return false;
            }
        }
        return true;
    }
}
