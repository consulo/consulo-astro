// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.codeInsight;

import com.intellij.lang.javascript.psi.JSNamedElement;
import consulo.annotation.access.RequiredReadAction;
import consulo.language.impl.psi.FakePsiElement;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.util.IncorrectOperationException;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

/**
 * A declaration without an element of its own: the global {@code Astro} object of a component, navigating to its
 * provider (the frontmatter, or the component file).
 */
public class AstroImplicitElement extends FakePsiElement implements JSNamedElement {
    private final String myName;
    private final PsiElement myProvider;

    public AstroImplicitElement(String name, PsiElement provider) {
        myName = name;
        myProvider = provider;
    }

    @Override
    public String getName() {
        return myName;
    }

    @Override
    public PsiElement setName(String name) throws IncorrectOperationException {
        throw new IncorrectOperationException();
    }

    @Override
    public PsiElement getParent() {
        return myProvider;
    }

    @Override
    public PsiElement getNavigationElement() {
        return myProvider;
    }

    @Override
    public @Nullable PsiElement getNameIdentifier() {
        return null;
    }

    @Override
    @RequiredReadAction
    public PsiFile getContainingFile() {
        return Objects.requireNonNull(myProvider.getContainingFile());
    }

    @Override
    public boolean isValid() {
        return myProvider.isValid();
    }

    @Override
    @RequiredReadAction
    public int getTextOffset() {
        return myProvider.getTextOffset();
    }

    @Override
    public boolean isEquivalentTo(@Nullable PsiElement another) {
        return this == another || equals(another);
    }

    @Override
    public boolean equals(@Nullable Object o) {
        return o instanceof AstroImplicitElement other && myName.equals(other.myName) && myProvider.equals(other.myProvider);
    }

    @Override
    public int hashCode() {
        return 31 * myName.hashCode() + myProvider.hashCode();
    }

    @Override
    public String toString() {
        return "AstroImplicitElement(" + myName + ")";
    }
}
