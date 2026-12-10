// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.editor;

import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.codeEditor.Editor;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiManager;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.language.editor.navigation.GotoDeclarationHandler;
import consulo.virtualFileSystem.VirtualFile;
import consulo.xml.language.psi.XmlTag;
import consulo.xml.language.psi.XmlTokenType;
import org.jetbrains.astro.codeInsight.AstroComponents;
import org.jetbrains.astro.codeInsight.tags.AstroComponentDescriptor;
import org.jetbrains.astro.lang.AstroFileImpl;
import org.jspecify.annotations.Nullable;

/**
 * Go to Declaration on the name of a tag of an Astro component goes to the component file.
 */
@ExtensionImpl
public class AstroGotoDeclarationHandler implements GotoDeclarationHandler {
    @Override
    @RequiredReadAction
    public @Nullable PsiElement[] getGotoDeclarationTargets(PsiElement sourceElement, int offset, Editor editor) {
        PsiFile componentFile = findComponentFile(sourceElement);
        return componentFile != null ? new PsiElement[]{componentFile} : PsiElement.EMPTY_ARRAY;
    }

    /**
     * The component file of the tag whose name is the element.
     */
    @RequiredReadAction
    public static @Nullable PsiFile findComponentFile(@Nullable PsiElement sourceElement) {
        if (sourceElement == null || !(sourceElement.getContainingFile() instanceof AstroFileImpl)
            || sourceElement.getNode() == null || sourceElement.getNode().getElementType() != XmlTokenType.XML_NAME) {
            return null;
        }
        XmlTag tag = PsiTreeUtil.getParentOfType(sourceElement, XmlTag.class);
        if (tag == null || !(tag.getDescriptor() instanceof AstroComponentDescriptor descriptor)) {
            return null;
        }
        VirtualFile file = AstroComponents.findComponentFile(descriptor.getComponentDeclaration());
        return file != null ? PsiManager.getInstance(sourceElement.getProject()).findFile(file) : null;
    }
}
