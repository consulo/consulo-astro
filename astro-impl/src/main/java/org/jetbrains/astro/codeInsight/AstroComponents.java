package org.jetbrains.astro.codeInsight;

import consulo.annotation.access.RequiredReadAction;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.typescript.language.impl.psi.mixin.TypeScriptImportBindingMixin;
import consulo.typescript.language.psi.TypeScriptTypes;
import consulo.virtualFileSystem.VirtualFile;
import org.jetbrains.astro.lang.AstroFileImpl;
import org.jetbrains.astro.lang.AstroFileType;
import org.jspecify.annotations.Nullable;

/**
 * The component files of the declarations of a frontmatter: {@code import Card from './Card.astro'}.
 */
public final class AstroComponents {
    private AstroComponents() {
    }

    /**
     * The Astro file a declaration imports (a default import of an {@code .astro} file), {@code null} for other
     * declarations (components of other frameworks, variables).
     */
    @RequiredReadAction
    public static @Nullable VirtualFile findComponentFile(@Nullable PsiElement declaration) {
        if (!(declaration instanceof TypeScriptImportBindingMixin binding)
            || binding.getNode().getElementType() != TypeScriptTypes.DEFAULT_IMPORT_BINDING) {
            return null;
        }
        String specifier = getModuleSpecifier(binding);
        if (specifier == null || !specifier.endsWith("." + AstroFileType.DEFAULT_EXTENSION)) {
            return null;
        }
        if (binding.resolveModule() instanceof AstroFileImpl module) {
            return module.getVirtualFile();
        }
        // a relative path
        PsiFile file = binding.getContainingFile().getOriginalFile();
        VirtualFile virtualFile = file.getVirtualFile();
        VirtualFile directory = virtualFile != null ? virtualFile.getParent() : null;
        if (directory == null || !specifier.startsWith(".")) {
            return null;
        }
        VirtualFile component = directory.findFileByRelativePath(specifier);
        return component != null && !component.isDirectory() ? component : null;
    }

    /**
     * The module of the import declaration of a binding: {@code ./Card.astro}.
     */
    @RequiredReadAction
    public static @Nullable String getModuleSpecifier(PsiElement binding) {
        PsiElement declaration = binding.getParent();
        while (declaration != null && declaration.getNode() != null
            && declaration.getNode().getElementType() != TypeScriptTypes.IMPORT_DECLARATION) {
            declaration = declaration.getParent();
        }
        if (declaration == null || declaration.getNode() == null) {
            return null;
        }
        ASTNode literal = declaration.getNode().findChildByType(TypeScriptTypes.STRING_LITERAL);
        if (literal == null) {
            literal = declaration.getNode().findChildByType(TypeScriptTypes.SINGLE_QUOTE_STRING_LITERAL);
        }
        if (literal == null) {
            return null;
        }
        String text = literal.getText();
        return text.length() >= 2 ? text.substring(1, text.length() - 1) : null;
    }
}
